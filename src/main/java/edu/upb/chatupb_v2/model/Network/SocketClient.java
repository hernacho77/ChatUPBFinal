/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.upb.chatupb_v2.model.Network;

import edu.upb.chatupb_v2.controlador.Mediador;
import edu.upb.chatupb_v2.model.message.*;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ConnectException;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * @author rlaredo
 */
public class SocketClient extends Thread {
    private final Socket socket;
    private final String ip;
    private final DataOutputStream dout;
    private final BufferedReader br;
    private List<SocketListener> socketListener = new ArrayList<>();

    public SocketClient(Socket socket) throws IOException {
        this.socket = socket;
        this.ip = socket.getInetAddress().getHostAddress();
        dout = new DataOutputStream(socket.getOutputStream());
        br = new BufferedReader(new InputStreamReader(this.socket.getInputStream()));
    }

    public SocketClient(String ip) throws IOException {
        this.socket = new Socket(ip, 1900);
        this.ip = ip;
        dout = new DataOutputStream(socket.getOutputStream());
        br = new BufferedReader(new InputStreamReader(this.socket.getInputStream()));
    }

    public void addListener(SocketListener listener) {
        this.socketListener.add(listener);
    }

    @Override
    public void run() {
        try {
            String message;
            while ((message = br.readLine()) != null) {
                System.out.println(message);
                String split[] = message.split(Pattern.quote("|"));
                if (split.length == 0) {
                    return;
                }
                System.out.println("Llego");
                switch (split[0]) {
                    case "001": {
                        System.out.println("Es invitacion");
                        Invitacion invitacion = Invitacion.parse(message);
                        invitacion.setIp(this.ip);
                        Mediador.getInstance().addClient(invitacion.getIdUsuario(), this);
                        notificar(invitacion);
                        break;
                    }
                    case "002": {
                        System.out.println("Invitacion aceptada");
                        AceptadaInvitacion aceptada = AceptadaInvitacion.parse(message);
                        aceptada.setIp(this.ip);
                        Mediador.getInstance().addClient(aceptada.getIdUsuario(), this);
                        notificar(aceptada);
                        break;
                    }
                    case "003": {
                        System.out.println("Invitacion rechazada");
                        RechazoInvitacion rechazo = RechazoInvitacion.parse(message);
                        rechazo.setIp(this.ip);
                        notificar(rechazo);
                        break;
                    }
                    case "004": {
                        System.out.println("Hello (004 Recibido)");
                        Hello hello = Hello.parse(message);
                        hello.setIp(this.ip);
                        Mediador.getInstance().addClient(hello.getIdUsuario(), this);
                        notificar(hello);
                        break;
                    }
                    case "005": {
                        System.out.println("Hello aceptado");
                        AceptadaHello aceptada = AceptadaHello.parse(message);
                        aceptada.setIp(this.ip);
                        Mediador.getInstance().addClient(aceptada.getIdUsuario(), this);
                        notificar(aceptada);
                        break;
                    }
                    case "006": {
                        System.out.println("Hello rechazado");
                        RechazoHello rechazo = RechazoHello.parse(message);
                        rechazo.setIp(this.ip);
                        notificar(rechazo);
                        break;
                    }
                    case "007": {
                        System.out.println("Mensaje de chat recibido");
                        MensajeChat mensajeChat = MensajeChat.parse(message);
                        mensajeChat.setIp(this.ip);
                        notificar(mensajeChat);
                        break;
                    }
                    case "008": {
                        System.out.println("Mensaje Leido recibido (008)");
                        ConfirmacionLeido leido = ConfirmacionLeido.parse(message);
                        leido.setIp(this.ip);
                        notificar(leido);
                        break;
                    }
                    case "010": {
                        System.out.println("Zumbido recibido");
                        Zumbido zumbido = Zumbido.parse(message);
                        zumbido.setIp(this.ip);
                        notificar(zumbido);
                        break;
                    }
                    case "021": {
                        System.out.println("Mensaje de imagen recibido");
                        MensajeImagen mensajeImagen = MensajeImagen.parse(message);
                        mensajeImagen.setIp(this.ip);
                        notificar(mensajeImagen);
                        break;
                    }
                    case "0018": {
                        System.out.println("Mensaje Fuera de linea recibido");
                        FueraDeLinea fueraDeLinea = FueraDeLinea.parse(message);
                        fueraDeLinea.setIp(this.ip);
                        Mediador.getInstance().removeClient(fueraDeLinea.getIdUsuario());
                        notificar(fueraDeLinea);
                        break;
                    }
                    case "009": {
                        System.out.println("Mensaje Eliminar recibido");
                        EliminarMensaje eliminarMensaje = EliminarMensaje.parse(message);
                        eliminarMensaje.setIp(this.ip);
                        notificar(eliminarMensaje);
                        break;
                    }
                    case "011": {
                        System.out.println("Mensaje Fijar recibido");
                        FijarMensaje fijarMensaje = FijarMensaje.parse(message);
                        fijarMensaje.setIp(this.ip);
                        notificar(fijarMensaje);
                        break;
                    }
                    case "012": {
                        System.out.println("Mensaje Unic recibido");
                        MensajeUnico mensajeUnico = MensajeUnico.parse(message);
                        mensajeUnico.setIp(this.ip);
                        notificar(mensajeUnico);
                        break;
                    }
                    case "014": {
                        System.out.println("Mensaje RandCryp recibido");
                        RandCryp randCryp = RandCryp.parse(message);
                        randCryp.setIp(this.ip);
                        notificar(randCryp);
                        break;
                    }
                    case "013": {
                        System.out.println("Mensaje Cambiar Tema recibido");
                        CambiarTema cambiarTema = CambiarTema.parse(message);
                        notificar(cambiarTema);
                        break;
                    }
                    case "015": {
                        System.out.println("Mensaje DeCryp recibido");
                        DeCryp deCryp = DeCryp.parse(message);
                        deCryp.setIp(this.ip);
                        notificar(deCryp);
                        break;
                    }
                    case "020": {
                        System.out.println("Contacto recibido");
                        EnviarContacto enviarContacto = EnviarContacto.parse(message);
                        enviarContacto.setIp(this.ip);
                        Mediador.getInstance().addClient(enviarContacto.getIdUsuario(), this);
                        notificar(enviarContacto);
                        break;
                    }
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void notificar(Message message) {
        for (SocketListener listener : socketListener) {
            java.awt.EventQueue.invokeLater(() -> {
                try {
                    listener.onMessage(message);
                } catch (ConnectException | java.sql.SQLException e) {
                    throw new RuntimeException(e);
                }
            });
        }
    }

    public void send(String message) throws IOException {
        message = message + System.lineSeparator();
        try {
            dout.write(message.getBytes("UTF-8"));
            dout.flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void close() {
        try {
            this.socket.close();
            this.br.close();
            this.dout.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String getIp() {
        return ip;
    }
}
