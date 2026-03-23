package edu.upb.chatupb_v2.model.message;

import java.util.regex.Pattern;

public class CambiarTema extends Message{

    public String idUsuario;
    public String tema;

    public CambiarTema() {
        super("013");
    }

    public CambiarTema(String idUsuario, String tema) {
        super("013");
        this.idUsuario = idUsuario;
        this.tema = tema;
    }

    public static CambiarTema parse(String trama) {
        String[] split = trama.split(Pattern.quote("|"));
        if (split.length != 3) {
            throw new IllegalArgumentException("Formato de trama no valido");
        }
        return new CambiarTema(split[1], split[2]);
    }

    @Override
    public String generarTrama() {
        return getCodigo() + "|" + idUsuario + "|" + tema;
    }

}
