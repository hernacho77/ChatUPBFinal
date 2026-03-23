package edu.upb.chatupb_v2.model.message;

public class RechazoHello extends Message {

    public RechazoHello() {
        super("006");
    }

    public static RechazoHello parse(String trama) {
        return new RechazoHello();
    }

    @Override
    public String generarTrama() {
        return getCodigo() + System.lineSeparator();
    }

}
