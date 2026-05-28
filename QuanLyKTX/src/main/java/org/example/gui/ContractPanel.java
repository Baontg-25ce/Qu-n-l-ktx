package org.example.gui;

import org.example.dao.ContractDAO;
import org.example.dao.RoomDAO;
import org.example.dao.StudentDAO;
import org.example.entity.Contract;
import org.example.entity.Room;
import org.example.entity.Student;
import org.example.ui.AppTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.util.List;

public class ContractPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;

    private ContractDAO contractDAO;
    private StudentDAO studentDAO;
    private RoomDAO roomDAO;

    private DecimalFormat moneyFormat = new DecimalFormat("#,###");

    public ContractPanel() {
        contractDAO = new ContractDAO();
        studentDAO = new StudentDAO();
        roomDAO = new RoomDAO();

        initComponents();
        loadContracts();
    }

    private void initComponents() {

        setLayout(new BorderLayout(15, 15));
        setBackground(AppTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 25, 25, 25));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(AppTheme.BACKGROUND);

        JLabel lblTitle = new JLabel("Quản lý hợp đồng");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(AppTheme.TEXT);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(AppTheme.BACKGROUND);

        JButton btnAdd = createButton("+ Tạo hợp đồng", AppTheme.PRIMARY);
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
                "Phòng",
                "Ngày bắt đầu",
                "Ngày kết thúc",
                "Tiền cọc",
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

        btnRefresh.addActionListener(e -> loadContracts());
        btnAdd.addActionListener(e -> addContract());
        btnDelete.addActionListener(e -> deleteContract());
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

    private void loadContracts() {

        model.setRowCount(0);

        List<Contract> contracts = contractDAO.findAll();

        if (contracts == null) return;

        for (Contract c : contracts) {

            Student s = c.getStudent();
            Room r = c.getRoom();

            model.addRow(new Object[]{
                    c.getId(),
                    s != null ? s.getStudentCode() : "",
                    s != null ? s.getFullName() : "",
                    r != null ? r.getRoomNumber() : "",
                    c.getStartDate(),
                    c.getEndDate(),
                    moneyFormat.format(c.getDeposit()) + " đ",
                    c.getStatus()
            });
        }
    }

    private void addContract() {

        try {
            List<Student> students = studentDAO.findAll();
            List<Room> rooms = roomDAO.findAll();

            if (students == null || students.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Chưa có sinh viên!");
                return;
            }

            if (rooms == null || rooms.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Chưa có phòng!");
                return;
            }

            JComboBox<Student> cboStudent = new JComboBox<>();
            for (Student s : students) {
                cboStudent.addItem(s);
            }

            JComboBox<Room> cboRoom = new JComboBox<>();
            for (Room r : rooms) {
                cboRoom.addItem(r);
            }

            JTextField txtDeposit = new JTextField("1000000");

            JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
            panel.add(new JLabel("Sinh viên:"));
            panel.add(cboStudent);
            panel.add(new JLabel("Phòng:"));
            panel.add(cboRoom);
            panel.add(new JLabel("Tiền cọc:"));
            panel.add(txtDeposit);

            int result = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    "Tạo hợp đồng",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (result != JOptionPane.OK_OPTION) return;

            Student student = (Student) cboStudent.getSelectedItem();
            Room room = (Room) cboRoom.getSelectedItem();
            double deposit = Double.parseDouble(txtDeposit.getText().trim());

            Contract contract = new Contract();
            contract.setStudent(student);
            contract.setRoom(room);
            contract.setStartDate(java.sql.Date.valueOf(LocalDate.now()));
            contract.setEndDate(java.sql.Date.valueOf(LocalDate.now().plusMonths(6)));
            contract.setDeposit(deposit);
            contract.setStatus("ACTIVE");
            contract.setNote("Tạo hợp đồng cho " + student.getFullName());

            if (contractDAO.save(contract)) {
                JOptionPane.showMessageDialog(this, "Tạo hợp đồng thành công!");
                loadContracts();
            } else {
                JOptionPane.showMessageDialog(this, "Tạo hợp đồng thất bại!");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
        }
    }

    private void deleteContract() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Chọn hợp đồng cần xóa!");
            return;
        }

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());

        Contract contract = contractDAO.findById(id);

        if (contract == null) return;

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Xóa hợp đồng này?",
                "Xác nhận",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            if (contractDAO.delete(contract)) {
                JOptionPane.showMessageDialog(this, "Xóa thành công!");
                loadContracts();
            } else {
                JOptionPane.showMessageDialog(this, "Xóa thất bại!");
            }
        }
    }
}