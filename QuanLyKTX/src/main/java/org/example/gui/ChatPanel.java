package org.example.gui;

import org.example.dao.ChatMessageDAO;
import org.example.dao.UserDAO;
import org.example.entity.ChatMessage;
import org.example.entity.User;
import org.example.ui.AppTheme;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class ChatPanel extends JPanel {

    private User currentUser;
    private User selectedUser;

    private UserDAO userDAO;
    private ChatMessageDAO chatDAO;

    private JComboBox<User> cboUsers;
    private JTextArea txtChat;
    private JTextField txtMessage;

    private JButton btnSend;
    private JButton btnRefresh;

    private SimpleDateFormat dateFormat =
            new SimpleDateFormat("HH:mm dd/MM/yyyy");

    public ChatPanel(User currentUser) {

        this.currentUser = currentUser;

        userDAO = new UserDAO();
        chatDAO = new ChatMessageDAO();

        initComponents();
        loadUsers();
    }

    private void initComponents() {

        setLayout(new BorderLayout(15, 15));
        setBackground(AppTheme.BACKGROUND);
        setBorder(
                BorderFactory.createEmptyBorder(
                        20,
                        25,
                        25,
                        25
                )
        );

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.BACKGROUND);

        JLabel lblTitle =
                new JLabel("Chat admin - sinh viên");

        lblTitle.setFont(
                new Font("Segoe UI", Font.BOLD, 28)
        );

        lblTitle.setForeground(AppTheme.TEXT);

        JLabel lblSub =
                new JLabel("Trao đổi tin nhắn giữa admin và sinh viên");

        lblSub.setFont(
                new Font("Segoe UI", Font.PLAIN, 15)
        );

        lblSub.setForeground(AppTheme.MUTED);

        JPanel titleBox =
                new JPanel(new GridLayout(2, 1));

        titleBox.setBackground(AppTheme.BACKGROUND);
        titleBox.add(lblTitle);
        titleBox.add(lblSub);

        JPanel userPanel =
                new JPanel(new BorderLayout(10, 10));

        userPanel.setBackground(AppTheme.BACKGROUND);

        cboUsers = new JComboBox<>();
        cboUsers.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        btnRefresh = new JButton("Làm mới");
        btnRefresh.setBackground(AppTheme.BLUE);
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(false);

        userPanel.add(new JLabel("Người nhận:"), BorderLayout.WEST);
        userPanel.add(cboUsers, BorderLayout.CENTER);
        userPanel.add(btnRefresh, BorderLayout.EAST);

        header.add(titleBox, BorderLayout.NORTH);
        header.add(userPanel, BorderLayout.SOUTH);

        txtChat = new JTextArea();
        txtChat.setEditable(false);
        txtChat.setLineWrap(true);
        txtChat.setWrapStyleWord(true);
        txtChat.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtChat.setBackground(Color.WHITE);
        txtChat.setBorder(
                BorderFactory.createEmptyBorder(
                        15,
                        15,
                        15,
                        15
                )
        );

        JScrollPane scrollPane =
                new JScrollPane(txtChat);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(220, 220, 220)
                )
        );

        JPanel bottomPanel =
                new JPanel(new BorderLayout(10, 10));

        bottomPanel.setBackground(AppTheme.BACKGROUND);

        txtMessage = new JTextField();
        txtMessage.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtMessage.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(220, 220, 220)
                        ),
                        BorderFactory.createEmptyBorder(
                                10,
                                12,
                                10,
                                12
                        )
                )
        );

        btnSend = new JButton("Gửi");
        btnSend.setBackground(AppTheme.PRIMARY);
        btnSend.setForeground(Color.WHITE);
        btnSend.setFocusPainted(false);
        btnSend.setFont(new Font("Segoe UI", Font.BOLD, 14));

        bottomPanel.add(txtMessage, BorderLayout.CENTER);
        bottomPanel.add(btnSend, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        cboUsers.addActionListener(e -> {
            selectedUser = (User) cboUsers.getSelectedItem();
            loadMessages();
        });

        btnRefresh.addActionListener(e -> loadMessages());

        btnSend.addActionListener(e -> sendMessage());

        txtMessage.addActionListener(e -> sendMessage());
    }

    private void loadUsers() {

        cboUsers.removeAllItems();

        List<User> users =
                userDAO.findAll();

        if (users == null) {
            return;
        }

        for (User user : users) {

            if (currentUser == null
                    || user.getId().equals(currentUser.getId())) {
                continue;
            }

            if (currentUser.isAdmin()
                    && user.isStudent()) {

                cboUsers.addItem(user);

            } else if (currentUser.isStudent()
                    && user.isAdmin()) {

                cboUsers.addItem(user);
            }
        }

        if (cboUsers.getItemCount() > 0) {
            selectedUser =
                    (User) cboUsers.getSelectedItem();

            loadMessages();
        }
    }

    private void loadMessages() {

        if (selectedUser == null
                || currentUser == null) {
            return;
        }

        List<ChatMessage> messages =
                chatDAO.getConversation(
                        currentUser.getId(),
                        selectedUser.getId()
                );

        txtChat.setText("");

        if (messages == null) {
            return;
        }

        for (ChatMessage message : messages) {

            boolean mine =
                    message.getSender()
                            .getId()
                            .equals(currentUser.getId());

            String senderName =
                    mine ? "Tôi" : message.getSender().getFullName();

            txtChat.append(
                    "[" + dateFormat.format(message.getSentAt()) + "] "
                            + senderName
                            + ":\n"
                            + message.getMessage()
                            + "\n\n"
            );
        }

        txtChat.setCaretPosition(
                txtChat.getDocument().getLength()
        );
    }

    private void sendMessage() {

        if (selectedUser == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng chọn người nhận!"
            );
            return;
        }

        String message =
                txtMessage.getText().trim();

        if (message.isEmpty()) {
            return;
        }

        boolean result =
                chatDAO.sendMessage(
                        currentUser,
                        selectedUser,
                        message
                );

        if (result) {
            txtMessage.setText("");
            loadMessages();
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Gửi tin nhắn thất bại!"
            );
        }
    }
}