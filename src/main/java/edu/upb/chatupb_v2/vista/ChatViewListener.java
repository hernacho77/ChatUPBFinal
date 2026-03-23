package edu.upb.chatupb_v2.vista;

/**
 * Interfaz de callback para que la Vista notifique acciones al Controlador.
 * La Vista NO conoce al Controlador ni al Modelo; solo conoce esta interfaz.
 */
public interface ChatViewListener {

    void onConectar(String ip);

    void onConectarHello(String contactCode);

    void onEnviarMensaje(String mensaje);

    void onEnviarUnico(String mensaje);

    void onEnviarImagen(byte[] imagenBytes);

    void onOffline();

    void onUsoBien();

    // NUEVOS METODOS AÑADIDOS
    void onEliminarMensaje(String idMensaje);

    void onFijarMensaje(String idMensaje, String text);

    void onZumbido();

    void onConfirmarLectura(String contactId, String idMensaje);
}
