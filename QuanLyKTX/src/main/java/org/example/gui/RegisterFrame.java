package org.example.gui;

import com.formdev.flatlaf.FlatLightLaf;
import org.example.dao.StudentDAO;
import org.example.dao.UserDAO;
import org.example.entity.Student;
import org.example.entity.User;
import org.example.ui.AppTheme;

import javax.swing.*;
import java.awt.*;

public class RegisterFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JTextField txtFullName;
    private JTextField txtEmail;
    private JTextField txtPhone;

    private JButton btnRegister;
    private JButton btnCancel;

    public RegisterFrame() {

        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            e.printStackTrace();
        }

        initComponents();
    }

    private void initComponents() {

        setTitle("Đăng ký tài khoản sinh viên");
        setSize(520, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(null);
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblTitle = new JLabel("Đăng ký tài khoản");
        lblTitle.setFont(AppTheme.TITLE_FONT);
        lblTitle.setForeground(AppTheme.PRIMARY_DARK);
        lblTitle.setBounds(60, 35, 400, 45);

        JLabel lblUsername = new JLabel("Tên đăng nhập");
        lblUsername.setFont(AppTheme.NORMAL_FONT);
        lblUsername.setBounds(60, 105, 380, 25);

        txtUsername = AppTheme.textField();
        txtUsername.setBounds(60, 135, 380, 42);

        JLabel lblPassword = new JLabel("Mật khẩu");
        lblPassword.setFont(AppTheme.NORMAL_FONT);
        lblPassword.setBounds(60, 190, 380, 25);

        txtPassword = AppTheme.passwordField();
        txtPassword.setBounds(60, 220, 380, 42);

        JLabel lblFullName = new JLabel("Họ và tên");
        lblFullName.setFont(AppTheme.NORMAL_FONT);
        lblFullName.setBounds(60, 275, 380, 25);

        txtFullName = AppTheme.textField();
        txtFullName.setBounds(60, 305, 380, 42);

        JLabel lblEmail = new JLabel("Email");
        lblEmail.setFont(AppTheme.NORMAL_FONT);
        lblEmail.setBounds(60, 360, 180, 25);

        txtEmail = AppTheme.textField();
        txtEmail.setBounds(60, 390, 180, 42);

        JLabel lblPhone = new JLabel("Số điện thoại");
        lblPhone.setFont(AppTheme.NORMAL_FONT);
        lblPhone.setBounds(260, 360, 180, 25);

        txtPhone = AppTheme.textField();
        txtPhone.setBounds(260, 390, 180, 42);

        btnRegister = AppTheme.primaryButton("Đăng ký");
        btnRegister.setBounds(60, 470, 180, 45);

        btnCancel = AppTheme.dangerButton("Hủy");
        btnCancel.setBounds(260, 470, 180, 45);

        panel.add(lblTitle);
        panel.add(lblUsername);
        panel.add(txtUsername);
        panel.add(lblPassword);
        panel.add(txtPassword);
        panel.add(lblFullName);
        panel.add(txtFullName);
        panel.add(lblEmail);
        panel.add(txtEmail);
        panel.add(lblPhone);
        panel.add(txtPhone);
        panel.add(btnRegister);
        panel.add(btnCancel);

        add(panel);

        btnRegister.addActionListener(e -> register());
        btnCancel.addActionListener(e -> dispose());

        getRootPane().setDefaultButton(btnRegister);
    }

    private void register() {
        try {
            String username = txtUsername.getText().trim();
            String password = String.valueOf(txtPassword.getPassword()).trim();
            String fullName = txtFullName.getText().trim();
            String email = txtEmail.getText().trim();
            String phone = txtPhone.getText().trim();

            if (username.isEmpty()
                    || password.isEmpty()
                    || fullName.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Vui lòng nhập tên đăng nhập, mật khẩu và họ tên!"
                );
                return;
            }

            UserDAO userDAO = new UserDAO();

            if (userDAO.findByUsername(username) != null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Tên đăng nhập đã tồn tại!"
                );
                return;
            }

            User user = new User();
            user.setUsername(username);
            user.setPassword(password);
            user.setFullName(fullName);
            user.setEmail(email);
            user.setPhone(phone);
            user.setRole("STUDENT");
            user.setStatus(true);

            boolean userSaved = userDAO.save(user);

            if (!userSaved) {
                JOptionPane.showMessageDialog(
                        this,
                        "Đăng ký thất bại!"
                );
                return;
            }

            User savedUser = userDAO.findByUsername(username);

            Student student = new Student();
            student.setStudentCode("SV" + savedUser.getId());
            student.setFullName(fullName);
            student.setEmail(email);
            student.setPhone(phone);
            student.setStatus(true);
            student.setRoomRequestStatus("NONE");
            student.setUser(savedUser);

            StudentDAO studentDAO = new StudentDAO();
            studentDAO.save(student);

            JOptionPane.showMessageDialog(
                    this,
                    "Đăng ký thành công!\nBạn có thể đăng nhập ngay."
            );

            dispose();

        } catch (Exception e) {
            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi đăng ký: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}