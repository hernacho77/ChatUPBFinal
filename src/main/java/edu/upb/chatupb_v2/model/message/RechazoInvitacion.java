package edu.upb.chatupb_v2.model.message;

public class RechazoInvitacion extends Message {

    public RechazoInvitacion() {
        super("003");
    }

    public static RechazoInvitacion parse(String trama) {
        return new RechazoInvitacion();
    }

    @Override
    public String generarTrama() {
        return getCodigo() + System.lineSeparator();
    }

}

