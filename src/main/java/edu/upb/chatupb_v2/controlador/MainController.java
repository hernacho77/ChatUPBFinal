package edu.upb.chatupb_v2.controlador;

import edu.upb.chatupb_v2.model.Network.SocketListener;
import edu.upb.chatupb_v2.model.message.*;
import edu.upb.chatupb_v2.model.repository.*;
import edu.upb.chatupb_v2.vista.ChatViewListener;
import edu.upb.chatupb_v2.vista.Evista;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.swing.*;
import java.net.ConnectException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Random;

public class MainController implements SocketListener, ChatViewListener {

    private Evista view;
    // private final ContactDao contactDao; //antiguo
    private final EcontactDao contactDao; // nuevo
    private final ChatDao chatDao;
    private final SmsDao smsDao;

    private String contactoActualId;
    private String contactoActualNombre;

    /** Nombre del usuario local (se pide al iniciar por primera vez) */
    private String miNombre;

    // PARA PRUEBAS DE ENCRIPTACION
    private static final String key128 = "1234567890123456";
    private static final String key256 = "12345678901234567890123456789012";
    private static final String IV = "0123456789012345";
    Random random = new Random();

    // Variables de encriptación actuales para la sesión activa
    private String activeEncryptionMethod = null;
    private String activeEncryptionKey = null;

    public MainController(Evista view) {
        this.view = view;
        // this.contactDao = new ContactDao(); //antiguo
        this.contactDao = new DecoradorContactDao(new ContactDao()); // nuevo
        this.chatDao = new ChatDao();
        this.smsDao = new SmsDao();
    }

