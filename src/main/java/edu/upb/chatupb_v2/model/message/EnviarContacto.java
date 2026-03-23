package edu.upb.chatupb_v2.model.message;

import java.util.regex.Pattern;

public class EnviarContacto extends Message {

    private String idUsuario;
    private String ip;
    private String nombre;

    public EnviarContacto() {
        super("020");
    }

    public EnviarContacto(String idUsuario, String nombre, String ip) {
        super("020");
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.ip = ip;
    }

    public static EnviarContacto parse(String trama) {
        String[] split = trama.split(Pattern.quote("|"));
        if(split.length != 4) {
            throw new IllegalArgumentException("Formato de trama no valido");
        }
        return new EnviarContacto(split[1], split[2], split[3]);
    }

    @Override
    public String generarTrama() {
        return getCodigo() + "|" +idUsuario + "|" + nombre + "|" + ip + System.lineSeparator();
    }

    public String getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(String idUsuario) {
        this.idUsuario = idUsuario;
    }
    public String getIp() {
        return ip;
    }

    public String getNombre(){
        return nombre;
    }

    public void setNombre(String ip) {
        this.ip = ip;
    }



}
