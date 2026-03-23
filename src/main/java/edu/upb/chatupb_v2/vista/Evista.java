package edu.upb.chatupb_v2.vista;

import java.util.List;

/**
 * Interfaz que define los métodos que el Controlador puede llamar en la Vista.
 * No depende del Modelo en absoluto.
 */
public interface Evista {
    void onLoad(List<String> contacts);

    void showMessageDialog(String message, String title, int messageType);

    int showConfirmDialog(String message, String title);

    String showInputDialog(String message, String title, int maxLength);

    void addContactToList(String contact);

    void openChatLocally(String code, String name);

    void vibration();

    // NUEVOS METODOS ANADIDOS
    void appendMessage(String idMensaje, String contactCode, String name, String text, boolean isMine);

    void appendImage(String idMensaje, String contactCode, String name, byte[] imageBytes, boolean isMine);

    void removeMessage(String idMensaje);

    void pinMessage(String idMensaje, String text);

    void markMessageAsRead(String idMensaje);

    void updateContactStatus(String code, boolean isOnline, boolean hasUnread);

    void changeTheme(String themeId);

    String getMessageText(String idMensaje);
}
