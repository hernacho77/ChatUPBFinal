package edu.upb.chatupb_v2.model.message;


import java.util.regex.Pattern;

public class FueraDeLinea extends Message {

    private String idUsuario;

    public FueraDeLinea() {
        super("0018");
    }

    public FueraDeLinea(String idUsuario) {
        super("0018");
        this.idUsuario = idUsuario;
    }

    public static FueraDeLinea parse(String trama) {
        String[] split = trama.split(Pattern.quote("|"));
        if (split.length != 2) {
            throw new IllegalArgumentException("Formato de trama incorrecto");
        }
        return new FueraDeLinea(split[1]);
    }

    @Override
    public String generarTrama() {
        return getCodigo() + "|" + idUsuario + System.lineSeparator();
    }

    public String getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(String idUsuario) {
        this.idUsuario = idUsuario;
    }
}

