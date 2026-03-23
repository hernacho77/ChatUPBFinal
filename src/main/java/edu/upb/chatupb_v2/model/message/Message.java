package edu.upb.chatupb_v2.model.message;

import edu.upb.chatupb_v2.model.Network.SocketClient;

public abstract class Message {
    private String codigo;
    private String ip;

    public Message(String codigo) {
        this.codigo = codigo;
    }
    public String getCodigo() {
        return codigo;
    }
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getIp() {
        return ip;
    }
    public void setIp(String ip) { //no se deberia de poder modificar la ip, solo por prueba esta comentado
        this.ip = ip;
    }

//    public String setIp(String ip) {
//        this.ip = ip;
//        return ip;
//    }

    public abstract String generarTrama();

    public void execute(SocketClient client) throws java.io.IOException {
        client.send(generarTrama());
    }
}

