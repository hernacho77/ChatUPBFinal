package edu.upb.chatupb_v2.vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.dnd.*;
import java.awt.event.*;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.io.ByteArrayInputStream;
import javax.imageio.ImageIO;

public class ChatUI extends JFrame implements Evista {

    private ChatViewListener listener;

    // Colores mate
    private final Color BG_DARK = new Color(30, 31, 34);
    private final Color BG_MEDIUM = new Color(43, 45, 49);
    private final Color BG_LIGHT = new Color(56, 58, 64);
    private final Color TEXT_PRIMARY = new Color(219, 222, 225);
    private final Color TEXT_MUTED = new Color(148, 155, 164);
    private final Color ONLINE_COLOR = new Color(35, 165, 89);
    private final Color OFFLINE_COLOR = new Color(242, 63, 67);
    private final Color PIN_BG = new Color(27, 27, 27);
    private final Color MINE_MSG_BG = new Color(88, 101, 242);
    private final Color THEIRS_MSG_BG = new Color(56, 58, 64);

    // Header panels
    private JPanel jpTopHeader;
    private JLabel jlTitle;

    private JList<ContactItem> jlContactos;
    private DefaultListModel<ContactItem> listModel;

    private JPanel jpChatContainer;
    private JLabel jlPinnedMessage;
    private JPanel jpMessagesArea;
    private JScrollPane jpMessagesScroll;

    private JTextField jtMensaje;
    private JButton jBtnEnviar;
    private JButton jBtnZumbido;
    private JButton jBtnUsoBien;

    private String currentChatCode = null;
    private Map<String, ContactItem> contactsMap = new HashMap<>();
    private Map<String, JPanel> localMessagesPanelMap = new HashMap<>();
    private Map<String, String> localMessagesTextMap = new HashMap<>();
    private Map<String, JLabel> ticksMap = new HashMap<>();

    public ChatUI() {
        initComponents();
        setupDragAndDrop();
        initWindowProperties();
    }

    public void setListener(ChatViewListener listener) {
        this.listener = listener;
    }

    private void initComponents() {
        setTitle("Aplicacion ChatsitoUPB");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setBackground(BG_DARK);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_DARK);

        // lista de contactos
        JPanel jpLeft = new JPanel(new BorderLayout());
        jpLeft.setBackground(BG_DARK);
        jpLeft.setPreferredSize(new Dimension(280, 0));
        jpLeft.setBorder(new MatteBorder(0, 0, 0, 1, BG_LIGHT));

