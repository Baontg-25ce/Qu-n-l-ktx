package org.example.gui;

import com.formdev.flatlaf.FlatLightLaf;
import org.example.client.KTXClient;
import org.example.dao.UserDAO;
import org.example.entity.User;
import org.example.ui.AppTheme;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JCheckBox chkShowPassword;

    private JButton btnLogin;
    private JButton btnRegister;

    private KTXClient client;

    public LoginFrame() {

        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            e.printStackTrace();
        }

        connectServer();
        initComponents();
    }

    private void connectServer() {

        client = new KTXClient();

        if (!client.connect()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Không thể kết nối tới server!\nHãy chạy KTXServer trước.",
                    "Lỗi kết nối",
                    JOptionPane.ERROR_MESSAGE
            );

            System.exit(0);
        }
    }

    private void initComponents() {

        setTitle("Đăng nhập hệ thống KTX");
        setSize(1050, 620);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(1, 2));

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(AppTheme.PRIMARY);

        JLabel lblLogo = new JLabel(
                "<html><center>KTX<br>MANAGEMENT</center></html>",
                SwingConstants.CENTER
        );

        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 48));
        lblLogo.setForeground(Color.WHITE);

        JLabel lblDesc = new JLabel(
                "<html><center>Hệ thống quản lý ký túc xá sinh viên</center></html>",
                SwingConstants.CENTER
        );

        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        lblDesc.setForeground(Color.WHITE);
        lblDesc.setBorder(
                BorderFactory.createEmptyBorder(
                        0,
                        20,
                        60,
                        20
                )
        );

        leftPanel.add(lblLogo, BorderLayout.CENTER);
        leftPanel.add(lblDesc, BorderLayout.SOUTH);

        JPanel rightPanel = new JPanel(null);
        rightPanel.setBackground(Color.WHITE);

        JLabel lblTitle = new JLabel("Đăng nhập");
        lblTitle.setFont(AppTheme.TITLE);
        lblTitle.setForeground(AppTheme.TEXT);
        lblTitle.setBounds(80, 80, 350, 45);

        JLabel lblSub = new JLabel("Nhập tài khoản để tiếp tục");
        lblSub.setFont(AppTheme.NORMAL);
        lblSub.setForeground(AppTheme.MUTED);
        lblSub.setBounds(80, 125, 350, 30);

        JLabel lblUsername = new JLabel("Tên đăng nhập");
        lblUsername.setFont(AppTheme.NORMAL);
        lblUsername.setBounds(80, 185, 350, 30);

        txtUsername = AppTheme.textField();
        txtUsername.setBounds(80, 220, 360, 45);

        JLabel lblPassword = new JLabel("Mật khẩu");
        lblPassword.setFont(AppTheme.NORMAL);
        lblPassword.setBounds(80, 290, 350, 30);

        txtPassword = AppTheme.passwordField();
        txtPassword.setBounds(80, 325, 360, 45);

        chkShowPassword = new JCheckBox("Hiện mật khẩu");
        chkShowPassword.setBackground(Color.WHITE);
        chkShowPassword.setFont(AppTheme.NORMAL);
        chkShowPassword.setBounds(80, 380, 180, 30);

        btnLogin = AppTheme.primaryButton("Đăng nhập");
        btnLogin.setBounds(80, 435, 360, 45);

        btnRegister = AppTheme.secondaryButton("Tạo tài khoản sinh viên");
        btnRegister.setBounds(80, 495, 360, 45);

        rightPanel.add(lblTitle);
        rightPanel.add(lblSub);
        rightPanel.add(lblUsername);
        rightPanel.add(txtUsername);
        rightPanel.add(lblPassword);
        rightPanel.add(txtPassword);
        rightPanel.add(chkShowPassword);
        rightPanel.add(btnLogin);
        rightPanel.add(btnRegister);

        add(leftPanel);
        add(rightPanel);

        chkShowPassword.addActionListener(e -> {
            if (chkShowPassword.isSelected()) {
                txtPassword.setEchoChar((char) 0);
            } else {
                txtPassword.setEchoChar('•');
            }
        });

        btnLogin.addActionListener(e -> login());

        btnRegister.addActionListener(e ->
                new RegisterFrame().setVisible(true)
        );

        getRootPane().setDefaultButton(btnLogin);
    }

    private void login() {

        try {
            String username =
                    txtUsername.getText().trim();

            String password =
                    String.valueOf(
                            txtPassword.getPassword()
                    );

            if (username.isEmpty()
                    || password.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu!"
                );

                return;
            }

            String response =
                    client.login(username, password);

            String[] parts =
                    response.split("\\|");

            if (parts.length >= 5
                    && parts[0].equalsIgnoreCase("SUCCESS")) {

                String loginUsername = parts[2];
                String fullName = parts[3];
                String role = parts[4];

                UserDAO userDAO =
                        new UserDAO();

                User currentUser =
                        userDAO.findByUsername(loginUsername);

                MainFrame mainFrame =
                        new MainFrame(
                                fullName,
                                role,
                                client,
                                currentUser
                        );

                mainFrame.setVisible(true);

                txtUsername.setText("");
                txtPassword.setText("");
                txtUsername.requestFocus();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Sai tên đăng nhập hoặc mật khẩu!",
                        "Đăng nhập thất bại",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi đăng nhập: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}