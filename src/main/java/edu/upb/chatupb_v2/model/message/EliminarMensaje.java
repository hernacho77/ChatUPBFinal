package edu.upb.chatupb_v2.model.message;

import java.util.Base64;
import java.util.regex.Pattern;

public class EliminarMensaje extends Message{

    private String idMensaje;

    public EliminarMensaje() {
        super("009");
    }

    public EliminarMensaje(String idMensaje){
        super("009");
        this.idMensaje = idMensaje;
    }

    public static EliminarMensaje parse(String trama) {
        String[] split = trama.split(Pattern.quote("|"));
        if(split.length != 2) {
            throw new IllegalArgumentException("Formato de trama no valido");
        }
        return new EliminarMensaje(split[1]);
    }

    @Override
    public String generarTrama() {
        return getCodigo() + "|" + idMensaje;
    }

    public String getIdMensaje() {
        return idMensaje;
    }
    public void setIdMensaje(String idMensaje) {
        this.idMensaje = idMensaje;
    }


}
