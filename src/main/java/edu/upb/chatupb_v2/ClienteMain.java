package edu.upb.chatupb_v2;

import edu.upb.chatupb_v2.model.Network.SocketClient;

public class ClienteMain {
    public static void main(String[] args) {
        try {
            SocketClient socketClient = new SocketClient("localhost");
            socketClient.start();

            socketClient.send("Hello");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

