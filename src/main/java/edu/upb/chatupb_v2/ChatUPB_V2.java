/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package edu.upb.chatupb_v2;

import edu.upb.chatupb_v2.controlador.Mediador;
import edu.upb.chatupb_v2.controlador.MainController;
import edu.upb.chatupb_v2.model.Network.ChatServer;
import edu.upb.chatupb_v2.vista.ChatUI;

public class ChatUPB_V2 {

    public static void main(String[] args) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(ChatUPB_V2.class.getName())
                    .log(java.util.logging.Level.SEVERE, null, ex);
        }

        // 1. Crear la Vista
        final ChatUI chatUI = new ChatUI();

        // 2. Crear el Controlador e inyectarle la Vista
        final MainController mainController = new MainController(chatUI);

        // 3. Inyectar el Controlador como listener en la Vista
        chatUI.setListener(mainController);

        // 4. Conectar el Mediador al Controlador
        Mediador.getInstance().setUiListener(mainController);

        // 5. Inicializar el controlador (carga contactos, etc.)
        mainController.init();

        // 6. Mostrar la UI
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                chatUI.setVisible(true);
            }
        });

        // 7. Iniciar el servidor de chat (modelo)
        try {
            ChatServer chatServer = new ChatServer();
            chatServer.start();
            chatServer.addListener(Mediador.getInstance());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}