        // Left Header
        JPanel jpLeftHead = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 10));
        jpLeftHead.setBackground(BG_DARK);
        jBtnUsoBien = createFlatButton("Uso Bien");
        JButton btnOffline = createFlatButton("Offline");
        JButton btnConnect = createFlatButton("Conectar");

        jBtnUsoBien.addActionListener(e -> {
            if (listener != null)
                listener.onUsoBien();
        });
        btnOffline.addActionListener(e -> {
            if (listener != null)
                listener.onOffline();
        });
        btnConnect.addActionListener(e -> {
            String ip = JOptionPane.showInputDialog(this, "Ingresa IP a conectar:");
            if (ip != null && !ip.trim().isEmpty() && listener != null)
                listener.onConectar(ip.trim());
        });

        jpLeftHead.add(btnConnect);
        jpLeftHead.add(btnOffline);
        jpLeftHead.add(jBtnUsoBien);
        jpLeft.add(jpLeftHead, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();
        jlContactos = new JList<>(listModel);
        jlContactos.setBackground(BG_DARK);
        jlContactos.setForeground(TEXT_PRIMARY);
        jlContactos.setCellRenderer(new ContactListRenderer());
        jlContactos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        jlContactos.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    ContactItem item = jlContactos.getSelectedValue();
                    if (item != null && listener != null) {
                        currentChatCode = item.code;
                        item.unreadCount = 0;
                        jlContactos.repaint();
                        jlTitle.setText("Chateando con Pepe y: " + item.name);
                        jpMessagesArea.removeAll();
                        localMessagesPanelMap.clear();
                        jpMessagesArea.revalidate();
                        jpMessagesArea.repaint();
                        listener.onConectarHello(item.code);
                    }
                }
            }
        });

        JScrollPane scrollContacts = new JScrollPane(jlContactos);
        scrollContacts.setBorder(null);
        jpLeft.add(scrollContacts, BorderLayout.CENTER);

        // Area del CHAD
        jpChatContainer = new JPanel(new BorderLayout());
        jpChatContainer.setBackground(BG_MEDIUM);

        // Header del centro
        jpTopHeader = new JPanel(new BorderLayout());
        jpTopHeader.setBackground(BG_LIGHT);
        jpTopHeader.setBorder(new EmptyBorder(15, 20, 15, 20));
        jlTitle = new JLabel("No estas chateando con nadies");
        jlTitle.setForeground(TEXT_PRIMARY);
        jlTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        jpTopHeader.add(jlTitle, BorderLayout.CENTER);

        jlPinnedMessage = new JLabel("");
        jlPinnedMessage.setForeground(new Color(255, 215, 0));
        jlPinnedMessage.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        jlPinnedMessage.setBorder(new EmptyBorder(5, 0, 0, 0));
        jlPinnedMessage.setVisible(false);
        jpTopHeader.add(jlPinnedMessage, BorderLayout.SOUTH);

        jpChatContainer.add(jpTopHeader, BorderLayout.NORTH);

        // Area de mensajes
        jpMessagesArea = new JPanel();
        jpMessagesArea.setLayout(new BoxLayout(jpMessagesArea, BoxLayout.Y_AXIS));
        jpMessagesArea.setBackground(BG_MEDIUM);
        jpMessagesArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        jpMessagesScroll = new JScrollPane(jpMessagesArea);
        jpMessagesScroll.setBorder(null);
        jpMessagesScroll.getVerticalScrollBar().setUnitIncrement(16);
        jpChatContainer.add(jpMessagesScroll, BorderLayout.CENTER);

        // Input Area
        JPanel jpInputParent = new JPanel(new BorderLayout());
        jpInputParent.setBackground(BG_MEDIUM);
        jpInputParent.setBorder(new EmptyBorder(15, 20, 15, 20));

        JPanel jpInput = new JPanel(new BorderLayout(10, 0));
        jpInput.setBackground(BG_LIGHT);
        jpInput.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(75, 77, 84), 1, true),
                new EmptyBorder(10, 15, 10, 15)));

        jtMensaje = new JTextField();
        jtMensaje.setBackground(BG_LIGHT);
        jtMensaje.setForeground(TEXT_PRIMARY);
        jtMensaje.setCaretColor(TEXT_PRIMARY);
        jtMensaje.setBorder(null);
        jtMensaje.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        jtMensaje.addActionListener(e -> sendAction());

        JPanel jpButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        jpButtons.setBackground(BG_LIGHT);

        jBtnZumbido = createFlatButton("Zumbido");
        jBtnZumbido.setBackground(new Color(218, 165, 32));
        jBtnZumbido.setForeground(Color.WHITE);
        jBtnZumbido.addActionListener(e -> {
            if (listener != null)
                listener.onZumbido();
        });

        jBtnEnviar = createFlatButton("Enviar");
        jBtnEnviar.setBackground(ONLINE_COLOR);
        jBtnEnviar.setForeground(Color.WHITE);
        jBtnEnviar.addActionListener(e -> sendAction());

        jpButtons.add(jBtnZumbido);
        jpButtons.add(jBtnEnviar);

        jpInput.add(jtMensaje, BorderLayout.CENTER);
        jpInput.add(jpButtons, BorderLayout.EAST);
        jpInputParent.add(jpInput, BorderLayout.CENTER);

        jpChatContainer.add(jpInputParent, BorderLayout.SOUTH);

        mainPanel.add(jpLeft, BorderLayout.WEST);
        mainPanel.add(jpChatContainer, BorderLayout.CENTER);

        setContentPane(mainPanel);
    }

    private JButton createFlatButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(TEXT_PRIMARY);
        btn.setBackground(BG_LIGHT);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 1, 1, 1, new Color(75, 77, 84)),
                new EmptyBorder(5, 15, 5, 15)));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void initWindowProperties() {
        UIManager.put("ScrollBar.thumb", new javax.swing.plaf.ColorUIResource(BG_LIGHT));
        UIManager.put("ScrollBar.track", new javax.swing.plaf.ColorUIResource(BG_DARK));
    }

    private void sendAction() {
        String msg = jtMensaje.getText().trim();
        if (msg.isEmpty())
            return;
        if (listener != null)
            listener.onEnviarMensaje(msg);
        jtMensaje.setText("");
        jtMensaje.requestFocus();
    }

    private void sendUnico() {
        String msg = jtMensaje.getText().trim();
        if (msg.isEmpty())
            return;
        if (listener != null)
            listener.onEnviarUnico(msg);
        jtMensaje.setText("");
        jtMensaje.requestFocus();
    }

    // Dejar en el panel una SI
    private void setupDragAndDrop() {
        this.setDropTarget(new DropTarget() {
            public synchronized void drop(DropTargetDropEvent evt) {
                try {
                    evt.acceptDrop(DnDConstants.ACTION_COPY);
                    List<File> droppedFiles = (List<File>) evt.getTransferable()
                            .getTransferData(DataFlavor.javaFileListFlavor);
                    for (File file : droppedFiles) {
                        String name = file.getName().toLowerCase();
                        if (name.endsWith(".png") || name.endsWith(".jpg") || name.endsWith(".jpeg")
                                || name.endsWith(".gif")) {
                            byte[] bytes = Files.readAllBytes(file.toPath());
                            if (listener != null)
                                listener.onEnviarImagen(bytes);
                        }
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });
    }

    private void scrollToBottom() {
        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = jpMessagesScroll.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }

    // METODOS DEL EVISTA

    @Override
    public void onLoad(List<String> contacts) {
        SwingUtilities.invokeLater(() -> {
            listModel.clear();
            contactsMap.clear();
            for (String c : contacts) {
                String name = c;
                String code = c;
                int start = c.lastIndexOf("(");
                int end = c.lastIndexOf(")");
                if (start != -1 && end != -1) {
                    code = c.substring(start + 1, end).trim();
                    name = c.substring(0, start).trim();
                }
                ContactItem ci = new ContactItem(code, name);
                listModel.addElement(ci);
                contactsMap.put(code, ci);
            }
        });
    }

    @Override
    public void showMessageDialog(String message, String title, int messageType) {
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }

    @Override
    public int showConfirmDialog(String message, String title) {
        return JOptionPane.showConfirmDialog(this, message, title, JOptionPane.YES_NO_OPTION);
    }

    @Override
    public String showInputDialog(String message, String title, int maxLength) {
        while (true) {
            String input = JOptionPane.showInputDialog(this, message, title, JOptionPane.QUESTION_MESSAGE);
            if (input == null)
                return null;
            input = input.trim();
            if (input.isEmpty()) {
                JOptionPane.showMessageDialog(this, "El nombre no puede estar vacío.", "Error",
                        JOptionPane.WARNING_MESSAGE);
                continue;
            }
            if (maxLength > 0 && input.length() > maxLength) {
                JOptionPane.showMessageDialog(this, "El nombre no puede tener más de " + maxLength + " caracteres.",
                        "Error", JOptionPane.WARNING_MESSAGE);
                continue;
            }
            return input;
        }
    }

    @Override
    public void addContactToList(String contactStr) {
        SwingUtilities.invokeLater(() -> {
            String name = contactStr;
            String code = contactStr;
            int start = contactStr.lastIndexOf("(");
            int end = contactStr.lastIndexOf(")");
            if (start != -1 && end != -1) {
                code = contactStr.substring(start + 1, end).trim();
                name = contactStr.substring(0, start).trim();
            }
            if (!contactsMap.containsKey(code)) {
                ContactItem ci = new ContactItem(code, name);
                contactsMap.put(code, ci);
                listModel.addElement(ci);
            }
        });
    }

    @Override
    public void openChatLocally(String code, String name) {
        SwingUtilities.invokeLater(() -> {
            if (!contactsMap.containsKey(code)) {
                ContactItem ci = new ContactItem(code, name);
                contactsMap.put(code, ci);
                listModel.addElement(ci);
            }
            for (int i = 0; i < listModel.size(); i++) {
                if (listModel.get(i).code.equals(code)) {
                    jlContactos.setSelectedIndex(i);
                    break;
                }
            }
            currentChatCode = code;
            jlTitle.setText("Chat con: " + name);
            jpMessagesArea.removeAll();
            localMessagesPanelMap.clear();
            jpMessagesArea.revalidate();
            jpMessagesArea.repaint();
        });
    }

    @Override
    public void vibration() {
        int originalX = getX();
        int originalY = getY();
        int originalW = getWidth();
        int originalH = getHeight();

        new Thread(() -> {
            try {
                for (int i = 0; i < 15; i++) {
                    int modW = ThreadLocalRandom.current().nextInt(-20, 20);
                    int modH = ThreadLocalRandom.current().nextInt(-20, 20);
                    SwingUtilities.invokeLater(() -> {
                        setSize(originalW + modW, originalH + modH);
                    });
                    Thread.sleep(40);
                }
                SwingUtilities.invokeLater(() -> {
                    setSize(originalW, originalH);
                    setLocation(originalX, originalY);
                });
            } catch (Exception e) {
            }
        }).start();
    }

    @Override
    public void appendMessage(String idMensaje, String contactCode, String name, String text, boolean isMine) {
        SwingUtilities.invokeLater(() -> {
            JPanel msgPanel = buildMessagePanel(idMensaje, name, text, null, isMine);

            if (isMine || contactCode.equals("SYSTEM")
                    || (currentChatCode != null && currentChatCode.equals(contactCode))) {
                jpMessagesArea.add(msgPanel);
                jpMessagesArea.add(Box.createRigidArea(new Dimension(0, 10)));
                localMessagesPanelMap.put(idMensaje, msgPanel);
                localMessagesTextMap.put(idMensaje, text);
                jpMessagesArea.revalidate();
                jpMessagesArea.repaint();
                scrollToBottom();

                if (!isMine && !contactCode.equals("SYSTEM")) {
                    // Message visible in UI -> send read confirmation
                    if (listener != null)
                        listener.onConfirmarLectura(contactCode, idMensaje);
                }
            } else {
                // Unread logic if from someone else and not current chat
                ContactItem ci = contactsMap.get(contactCode);
                if (ci != null) {
                    ci.unreadCount++;
                    jlContactos.repaint();
                }
            }
        });
    }

    @Override
    public void appendImage(String idMensaje, String contactCode, String name, byte[] imageBytes, boolean isMine) {
        SwingUtilities.invokeLater(() -> {
            JPanel msgPanel = buildMessagePanel(idMensaje, name, null, imageBytes, isMine);

            if (isMine || contactCode.equals("SYSTEM")
                    || (currentChatCode != null && currentChatCode.equals(contactCode))) {
                jpMessagesArea.add(msgPanel);
                jpMessagesArea.add(Box.createRigidArea(new Dimension(0, 10)));
                localMessagesPanelMap.put(idMensaje, msgPanel);
                localMessagesTextMap.put(idMensaje, "[IMAGEN]");
                jpMessagesArea.revalidate();
                jpMessagesArea.repaint();
                scrollToBottom();

                if (!isMine && !contactCode.equals("SYSTEM")) {
                    if (listener != null)
                        listener.onConfirmarLectura(contactCode, idMensaje);
                }
            } else {
                ContactItem ci = contactsMap.get(contactCode);
                if (ci != null) {
                    ci.unreadCount++;
                    jlContactos.repaint();
                }
            }
        });
    }

    @Override
    public void removeMessage(String idMensaje) {
        SwingUtilities.invokeLater(() -> {
            JPanel panel = localMessagesPanelMap.get(idMensaje);
            if (panel != null) {
                jpMessagesArea.remove(panel);
                localMessagesPanelMap.remove(idMensaje);
                localMessagesTextMap.remove(idMensaje);
                jpMessagesArea.revalidate();
                jpMessagesArea.repaint();
            }
        });
    }

    @Override
    public void pinMessage(String idMensaje, String text) {
        SwingUtilities.invokeLater(() -> {
            String pinnedText = text;
            if (pinnedText == null || pinnedText.isEmpty() || pinnedText.equals("Mensaje fijado exterior")) {
                pinnedText = localMessagesTextMap.getOrDefault(idMensaje, "Mensaje fijado");
            }
            jlPinnedMessage.setText("📌 " + pinnedText);
            jlPinnedMessage.setVisible(true);
            jpTopHeader.revalidate();
        });
    }

    @Override
    public void markMessageAsRead(String idMensaje) {
        SwingUtilities.invokeLater(() -> {
            JLabel lblTicks = ticksMap.get(idMensaje);
            if (lblTicks != null) {
                lblTicks.setText("✓✓");
                lblTicks.setForeground(new Color(135, 206, 235)); // Blue ticks
            }
        });
    }

    @Override
    public void updateContactStatus(String code, boolean isOnline, boolean hasUnread) {
        SwingUtilities.invokeLater(() -> {
            ContactItem ci = contactsMap.get(code);
            if (ci != null) {
                ci.online = isOnline;
                if (hasUnread)
                    ci.unreadCount++;
                jlContactos.repaint();
            }
        });
    }

    @Override
    public void changeTheme(String themeId) {
        SwingUtilities.invokeLater(() -> {
            Color newBgDark = BG_DARK;
            Color newBgMedium = BG_MEDIUM;
            Color newBgLight = BG_LIGHT;
            switch (themeId) {
                case "1": // Azulado
                    newBgDark = new Color(20, 30, 45);
                    newBgMedium = new Color(30, 40, 55);
                    newBgLight = new Color(40, 50, 65);
                    break;
                case "2": // Rojizo
                    newBgDark = new Color(40, 20, 20);
                    newBgMedium = new Color(50, 30, 30);
                    newBgLight = new Color(60, 40, 40);
                    break;
                case "3": // Verdoso
                    newBgDark = new Color(20, 40, 25);
                    newBgMedium = new Color(30, 50, 35);
                    newBgLight = new Color(40, 60, 45);
                    break;
                case "4": // Morado
                    newBgDark = new Color(35, 20, 45);
                    newBgMedium = new Color(45, 30, 55);
                    newBgLight = new Color(55, 40, 65);
                    break;
                case "5": // Cafe
                    newBgDark = new Color(40, 30, 20);
                    newBgMedium = new Color(50, 40, 30);
                    newBgLight = new Color(60, 50, 40);
                    break;
                default:
                    break;
            }
            getContentPane().setBackground(newBgDark);
            jpChatContainer.setBackground(newBgDark);
            jpMessagesArea.setBackground(newBgMedium);
            jpMessagesArea.repaint();
        });
    }

    @Override
    public String getMessageText(String idMensaje) {
        return localMessagesTextMap.get(idMensaje);
    }

    private JPanel buildMessagePanel(String idMensaje, String name, String text, byte[] imageBytes, boolean isMine) {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setOpaque(false);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BorderLayout(5, 5));
        contentPanel.setBackground(isMine ? MINE_MSG_BG : THEIRS_MSG_BG);
        contentPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(isMine ? MINE_MSG_BG.darker() : THEIRS_MSG_BG.darker(), 1, true),
                new EmptyBorder(10, 15, 10, 15)));

        // Enviar con mi nombre
        JLabel lblName = new JLabel(isMine ? "Yo" : name);
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblName.setForeground(isMine ? new Color(200, 200, 255) : new Color(240, 160, 160));
        contentPanel.add(lblName, BorderLayout.NORTH);

        if (imageBytes != null) {
            try {
                Image img = ImageIO.read(new ByteArrayInputStream(imageBytes));
                if (img != null) {
                    int maxW = 300;
                    if (img.getWidth(null) > maxW) {
                        Image scaled = img.getScaledInstance(maxW, -1, Image.SCALE_SMOOTH);
                        contentPanel.add(new JLabel(new ImageIcon(scaled)), BorderLayout.CENTER);
                    } else {
                        contentPanel.add(new JLabel(new ImageIcon(img)), BorderLayout.CENTER);
                    }
                }
            } catch (Exception e) {
                JLabel err = new JLabel("[Error al cargar imagen]");
                err.setForeground(Color.RED);
                contentPanel.add(err, BorderLayout.CENTER);
            }
        } else {
            JTextArea area = new JTextArea(text);
            area.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            area.setForeground(Color.WHITE);
            area.setBackground(isMine ? MINE_MSG_BG : THEIRS_MSG_BG);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            area.setEditable(false);
            area.setBorder(null);
            area.setOpaque(false);
            int lines = text.length() / 40 + 1;
            area.setSize(new Dimension(300, area.getPreferredSize().height * lines));
            contentPanel.add(area, BorderLayout.CENTER);
        }

        // Palomitas
        if (isMine) {
            JLabel lblTicks = new JLabel("<-");
            lblTicks.setFont(new Font("Arial", Font.BOLD, 12));
            lblTicks.setForeground(new Color(150, 150, 150));
            contentPanel.add(lblTicks, BorderLayout.SOUTH);
            ticksMap.put(idMensaje, lblTicks);
        }

        JPanel alignPanel = new JPanel(new FlowLayout(isMine ? FlowLayout.RIGHT : FlowLayout.LEFT));
        alignPanel.setOpaque(false);
        alignPanel.add(contentPanel);

        // Interacciones
        contentPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        contentPanel.setToolTipText("Doble click para eliminar. Click derecho para fijar.");

        contentPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    int opt = JOptionPane.showConfirmDialog(ChatUI.this, "¿Eliminar mensaje?", "Confirmar",
                            JOptionPane.YES_NO_OPTION);
                    if (opt == JOptionPane.YES_OPTION) {
                        if (listener != null)
                            listener.onEliminarMensaje(idMensaje);
                    }
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger() || SwingUtilities.isRightMouseButton(e)) {
                    JPopupMenu popup = new JPopupMenu();
                    JMenuItem pinItem = new JMenuItem("Fijar mensaje");
                    JMenuItem uniMen = new JMenuItem("Mensaje unico");
                    pinItem.addActionListener(evt -> {
                        String pinnedText = text != null ? text : "[IMAGEN]";
                        if (listener != null)
                            listener.onFijarMensaje(idMensaje, pinnedText);
                    });
                    uniMen.addActionListener(evt -> sendUnico());
                    popup.add(pinItem);
                    popup.add(uniMen);
                    popup.show(e.getComponent(), e.getX(), e.getY());
                }
            }
        });

        wrapper.add(alignPanel);
        return wrapper;
    }

    // Clases para contactos

    private class ContactItem {
        String code;
        String name;
        boolean online = false;
        int unreadCount = 0;

        ContactItem(String code, String name) {
            this.code = code;
            this.name = name;
        }
    }

    private class ContactListRenderer extends JPanel implements ListCellRenderer<ContactItem> {
        private JLabel statusDot;
        private JLabel nameLabel;
        private JLabel unreadLabel;

        public ContactListRenderer() {
            setLayout(new BorderLayout(10, 0));
            setBorder(new EmptyBorder(10, 15, 10, 15));
            setOpaque(true);

            statusDot = new JLabel("●");
            statusDot.setFont(new Font("Arial", Font.BOLD, 14));

            nameLabel = new JLabel();
            nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            nameLabel.setForeground(TEXT_PRIMARY);

            unreadLabel = new JLabel();
            unreadLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            unreadLabel.setForeground(Color.WHITE);
            unreadLabel.setOpaque(true);
            unreadLabel.setBackground(new Color(242, 63, 67));
            unreadLabel.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));

            add(statusDot, BorderLayout.WEST);
            add(nameLabel, BorderLayout.CENTER);
            add(unreadLabel, BorderLayout.EAST);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends ContactItem> list, ContactItem item, int index,
                boolean isSelected, boolean cellHasFocus) {
            if (isSelected) {
                setBackground(BG_LIGHT);
            } else {
                setBackground(BG_DARK);
            }

            nameLabel.setText(item.name);

            if (item.online) {
                statusDot.setForeground(ONLINE_COLOR);
            } else {
                statusDot.setForeground(OFFLINE_COLOR);
            }

            if (item.unreadCount > 0) {
                unreadLabel.setText(String.valueOf(item.unreadCount));
                unreadLabel.setVisible(true);
            } else {
                unreadLabel.setVisible(false);
            }

            return this;
        }
    }
}
