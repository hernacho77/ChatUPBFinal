package edu.upb.chatupb_v2.model.message;

import java.util.regex.Pattern;

public class DeCryp extends Message {

    private String metodoEscogido;
    private String key;

    public DeCryp() {
        super("015");
    }

    public DeCryp(String metodoEscogido, String key) {
        super("015");
        this.metodoEscogido = metodoEscogido;
        this.key = key;
    }

    public static DeCryp parse(String trama) {
        String[] split = trama.split(Pattern.quote("|"));
        if (split.length != 3) {
            throw new IllegalArgumentException("Formato de trama no valido");
        }
        return new DeCryp(split[1], split[2]);
    }

    @Override
    public String generarTrama() {
        return getCodigo() + "|" + metodoEscogido + "|" + key + System.lineSeparator();
    }

    public String getMetodoEscogido() {
        return metodoEscogido;
    }

    public String getKey() {
        return key;
    }

}
