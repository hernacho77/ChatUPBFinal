package edu.upb.chatupb_v2.model.message;

import java.util.regex.Pattern;

public class ConfirmacionLeido extends Message {

    public String idMensaje;

    public ConfirmacionLeido(String idMensaje) {
        super("008");
        this.idMensaje = idMensaje;
    }

    public static ConfirmacionLeido parse(String trama) {
        String[] split = trama.split(Pattern.quote("|"));
        if (split.length < 2) {
            throw new IllegalArgumentException("Formato de trama no valido");
        }
        return new ConfirmacionLeido(split[1]);
    }

    @Override
    public String generarTrama() {
        return getCodigo() + "|" + idMensaje;
    }
}
