package org.example.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AppTheme {

    public static final Color PRIMARY = new Color(41, 196, 169);
    public static final Color PRIMARY_DARK = new Color(25, 150, 130);
    public static final Color SIDEBAR = new Color(28, 33, 40);
    public static final Color SIDEBAR_HOVER = new Color(45, 52, 60);
    public static final Color BACKGROUND = new Color(245, 247, 250);
    public static final Color CARD = Color.WHITE;
    public static final Color TEXT = new Color(40, 40, 40);
    public static final Color MUTED = new Color(130, 130, 130);
    public static final Color DANGER = new Color(220, 53, 69);
    public static final Color BLUE = new Color(0, 123, 255);
    public static final Color ORANGE = new Color(255, 153, 0);

    public static final Font TITLE = new Font("Segoe UI", Font.BOLD, 30);
    public static final Font HEADING = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font NORMAL = new Font("Segoe UI", Font.PLAIN, 15);
    public static final Font BUTTON = new Font("Segoe UI", Font.BOLD, 14);

    // Tên cũ để tránh lỗi cannot find symbol
    public static final Font TITLE_FONT = TITLE;
    public static final Font HEADING_FONT = HEADING;
    public static final Font NORMAL_FONT = NORMAL;
    public static final Font BUTTON_FONT = BUTTON;

    public static JButton button(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(BUTTON);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 18, 10, 18));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    public static JButton primaryButton(String text) {
        return button(text, PRIMARY);
    }

    public static JButton dangerButton(String text) {
        return button(text, DANGER);
    }

    public static JButton secondaryButton(String text) {
        JButton button = button(text, new Color(235, 235, 235));
        button.setForeground(TEXT);
        return button;
    }

    public static JTextField textField() {
        JTextField field = new JTextField();
        field.setFont(NORMAL);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                new EmptyBorder(8, 12, 8, 12)
        ));
        return field;
    }

    public static JPasswordField passwordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(NORMAL);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                new EmptyBorder(8, 12, 8, 12)
        ));
        return field;
    }
}