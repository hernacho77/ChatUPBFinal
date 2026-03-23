package edu.upb.chatupb_v2.model.message;

import java.util.regex.Pattern;

public class MensajeChat extends Message {

    private String idUsuario;
    private String idMensaje;
    private String mensaje;

    public MensajeChat() {
        super("007");
    }

    public MensajeChat(String idUsuario, String idMensaje, String mensaje) {
        super("007");
        this.idUsuario = idUsuario;
        this.idMensaje = idMensaje;
        this.mensaje = mensaje;
    }

    public static MensajeChat parse(String trama) {
        String[] split = trama.split(Pattern.quote("|"));
        if (split.length != 4) {
            throw new IllegalArgumentException("Formato de trama no valido");
        }
        return new MensajeChat(split[1], split[2], split[3]);
    }

    @Override
    public String generarTrama() {
        return getCodigo() + "|" + idUsuario + "|" + idMensaje + "|" + mensaje;
    }

    public String getIdUsuario() {
        return idUsuario;
    }

    public String getIdMensaje() {
        return idMensaje;
    }

    public String getMensaje() {
        return mensaje;
    }
}


