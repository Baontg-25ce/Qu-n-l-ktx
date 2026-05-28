package org.example.gui;

import org.example.client.KTXClient;
import org.example.entity.User;
import org.example.ui.AppTheme;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private String fullName;
    private String role;
    private KTXClient client;
    private User currentUser;

    private JPanel contentPanel;
    private CardLayout cardLayout;

    private StatisticsPanel statisticsPanel;

    public MainFrame(
            String fullName,
            String role,
            KTXClient client,
            User currentUser
    ) {
        this.fullName = fullName;
        this.role = role;
        this.client = client;
        this.currentUser = currentUser;

        initComponents();
    }

    private void initComponents() {

        setTitle("Hệ thống Quản lý Ký túc xá");
        setSize(1450, 850);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(260, 850));
        sidebar.setBackground(AppTheme.SIDEBAR);

        JPanel sidebarTop = new JPanel(null);
        sidebarTop.setPreferredSize(new Dimension(260, 190));
        sidebarTop.setBackground(AppTheme.SIDEBAR);

        JLabel lblLogo = new JLabel("KTX");
        lblLogo.setBounds(30, 25, 200, 45);
        lblLogo.setForeground(AppTheme.PRIMARY);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 36));

        JLabel lblSystem = new JLabel("Management System");
        lblSystem.setBounds(30, 68, 220, 25);
        lblSystem.setForeground(Color.WHITE);
        lblSystem.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        JLabel lblUser = new JLabel(fullName);
        lblUser.setBounds(30, 120, 210, 30);
        lblUser.setForeground(Color.WHITE);
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 17));

        JLabel lblRole = new JLabel(role);
        lblRole.setBounds(30, 150, 210, 25);
        lblRole.setForeground(new Color(190, 190, 190));
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        sidebarTop.add(lblLogo);
        sidebarTop.add(lblSystem);
        sidebarTop.add(lblUser);
        sidebarTop.add(lblRole);

        JPanel menuPanel = new JPanel();
        menuPanel.setBackground(AppTheme.SIDEBAR);
        menuPanel.setLayout(new GridLayout(9, 1, 0, 10));
        menuPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        20,
                        25,
                        20,
                        25
                )
        );

        JButton btnDashboard = createMenuButton("Dashboard");
        JButton btnStudent = createMenuButton("Sinh viên");
        JButton btnRoom = createMenuButton("Phòng");
        JButton btnContract = createMenuButton("Hợp đồng");
        JButton btnInvoice = createMenuButton("Hóa đơn");
        JButton btnStatistic = createMenuButton("Thống kê");
        JButton btnChat = createMenuButton("Chat");

        menuPanel.add(btnDashboard);

        if ("ADMIN".equalsIgnoreCase(role)) {
            menuPanel.add(btnStudent);
            menuPanel.add(btnRoom);
            menuPanel.add(btnContract);
            menuPanel.add(btnInvoice);
            menuPanel.add(btnStatistic);
            menuPanel.add(btnChat);
        } else {
            menuPanel.add(btnRoom);
            menuPanel.add(btnChat);
        }

        JPanel logoutPanel =
                new JPanel(new BorderLayout());

        logoutPanel.setBackground(AppTheme.SIDEBAR);
        logoutPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        20,
                        25,
                        30,
                        25
                )
        );

        JButton btnLogout =
                createLogoutButton("Đăng xuất");

        logoutPanel.add(btnLogout, BorderLayout.CENTER);

        sidebar.add(sidebarTop, BorderLayout.NORTH);
        sidebar.add(menuPanel, BorderLayout.CENTER);
        sidebar.add(logoutPanel, BorderLayout.SOUTH);

        cardLayout = new CardLayout();

        contentPanel =
                new JPanel(cardLayout);

        contentPanel.setBackground(AppTheme.BACKGROUND);

        statisticsPanel =
                new StatisticsPanel();

        contentPanel.add(
                createDashboardPanel(),
                "dashboard"
        );

        if ("ADMIN".equalsIgnoreCase(role)) {

            contentPanel.add(
                    new StudentPanel(role, client),
                    "student"
            );

            contentPanel.add(
                    new RoomPanel(role, client),
                    "room"
            );

            contentPanel.add(
                    new ContractPanel(),
                    "contract"
            );

            contentPanel.add(
                    new InvoicePanel(),
                    "invoice"
            );

            contentPanel.add(
                    statisticsPanel,
                    "statistic"
            );

            contentPanel.add(
                    new ChatPanel(currentUser),
                    "chat"
            );

        } else {

            contentPanel.add(
                    new RoomPanel(role, client),
                    "room"
            );

            contentPanel.add(
                    new ChatPanel(currentUser),
                    "chat"
            );
        }

        btnDashboard.addActionListener(e ->
                cardLayout.show(contentPanel, "dashboard")
        );

        btnStudent.addActionListener(e ->
                cardLayout.show(contentPanel, "student")
        );

        btnRoom.addActionListener(e ->
                cardLayout.show(contentPanel, "room")
        );

        btnContract.addActionListener(e ->
                cardLayout.show(contentPanel, "contract")
        );

        btnInvoice.addActionListener(e ->
                cardLayout.show(contentPanel, "invoice")
        );

        btnStatistic.addActionListener(e -> {
            statisticsPanel.loadStatistics();
            cardLayout.show(contentPanel, "statistic");
        });

        btnChat.addActionListener(e ->
                cardLayout.show(contentPanel, "chat")
        );

        btnLogout.addActionListener(e -> logout());

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        cardLayout.show(contentPanel, "dashboard");
    }

    private JButton createMenuButton(String text) {

        JButton button = new JButton(text);

        button.setFocusPainted(false);
        button.setBackground(AppTheme.SIDEBAR_HOVER);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.setBorder(
                BorderFactory.createEmptyBorder(
                        12,
                        18,
                        12,
                        18
                )
        );
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private JButton createLogoutButton(String text) {

        JButton button = new JButton(text);

        button.setFocusPainted(false);
        button.setBackground(new Color(220, 53, 69));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.setBorder(
                BorderFactory.createEmptyBorder(
                        12,
                        18,
                        12,
                        18
                )
        );
        button.setHorizontalAlignment(SwingConstants.CENTER);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private JPanel createDashboardPanel() {

        JPanel panel =
                new JPanel(new BorderLayout());

        panel.setBackground(AppTheme.BACKGROUND);

        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        30,
                        35,
                        30,
                        35
                )
        );

        JLabel lblWelcome =
                new JLabel("Xin chào, " + fullName);

        lblWelcome.setFont(
                new Font("Segoe UI", Font.BOLD, 32)
        );

        lblWelcome.setForeground(AppTheme.TEXT);

        JLabel lblDesc =
                new JLabel(
                        "Chào mừng bạn đến với hệ thống quản lý ký túc xá"
                );

        lblDesc.setFont(
                new Font("Segoe UI", Font.PLAIN, 16)
        );

        lblDesc.setForeground(AppTheme.MUTED);

        JPanel header =
                new JPanel(new GridLayout(2, 1));

        header.setBackground(AppTheme.BACKGROUND);
        header.add(lblWelcome);
        header.add(lblDesc);

        JPanel cardPanel =
                new JPanel(new GridLayout(2, 2, 20, 20));

        cardPanel.setBackground(AppTheme.BACKGROUND);

        cardPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        30,
                        0,
                        0,
                        0
                )
        );

        cardPanel.add(
                createDashboardCard(
                        "Quản lý sinh viên",
                        "Thêm, sửa, xóa và tìm kiếm sinh viên"
                )
        );

        cardPanel.add(
                createDashboardCard(
                        "Quản lý phòng",
                        "Xem phòng, đăng ký phòng và duyệt yêu cầu"
                )
        );

        cardPanel.add(
                createDashboardCard(
                        "Hợp đồng",
                        "Quản lý hợp đồng thuê phòng"
                )
        );

        cardPanel.add(
                createDashboardCard(
                        "Hóa đơn",
                        "Theo dõi hóa đơn và thanh toán"
                )
        );

        panel.add(header, BorderLayout.NORTH);
        panel.add(cardPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createDashboardCard(
            String title,
            String description
    ) {

        JPanel card =
                new JPanel(new BorderLayout());

        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(230, 230, 230)
                        ),
                        BorderFactory.createEmptyBorder(
                                25,
                                25,
                                25,
                                25
                        )
                )
        );

        JLabel lblTitle =
                new JLabel(title);

        lblTitle.setFont(
                new Font("Segoe UI", Font.BOLD, 22)
        );

        lblTitle.setForeground(AppTheme.TEXT);

        JLabel lblDesc =
                new JLabel(description);

        lblDesc.setFont(
                new Font("Segoe UI", Font.PLAIN, 15)
        );

        lblDesc.setForeground(AppTheme.MUTED);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblDesc, BorderLayout.CENTER);

        return card;
    }

    private void logout() {

        int confirm =
                JOptionPane.showConfirmDialog(
                        this,
                        "Bạn có chắc muốn đăng xuất?",
                        "Xác nhận",
                        JOptionPane.YES_NO_OPTION
                );

        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
        }
    }
}