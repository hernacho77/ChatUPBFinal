package edu.upb.chatupb_v2.controlador;

import edu.upb.chatupb_v2.model.Network.SocketClient;

import java.util.HashMap;

import edu.upb.chatupb_v2.model.Network.SocketListener;
import edu.upb.chatupb_v2.model.message.FueraDeLinea;
import edu.upb.chatupb_v2.model.message.Hello;
import edu.upb.chatupb_v2.model.message.Invitacion;
import edu.upb.chatupb_v2.model.message.Message;
import edu.upb.chatupb_v2.model.repository.Contact;

public class Mediador implements SocketListener {

    private static final Mediador mediador = new Mediador();

    private Mediador() {
        this.clientes = new HashMap<>();
    }

    private SocketListener uiListener;

    public void setUiListener(SocketListener uiListener) {
        this.uiListener = uiListener;
    }

    @Override
    public void onMessage(Message message) throws java.sql.SQLException, java.net.ConnectException {
        if (uiListener != null) {
            uiListener.onMessage(message);
        }
    }

    public static Mediador getInstance() {
        return mediador;
    }

    HashMap<String, SocketClient> clientes;





    public void addClient(String userId, SocketClient client) {
        if (client == null || userId == null) {
            return;
        }
        this.clientes.put(userId, client);
        System.out.println("Cliente registrado: " + userId + " - " + client.getIp());
    }

    public void removeClient(String userId) {
        this.clientes.remove(userId);
        System.out.println("Cliente removido: " + userId);
    }

    public void sendMessage(String userId, String trama) {
        SocketClient client = this.clientes.get(userId);
        if (client == null) {
            throw new RuntimeException("Esa persona no esta conectada");
        }
        try {
            client.send(trama);
        } catch (Exception e) {
            throw new RuntimeException("Esa persona no esta conectada");
        }
    }

    public void sendMessage(String userId, Message message) {
        SocketClient client = this.clientes.get(userId);
        if (client == null) {
            throw new RuntimeException("Esa persona no esta conectada");
        }
        try {
            message.execute(client);
        } catch (Exception e) {
            throw new RuntimeException("Esa persona no esta conectada");
        }
    }

    public SocketClient getClient(String userId) {
        return this.clientes.get(userId);
    }

    public java.util.Collection<SocketClient> getClients() {
        return this.clientes.values();
    }

    public void conectar(String ip, String miId, String miNombre) {
        try {
            SocketClient client = new SocketClient(ip);
            client.addListener(this);
            new Thread(client).start();

            Invitacion invitacion = new Invitacion(miId, miNombre);
            client.send(invitacion.generarTrama());
        } catch (java.io.IOException e) {
            throw new RuntimeException("Esa persona no esta conectada");
        }
    }

    // ASA
    public void conectarConHello(String ip, String miId, String miNombre, String forcedTargetCode) {
        try {
            SocketClient client = new SocketClient(ip);
            client.addListener(this);
            new Thread(client).start();

            this.addClient(forcedTargetCode, client);

            Hello hello = new Hello(
                    miId, miNombre);
            client.send(hello.generarTrama());
        } catch (java.io.IOException e) {
            throw new RuntimeException("Esa persona no esta conectada");
        }
    }

    public void establecerOffLineATodos() {
        new Thread(() -> {
            try {
                FueraDeLinea offline = new FueraDeLinea(
                        Contact.ME_CODE);
                for (SocketClient offClient : this.clientes.values()) {
                    try {
                        offClient.send(offline.generarTrama());
                        offClient.close();
                        System.out.println("OffLine enviado a: " + offClient.getIp());
                    } catch (java.io.IOException e) {
                        System.out.println(e.getMessage());
                    }
                }
                this.clientes.clear();
            } catch (Exception e) {
                System.out.println("Error al enviar OffLine a contactos: " + e.getMessage());
            }
        }).start();
    }
}