    public void init() {
        try {
            // Verificar si ya estoy registrado
            Contact me = contactDao.findByCode(Contact.ME_CODE);
            if (me != null && me.getName() != null && !me.getName().isEmpty()) {
                miNombre = me.getName();
            } else {
                // para la primera vez pedimos nuevo nombre de usuario
                String nombre = view.showInputDialog(
                        "Bienvenido! Ingresa tu nombre (máx. 60 caracteres):",
                        "Registro de usuario",
                        60);

                if (nombre == null || nombre.trim().isEmpty()) {
                    nombre = "Usuario";
                }
                miNombre = nombre.trim();

                // guardar o actualizar en la base de datos
                if (me == null) {
                    Contact meContact = Contact.builder()
                            .code(Contact.ME_CODE)
                            .name(miNombre)
                            .ip("localhost")
                            .build();
                    contactDao.save(meContact);
                } else {
                    me.setName(miNombre);
                    contactDao
                            .update("UPDATE contact SET name='" + miNombre + "' WHERE code='" + Contact.ME_CODE + "'");
                }
            }

            // cargar lista de contactos (sin incluirme a mí mismo)
            List<Contact> contactos = contactDao.findAll();
            List<String> contactosStr = new ArrayList<>();
            for (Contact c : contactos) {
                if (!c.getCode().equals(Contact.ME_CODE)) {
                    contactosStr.add(c.getName() + " (" + c.getCode() + ")");
                }
            }
            view.onLoad(contactosStr);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String registrarNuevoContacto(String codeRemoto, String nombreSugerido, String ip) throws Exception {
        String nombreFinal = view.showInputDialog(
                "Nuevo contacto detectado.\nSu código es: " + codeRemoto
                        + "\nSe presenta como: " + nombreSugerido
                        + "\n\nIngresa el nombre con que quieres guardar este contacto (máx. 60 caracteres):",
                "Registrar nuevo contacto",
                60);

        if (nombreFinal == null || nombreFinal.trim().isEmpty()) {
            nombreFinal = nombreSugerido; // Usar el nombre que envió el contacto
        }

        Contact nuevoContacto = Contact.builder()
                .code(codeRemoto)
                .name(nombreFinal)
                .ip(ip)
                .build();
        contactDao.save(nuevoContacto);
        view.addContactToList(nombreFinal + " (" + codeRemoto + ")");

        return nombreFinal;
    }

    @Override
    public void onConectarHello(String contactCode) {
        try {
            Contact contact = contactDao.findByCode(contactCode);
            if (contact != null && contact.getIp() != null) {
                contactoActualId = contact.getCode();
                contactoActualNombre = contact.getName();

                activeEncryptionMethod = null; // N
                activeEncryptionKey = null; // N

                cargarHistorial(contactoActualId); // Load history immediately

                Mediador.getInstance().conectarConHello(contact.getIp(), Contact.ME_CODE, miNombre, contact.getCode());

                RandCryp randCryp = new RandCryp("AES_128,AES_256"); // N
                Mediador.getInstance().sendMessage(contactoActualId, randCryp.generarTrama());// N
            } else {
                view.showMessageDialog("No se encontro la IP del contacto", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            view.showMessageDialog("Error " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    @Override
    public void onConectar(String ip) {
        try {
            Mediador.getInstance().conectar(ip, Contact.ME_CODE, miNombre);
        } catch (RuntimeException e) {
            view.showMessageDialog(e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void onEnviarMensaje(String mensaje) {
        if (contactoActualId == null) {
            view.showMessageDialog("No hay contacto activo", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {// ENCRIP
            String mensajeEnviado = mensaje;
            if (activeEncryptionMethod != null && activeEncryptionKey != null) {
                if (activeEncryptionMethod.equals("AES_128")) {
                    mensajeEnviado = encriptar128(mensajeEnviado);
                } else if (activeEncryptionMethod.equals("AES_256")) {
                    mensajeEnviado = encriptar256(mensajeEnviado);
                }
            }
            // ENCRIPTAR

            String idMensajeStr = java.util.UUID.randomUUID().toString();
            MensajeChat mensajeChat = new MensajeChat(Contact.ME_CODE, idMensajeStr, mensajeEnviado);
            Mediador.getInstance().sendMessage(contactoActualId, mensajeChat);

            // Reflejamos en la UI
            view.appendMessage(idMensajeStr, Contact.ME_CODE, miNombre, mensaje, true);

            // Guardamos mensaje en base de datos
            guardarMensaje(Contact.ME_CODE, contactoActualId, mensaje);

        } catch (RuntimeException e) {
            view.showMessageDialog(e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            view.showMessageDialog("No se pudo enviar el mensaje: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void onEnviarUnico(String mensaje) {
        if (contactoActualId == null) {
            view.showMessageDialog("No hay contacto activo", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {// ENCRIP
            String mensajeEnviado = mensaje;
            // ENCRIPTAR

            String idMensajeStr = java.util.UUID.randomUUID().toString();

            MensajeUnico mensajeUnico = new MensajeUnico(Contact.ME_CODE, idMensajeStr, mensajeEnviado);
            Mediador.getInstance().sendMessage(contactoActualId, mensajeUnico);
            view.appendMessage(idMensajeStr, Contact.ME_CODE, miNombre, mensaje, true);
            guardarMensaje(Contact.ME_CODE, contactoActualId, mensaje);

        } catch (RuntimeException e) {
            view.showMessageDialog(e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            view.showMessageDialog("No se pudo enviar el mensaje: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void onEnviarImagen(byte[] imagenBytes) {
        if (contactoActualId == null) {
            view.showMessageDialog("No hay contacto activo", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            String idMensajeStr = java.util.UUID.randomUUID().toString();
            MensajeImagen mensajeImagen = new MensajeImagen(Contact.ME_CODE, idMensajeStr, imagenBytes);
            Mediador.getInstance().sendMessage(contactoActualId, mensajeImagen);

            // Reflejamos en la UI
            view.appendImage(idMensajeStr, Contact.ME_CODE, miNombre, imagenBytes, true);

            // Guardamos mensaje en base de datos
            String imgContent = "[IMAGEN] " + java.util.Base64.getEncoder().encodeToString(imagenBytes);
            guardarMensaje(Contact.ME_CODE, contactoActualId, imgContent);

        } catch (Exception e) {
            view.showMessageDialog("No se pudo enviar la imagen: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void onOffline() {
        Mediador.getInstance().establecerOffLineATodos();
    }

    @Override
    public void onUsoBien() {
        try {
            List<Contact> contactos = contactDao.findAll();
            List<String> contactosStr = new ArrayList<>();
            for (Contact c : contactos) {
                if (!c.getCode().equals(contactoActualId)) {
                    // contactosStr.add(c.getName() + " (" + c.getCode() + ")");
                    String id = c.getCode();
                    String nombre = c.getName();
                    String ip = c.getIp();
                    EnviarContacto enviarContacto = new EnviarContacto(id, nombre, ip);
                    Mediador.getInstance().sendMessage(contactoActualId, enviarContacto.generarTrama());
                }
                //
                // Mediador.getInstance().sendMessage(contactoActualId,
                // contactosStr.toString());
            }
            view.onLoad(contactosStr);
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("Botón 'Uso bien' fue presionado");
    }

    @Override
    public void onMessage(Message message) throws SQLException, ConnectException {
        if (message instanceof Invitacion) {
            Invitacion invitacion = (Invitacion) message;

            int response = view.showConfirmDialog("Invitacion de " + invitacion.getNombre() + " ¿aceptar?",
                    "Nueva invitacion");

            if (response == JOptionPane.YES_OPTION) {
                try {
                    if (!contactDao.existByCode(invitacion.getIdUsuario())) {
                        registrarNuevoContacto(
                                invitacion.getIdUsuario(),
                                invitacion.getNombre(),
                                invitacion.getIp());
                    }

                    AceptadaInvitacion aceptadaInvitacion = new AceptadaInvitacion(Contact.ME_CODE, miNombre);
                    Mediador.getInstance().sendMessage(invitacion.getIdUsuario(), aceptadaInvitacion.generarTrama());
                    System.out.println("Invitacion aceptada");
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                try {
                    RechazoInvitacion rechazo = new RechazoInvitacion();
                    Mediador.getInstance().sendMessage(invitacion.getIdUsuario(), rechazo.generarTrama());
                    System.out.println("Invitacion rechazada");
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } else if (message instanceof AceptadaInvitacion) {
            AceptadaInvitacion aceptada = (AceptadaInvitacion) message;

            try {
                if (!contactDao.existByCode(aceptada.getIdUsuario())) {
                    registrarNuevoContacto(
                            aceptada.getIdUsuario(),
                            aceptada.getNombre(),
                            aceptada.getIp());
                }

                if (aceptada.getIdUsuario().equals(Contact.ME_CODE)) {
                    contactoActualId = Contact.ME_CODE;
                    contactoActualNombre = aceptada.getNombre();
                    view.openChatLocally(contactoActualId, contactoActualNombre);
                    cargarHistorial(contactoActualId);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            System.out.println("Invitacion aceptada por: " + aceptada.getNombre());
        } else if (message instanceof MensajeChat) {
            MensajeChat mensajeChat = (MensajeChat) message;
            view.updateContactStatus(mensajeChat.getIdUsuario(), true, false);

            // ENCRIP
            String mensajeDesencriptado = mensajeChat.getMensaje();
            if (activeEncryptionKey != null) {
                try {
                    mensajeDesencriptado = desencriptar(mensajeDesencriptado, activeEncryptionKey);
                } catch (Exception e) {
                    System.out.println("Error al desencriptar: " + e.getMessage());
                }
            }

            String nombreEmisor = mensajeChat.getIdUsuario();
            try {
                Contact contactoObj = contactDao.findByCode(mensajeChat.getIdUsuario());
                if (contactoObj != null && contactoObj.getName() != null) {
                    nombreEmisor = contactoObj.getName();
                }
            } catch (Exception e) {
            }

            view.appendMessage(mensajeChat.getIdMensaje(), mensajeChat.getIdUsuario(), nombreEmisor,
                    mensajeDesencriptado, false);

            try {
                guardarMensaje(mensajeChat.getIdUsuario(), mensajeChat.getIdUsuario(), mensajeDesencriptado);
            } catch (Exception e) {
                e.printStackTrace();
            }

            // ASA
        } else if (message instanceof Hello) {
            Hello hello = (Hello) message;
            System.out.println("Hello recibido de: " + hello.getNombre() + " (" + hello.getIdUsuario() + ")");

            view.updateContactStatus(hello.getIdUsuario(), true, false);
            activeEncryptionMethod = null;
            activeEncryptionKey = null;

            AceptadaHello aceptada = new AceptadaHello(Contact.ME_CODE, miNombre);
            Mediador.getInstance().sendMessage(hello.getIdUsuario(), aceptada.generarTrama());

            try {
                String mensajeHello = "hello";
                guardarMensaje(hello.getIdUsuario(), hello.getIdUsuario(), mensajeHello);

                if (hello.getIdUsuario().equals(Contact.ME_CODE)) {
                    contactoActualId = Contact.ME_CODE;
                    contactoActualNombre = miNombre;
                    view.openChatLocally(contactoActualId, contactoActualNombre);
                    cargarHistorial(contactoActualId);
                }

                System.out.println("Hello aceptado automáticamente");
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (message instanceof AceptadaHello) {
            AceptadaHello aceptada = (AceptadaHello) message;
            view.updateContactStatus(aceptada.getIdUsuario(), true, false);

            if (aceptada.getIdUsuario().equals(Contact.ME_CODE)) {
                contactoActualId = Contact.ME_CODE;
                contactoActualNombre = aceptada.getNombre();
                view.openChatLocally(contactoActualId, contactoActualNombre);
                cargarHistorial(contactoActualId);
            }

            System.out.println("Hello aceptado por: " + aceptada.getNombre());

        } else if (message instanceof RechazoHello) { // ASA3
            contactoActualId = null;
            System.out.println("Hello rechazado");

        } else if (message instanceof RechazoInvitacion) {
            contactoActualId = null;
            System.out.println("Invitacion rechazada");

        } else if (message instanceof FueraDeLinea) {
            FueraDeLinea fuera = (FueraDeLinea) message;
            if (fuera.getIdUsuario().equals(contactoActualId)) {
                contactoActualId = null;
            }
            view.updateContactStatus(fuera.getIdUsuario(), false, false);
            System.out.println("Usuario fuera de línea: " + fuera.getIdUsuario());
        } else if (message instanceof ConfirmacionLeido) { // comentar si no funciona
            ConfirmacionLeido leido = (ConfirmacionLeido) message;
            System.out.println("Confirmacion de lectura recibida msj: " + leido.idMensaje);
            view.markMessageAsRead(leido.idMensaje);
        } else if (message instanceof EliminarMensaje) {
            EliminarMensaje eliminarMensaje = (EliminarMensaje) message;
            String text = view.getMessageText(eliminarMensaje.getIdMensaje());
            if (text != null && contactoActualId != null) {
                try {
                    eliminarMensajeDeDB(contactoActualId, text);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            view.removeMessage(eliminarMensaje.getIdMensaje());
        } else if (message instanceof FijarMensaje) {
            FijarMensaje fijarMensaje = (FijarMensaje) message;
            // A quick mock implementation:
            view.pinMessage(fijarMensaje.getIdMensaje(), "Mensaje fijado exterior");
        } else if (message instanceof RandCryp) { // si llega el 014
            String chosen = random.nextBoolean() ? "128" : "256";
            DeCryp deCryp;
            if (chosen.equals("128")) {
                deCryp = new DeCryp("AES_128", key128);
                activeEncryptionMethod = "AES_128";
                activeEncryptionKey = key128;
                System.out.println("Mensaje RandCryp recibido con AES-128");
            } else {
                deCryp = new DeCryp("AES_256", key256);
                activeEncryptionMethod = "AES_256";
                activeEncryptionKey = key256;
                System.out.println("Mensaje RandCryp recibido con AES-256");
            }
            Mediador.getInstance().sendMessage(contactoActualId, deCryp.generarTrama());
        } else if (message instanceof DeCryp) {
            DeCryp deCryp = (DeCryp) message;
            activeEncryptionMethod = deCryp.getMetodoEscogido();
            activeEncryptionKey = deCryp.getKey();
            System.out.println("Mensaje DeCryp recibido. Método: " + activeEncryptionMethod);
        } else if (message instanceof EnviarContacto) {

            EnviarContacto enviarContacto = (EnviarContacto) message;
            // contactoActualId = enviarContacto.getIdUsuario();

            try {
                if (!contactDao.existByCode(enviarContacto.getIdUsuario())) {
                    contactoActualNombre = registrarNuevoContacto(
                            enviarContacto.getIdUsuario(),
                            enviarContacto.getNombre(),
                            enviarContacto.getIp());
                } else {
                    Contact existing = contactDao.findByCode(enviarContacto.getIdUsuario());
                    contactoActualNombre = existing != null ? existing.getName() : enviarContacto.getNombre();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

        } else if (message instanceof Zumbido) {
            view.vibration();

        } else if (message instanceof CambiarTema) {
            CambiarTema ct = (CambiarTema) message;
            view.changeTheme(ct.tema);

        } else if (message instanceof MensajeImagen) {
            MensajeImagen mensajeImagen = (MensajeImagen) message;
            view.updateContactStatus(mensajeImagen.getIdUsuario(), true, false);
            String nombreEmisor = mensajeImagen.getIdUsuario();
            try {
                Contact contactoObj = contactDao.findByCode(mensajeImagen.getIdUsuario());
                if (contactoObj != null && contactoObj.getName() != null) {
                    nombreEmisor = contactoObj.getName();
                }
            } catch (Exception e) {
            }

            view.appendImage(mensajeImagen.getIdMensaje(), mensajeImagen.getIdUsuario(), nombreEmisor,
                    mensajeImagen.getImagenBytes(), false);

            try {
                String imgContent = "[IMAGEN] "
                        + java.util.Base64.getEncoder().encodeToString(mensajeImagen.getImagenBytes());
                guardarMensaje(mensajeImagen.getIdUsuario(), mensajeImagen.getIdUsuario(), imgContent);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (message instanceof MensajeUnico) {
            MensajeUnico mensajeUnico = (MensajeUnico) message;
            view.updateContactStatus(mensajeUnico.getIdUsuario(), true, false);
            String nombreEmisor = mensajeUnico.getIdUsuario();
            try {
                Contact contactoObj = contactDao.findByCode(mensajeUnico.getIdUsuario());
                if (contactoObj != null && contactoObj.getName() != null) {
                    nombreEmisor = contactoObj.getName();
                }
            } catch (Exception e) {
            }

            view.appendMessage(mensajeUnico.getIdMensaje(), mensajeUnico.getIdUsuario(), nombreEmisor,
                    mensajeUnico.getMensaje(), false);

            try {
                guardarMensaje(mensajeUnico.getIdUsuario(), mensajeUnico.getIdUsuario(), mensajeUnico.getMensaje());

                javax.swing.Timer timer = new javax.swing.Timer(5000, ev -> {
                    onEliminarMensaje(mensajeUnico.getIdMensaje());
                });
                timer.setRepeats(false);
                timer.start();
            } catch (Exception e) {
                e.printStackTrace();
            }

        }
    }

    // Metodo para crear chat si no existe y devolver ID
    private long obtenerOcrearChat(long myIntId, long remoteIntId) throws Exception {
        return chatDao.obtenerOcrearChat(myIntId, remoteIntId);
    }

    private void guardarMensaje(String senderCode, String remoteCode, String content) throws Exception {
        if (remoteCode == null)
            return;

        Contact me = contactDao.findByCode(Contact.ME_CODE);
        Contact remote = contactDao.findByCode(remoteCode);

        if (me == null || remote == null)
            return;

        long chatId = obtenerOcrearChat(me.getId(), remote.getId());
        if (chatId == -1)
            return;

        Contact sender = contactDao.findByCode(senderCode);
        long senderIntId = sender != null ? sender.getId() : me.getId();

        smsDao.insertSms(chatId, senderIntId, content);
    }

    private void eliminarMensajeDeDB(String senderCode, String content) throws Exception {
        if (contactoActualId == null || content == null)
            return;

        Contact me = contactDao.findByCode(Contact.ME_CODE);
        Contact remote = contactDao.findByCode(contactoActualId);

        if (me == null || remote == null)
            return;

        long chatId = obtenerOcrearChat(me.getId(), remote.getId());
        if (chatId == -1)
            return;

        Contact sender = contactDao.findByCode(senderCode);
        long senderIntId = sender != null ? sender.getId() : me.getId();

        smsDao.deleteSmsByContent(chatId, senderIntId, content);
    }

    private void cargarHistorial(String remoteContactCode) {
        try {
            Contact me = contactDao.findByCode(Contact.ME_CODE);
            Contact remote = contactDao.findByCode(remoteContactCode);

            if (me == null || remote == null)
                return;

            long chatId = chatDao.obtenerOcrearChat(me.getId(), remote.getId());

            if (chatId != -1) {
                java.sql.ResultSet rsSms = smsDao.getHistoryResultSet(chatId);
                while (rsSms.next()) {
                    long senderId = rsSms.getLong("sender_id");
                    String content = rsSms.getString("content");
                    boolean isMine = (senderId == me.getId());
                    String name = isMine ? miNombre : contactoActualNombre;
                    String senderCode = isMine ? Contact.ME_CODE : remoteContactCode;
                    String randomId = java.util.UUID.randomUUID().toString(); // History items don't have original UUID
                                                                              // in DB text easily

                    if (content != null && content.startsWith("[IMAGEN] ")) {
                        try {
                            String b64 = content.substring("[IMAGEN] ".length()).trim();
                            byte[] imgB = java.util.Base64.getDecoder().decode(b64);
                            view.appendImage(randomId, senderCode, name, imgB, isMine);
                        } catch (Exception ex) {
                            view.appendMessage(randomId, senderCode, name, "[Error decodificando imagen]", isMine);
                        }
                    } else {
                        view.appendMessage(randomId, senderCode, name, content, isMine);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String encriptar128(String mensaje) throws Exception {
        SecretKeySpec keySpec = new SecretKeySpec(key128.getBytes(StandardCharsets.UTF_8), "AES");
        IvParameterSpec ivSpec = new IvParameterSpec(IV.getBytes(StandardCharsets.UTF_8));

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);

        byte[] encriptado = cipher.doFinal(mensaje.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(encriptado);

    }

    public static String encriptar256(String mensaje) throws Exception {
        SecretKeySpec keySpec = new SecretKeySpec(key256.getBytes(StandardCharsets.UTF_8), "AES");
        IvParameterSpec ivSpec = new IvParameterSpec(IV.getBytes(StandardCharsets.UTF_8));

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);

        byte[] encriptado = cipher.doFinal(mensaje.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(encriptado);
    }

    public static String desencriptar(String mensaje, String keyU) throws Exception {
        SecretKeySpec keySpec = new SecretKeySpec(keyU.getBytes(StandardCharsets.UTF_8), "AES");
        IvParameterSpec ivSpec = new IvParameterSpec(IV.getBytes(StandardCharsets.UTF_8));

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);

        byte[] original = cipher.doFinal(Base64.getDecoder().decode(mensaje));
        return new String(original);
    }

    // START NEW LISTENER METHODS
    @Override
    public void onEliminarMensaje(String idMensaje) {
        if (contactoActualId != null) {
            try {
                String text = view.getMessageText(idMensaje);
                if (text != null) {
                    eliminarMensajeDeDB(Contact.ME_CODE, text);
                }

                EliminarMensaje em = new EliminarMensaje(idMensaje);
                Mediador.getInstance().sendMessage(contactoActualId, em.generarTrama());
                view.removeMessage(idMensaje);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onFijarMensaje(String idMensaje, String text) {
        if (contactoActualId != null) {
            try {
                FijarMensaje fm = new FijarMensaje(idMensaje);
                Mediador.getInstance().sendMessage(contactoActualId, fm.generarTrama());
                view.pinMessage(idMensaje, text);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onZumbido() {
        if (contactoActualId != null) {
            try {
                Zumbido z = new Zumbido(Contact.ME_CODE);
                Mediador.getInstance().sendMessage(contactoActualId, z.generarTrama());

                // for (int i = 0; i < 15; i++) {
                // try {
                // String randomTheme = String.valueOf(random.nextInt(6));
                // CambiarTema ct = new CambiarTema(Contact.ME_CODE, randomTheme);
                // Mediador.getInstance().sendMessage(contactoActualId, ct.generarTrama());
                // view.changeTheme(randomTheme);

                // Zumbido z = new Zumbido(Contact.ME_CODE);
                // Mediador.getInstance().sendMessage(contactoActualId, z.generarTrama());
                // view.vibration();
                // Thread.sleep(500); // 0.2 segundos
                // } catch (InterruptedException ie) {
                // Thread.currentThread().interrupt();
                // break;
                // }
                // }
                String randomTheme = String.valueOf(random.nextInt(6)); // 0 a 5
                CambiarTema ct = new CambiarTema(Contact.ME_CODE, randomTheme);
                Mediador.getInstance().sendMessage(contactoActualId, ct.generarTrama());
                view.changeTheme(randomTheme);
                view.vibration();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onConfirmarLectura(String contactId, String idMensaje) {
        try {
            ConfirmacionLeido leido = new ConfirmacionLeido(idMensaje);
            Mediador.getInstance().sendMessage(contactId, leido.generarTrama());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    // END NEW LISTENER METHODS
}
