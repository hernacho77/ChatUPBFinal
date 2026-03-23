package edu.upb.chatupb_v2.model.message;

import java.util.Base64;
import java.util.regex.Pattern;

public class MensajeImagen extends Message {
    private String idUsuario;
    private String idMensaje;
    private byte[] imagenBytes;

    public MensajeImagen() {
        super("021");
    }

    public MensajeImagen(String idUsuario, String idMensaje, byte[] imagenBytes) {
        super("021");
        this.idUsuario = idUsuario;
        this.idMensaje = idMensaje;
        this.imagenBytes = imagenBytes;
    }

    public static MensajeImagen parse(String trama) {
        String[] split = trama.split(Pattern.quote("|"));
        if (split.length != 4) {
            throw new IllegalArgumentException("Formato de trama no valido para MensajeImagen");
        }
        byte[] imagenBytes = Base64.getDecoder().decode(split[3]);
        return new MensajeImagen(split[1], split[2], imagenBytes);
    }

    @Override
    public String generarTrama() {
        String base64Image = Base64.getEncoder().encodeToString(imagenBytes);
        return getCodigo() + "|" + idUsuario + "|" + idMensaje + "|" + base64Image;
    }

    public String getIdUsuario() {
        return idUsuario;
    }

    public String getIdMensaje() {
        return idMensaje;
    }

    public byte[] getImagenBytes() {
        return imagenBytes;
    }
}
