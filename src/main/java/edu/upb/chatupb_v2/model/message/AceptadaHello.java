package edu.upb.chatupb_v2.model.message;

import java.util.regex.Pattern;

public class AceptadaHello extends Message {

    private String idUsuario;
    private String nombre;

    public AceptadaHello() {
        super("005");
    }

    public AceptadaHello(String idUsuario, String nombre) {
        super("005");
        this.idUsuario = idUsuario;
        this.nombre = nombre;
    }

    public static AceptadaHello parse(String trama) {
        String[] split = trama.split(Pattern.quote("|"));
        if (split.length != 2) {
            throw new IllegalArgumentException("Formato de trama 005 no valido");
        }
        return new AceptadaHello(split[0], split[1]);
    }

    @Override
    public String generarTrama() {
        return getCodigo() + "|" + idUsuario;
    }

    public String getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(String idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
