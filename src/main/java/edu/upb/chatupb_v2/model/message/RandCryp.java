package edu.upb.chatupb_v2.model.message;

import java.util.regex.Pattern;

public class RandCryp extends Message{

    private String aes128;
    private String aes256;
    private String comandos;

    public RandCryp(){
        super("014");
    }

    public RandCryp(String comandos){
        super("014");
        this.aes128 = aes128;
        this.aes256 = aes256;
        this.comandos = comandos;
    }

    public static RandCryp parse(String trama) {
        String[] split = trama.split(Pattern.quote("|"));
        if(split.length != 2) {
            throw new IllegalArgumentException("Formato de trama no valido");
        }
        return new RandCryp(split[1]);
    }

    @Override
    public String generarTrama() {
//        return getCodigo() +"|" + aes128 +"|" + aes256 + System.lineSeparator();
        return getCodigo() +"|" + comandos + System.lineSeparator();
    }

}
