package org.example.gui;

import org.example.dao.InvoiceDAO;
import org.example.dao.StudentDAO;
import org.example.entity.Invoice;
import org.example.entity.Student;
import org.example.ui.AppTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.util.List;

public class InvoicePanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;

    private InvoiceDAO invoiceDAO;
    private StudentDAO studentDAO;

    private DecimalFormat moneyFormat = new DecimalFormat("#,###");

    public InvoicePanel() {
        invoiceDAO = new InvoiceDAO();
        studentDAO = new StudentDAO();

        initComponents();
        loadInvoices();
    }

    private void initComponents() {

        setLayout(new BorderLayout(15, 15));
        setBackground(AppTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 25, 25, 25));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(AppTheme.BACKGROUND);

        JLabel lblTitle = new JLabel("Quản lý hóa đơn");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(AppTheme.TEXT);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(AppTheme.BACKGROUND);

        JButton btnAdd = createButton("+ Tạo hóa đơn", AppTheme.PRIMARY);
        JButton btnDelete = createButton("Xóa", AppTheme.DANGER);
        JButton btnRefresh = createButton("Làm mới", AppTheme.BLUE);

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);

        topPanel.add(lblTitle, BorderLayout.WEST);
        topPanel.add(buttonPanel, BorderLayout.EAST);

        String[] columns = {
                "ID",
                "Mã SV",
                "Họ tên sinh viên",
                "Tháng",
                "Năm",
                "Tiền phòng",
                "Điện",
                "Nước",
                "Dịch vụ",
                "Tổng tiền",
                "Trạng thái"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(36);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(AppTheme.PRIMARY_DARK);
        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        btnRefresh.addActionListener(e -> loadInvoices());
        btnAdd.addActionListener(e -> addInvoice());
        btnDelete.addActionListener(e -> deleteInvoice());
    }

    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void loadInvoices() {

        model.setRowCount(0);

        List<Invoice> invoices = invoiceDAO.findAll();

        if (invoices == null) return;

        for (Invoice i : invoices) {

            Student s = i.getStudent();

            model.addRow(new Object[]{
                    i.getId(),
                    s != null ? s.getStudentCode() : "",
                    s != null ? s.getFullName() : "",
                    i.getMonth(),
                    i.getYear(),
                    moneyFormat.format(i.getRoomFee()) + " đ",
                    moneyFormat.format(i.getElectricFee()) + " đ",
                    moneyFormat.format(i.getWaterFee()) + " đ",
                    moneyFormat.format(i.getServiceFee()) + " đ",
                    moneyFormat.format(i.getTotalAmount()) + " đ",
                    i.getStatus()
            });
        }
    }

    private void addInvoice() {

        try {
            List<Student> students = studentDAO.findAll();

            if (students == null || students.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Chưa có sinh viên!");
                return;
            }

            JComboBox<Student> cboStudent = new JComboBox<>();
            for (Student s : students) {
                cboStudent.addItem(s);
            }

            JTextField txtRoomFee = new JTextField("500000");
            JTextField txtElectricFee = new JTextField("100000");
            JTextField txtWaterFee = new JTextField("50000");
            JTextField txtServiceFee = new JTextField("50000");

            JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
            panel.add(new JLabel("Sinh viên:"));
            panel.add(cboStudent);
            panel.add(new JLabel("Tiền phòng:"));
            panel.add(txtRoomFee);
            panel.add(new JLabel("Tiền điện:"));
            panel.add(txtElectricFee);
            panel.add(new JLabel("Tiền nước:"));
            panel.add(txtWaterFee);
            panel.add(new JLabel("Phí dịch vụ:"));
            panel.add(txtServiceFee);

            int result = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    "Tạo hóa đơn",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (result != JOptionPane.OK_OPTION) return;

            Student student = (Student) cboStudent.getSelectedItem();

            double roomFee = Double.parseDouble(txtRoomFee.getText().trim());
            double electricFee = Double.parseDouble(txtElectricFee.getText().trim());
            double waterFee = Double.parseDouble(txtWaterFee.getText().trim());
            double serviceFee = Double.parseDouble(txtServiceFee.getText().trim());
            double total = roomFee + electricFee + waterFee + serviceFee;

            LocalDate now = LocalDate.now();

            Invoice invoice = new Invoice();
            invoice.setStudent(student);
            invoice.setInvoiceDate(java.sql.Date.valueOf(now));
            invoice.setMonth(now.getMonthValue());
            invoice.setYear(now.getYear());
            invoice.setRoomFee(roomFee);
            invoice.setElectricFee(electricFee);
            invoice.setWaterFee(waterFee);
            invoice.setServiceFee(serviceFee);
            invoice.setTotalAmount(total);
            invoice.setStatus("UNPAID");
            invoice.setNote("Hóa đơn của " + student.getFullName());

            if (invoiceDAO.save(invoice)) {
                JOptionPane.showMessageDialog(this, "Tạo hóa đơn thành công!");
                loadInvoices();
            } else {
                JOptionPane.showMessageDialog(this, "Tạo hóa đơn thất bại!");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
        }
    }

    private void deleteInvoice() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Chọn hóa đơn cần xóa!");
            return;
        }

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());

        Invoice invoice = invoiceDAO.findById(id);

        if (invoice == null) return;

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Xóa hóa đơn này?",
                "Xác nhận",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            if (invoiceDAO.delete(invoice)) {
                JOptionPane.showMessageDialog(this, "Xóa thành công!");
                loadInvoices();
            } else {
                JOptionPane.showMessageDialog(this, "Xóa thất bại!");
            }
        }
    }
}