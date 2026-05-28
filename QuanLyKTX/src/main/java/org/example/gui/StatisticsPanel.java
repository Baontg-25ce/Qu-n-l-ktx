package org.example.gui;

import org.example.dao.ContractDAO;
import org.example.dao.InvoiceDAO;
import org.example.dao.RoomDAO;
import org.example.dao.StudentDAO;
import org.example.ui.AppTheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public class StatisticsPanel extends JPanel {

    private JLabel lblStudentValue;
    private JLabel lblRoomValue;
    private JLabel lblContractValue;
    private JLabel lblInvoiceValue;

    public StatisticsPanel() {

        setBackground(AppTheme.BACKGROUND);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(30, 35, 30, 35));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.BACKGROUND);

        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.setBackground(AppTheme.BACKGROUND);

        JLabel lblTitle = new JLabel("Thống kê tổng quan");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblTitle.setForeground(AppTheme.TEXT);

        JLabel lblSub = new JLabel("Dữ liệu sẽ tự cập nhật khi mở lại trang thống kê");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblSub.setForeground(AppTheme.MUTED);

        titlePanel.add(lblTitle);
        titlePanel.add(lblSub);

        JButton btnRefresh = new JButton("Làm mới");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnRefresh.setBackground(AppTheme.PRIMARY);
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.addActionListener(e -> loadStatistics());

        header.add(titlePanel, BorderLayout.WEST);
        header.add(btnRefresh, BorderLayout.EAST);

        JPanel grid = new JPanel(new GridLayout(2, 2, 20, 20));
        grid.setBackground(AppTheme.BACKGROUND);
        grid.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));

        lblStudentValue = new JLabel("0");
        lblRoomValue = new JLabel("0");
        lblContractValue = new JLabel("0");
        lblInvoiceValue = new JLabel("0");

        grid.add(createCard("Tổng sinh viên", lblStudentValue));
        grid.add(createCard("Tổng phòng", lblRoomValue));
        grid.add(createCard("Tổng hợp đồng", lblContractValue));
        grid.add(createCard("Tổng hóa đơn", lblInvoiceValue));

        add(header, BorderLayout.NORTH);
        add(grid, BorderLayout.CENTER);

        loadStatistics();

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                loadStatistics();
            }
        });
    }

    private JPanel createCard(String title, JLabel valueLabel) {

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(AppTheme.TEXT);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 50));
        valueLabel.setForeground(AppTheme.PRIMARY_DARK);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    public void loadStatistics() {

        StudentDAO studentDAO = new StudentDAO();
        RoomDAO roomDAO = new RoomDAO();
        ContractDAO contractDAO = new ContractDAO();
        InvoiceDAO invoiceDAO = new InvoiceDAO();

        int totalStudents =
                studentDAO.findAll() != null
                        ? studentDAO.findAll().size()
                        : 0;

        int totalRooms =
                roomDAO.findAll() != null
                        ? roomDAO.findAll().size()
                        : 0;

        int totalContracts =
                contractDAO.findAll() != null
                        ? contractDAO.findAll().size()
                        : 0;

        int totalInvoices =
                invoiceDAO.findAll() != null
                        ? invoiceDAO.findAll().size()
                        : 0;

        lblStudentValue.setText(String.valueOf(totalStudents));
        lblRoomValue.setText(String.valueOf(totalRooms));
        lblContractValue.setText(String.valueOf(totalContracts));
        lblInvoiceValue.setText(String.valueOf(totalInvoices));
    }
}