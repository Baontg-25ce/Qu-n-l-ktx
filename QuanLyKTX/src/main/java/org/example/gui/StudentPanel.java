package org.example.gui;

import org.example.client.KTXClient;
import org.example.dao.RoomDAO;
import org.example.dao.StudentDAO;
import org.example.entity.Room;
import org.example.entity.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StudentPanel extends JPanel {

    private KTXClient client;

    private String role;

    private JTable table;

    private DefaultTableModel model;

    private JTextField txtSearch;

    private JButton btnAdd;

    private JButton btnEdit;

    private JButton btnDelete;

    private JButton btnSearch;

    private JButton btnRefresh;

    private StudentDAO studentDAO;

    private RoomDAO roomDAO;

    // =========================
    // CONSTRUCTOR
    // =========================
    public StudentPanel(
            String role,
            KTXClient client
    ) {

        this.role = role;

        this.client = client;

        this.studentDAO =
                new StudentDAO();

        this.roomDAO =
                new RoomDAO();

        initComponents();

        loadStudents();

        checkPermission();
    }

    // =========================
    // DEFAULT CONSTRUCTOR
    // =========================
    public StudentPanel() {

        this(null, null);
    }

    // =========================
    // CHECK ROLE
    // =========================
    private void checkPermission() {

        if (role == null) {
            return;
        }

        if (role.equalsIgnoreCase("STUDENT")) {

            btnAdd.setVisible(false);

            btnEdit.setVisible(false);

            btnDelete.setVisible(false);
        }
    }

    // =========================
    // INIT UI
    // =========================
    private void initComponents() {

        setLayout(new BorderLayout(10, 10));

        setBackground(Color.WHITE);

        // =========================
        // TOP PANEL
        // =========================
        JPanel topPanel =
                new JPanel(
                        new BorderLayout(10, 10)
                );

        topPanel.setBackground(Color.WHITE);

        // =========================
        // SEARCH PANEL
        // =========================
        JPanel searchPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.LEFT
                        )
                );

        searchPanel.setBackground(Color.WHITE);

        searchPanel.add(
                new JLabel("Tìm kiếm:")
        );

        txtSearch =
                new JTextField(20);

        searchPanel.add(txtSearch);

        btnSearch =
                createButton(
                        "Tìm",
                        new Color(0, 123, 255)
                );

        btnRefresh =
                createButton(
                        "Làm mới",
                        new Color(40, 167, 69)
                );

        searchPanel.add(btnSearch);

        searchPanel.add(btnRefresh);

        topPanel.add(
                searchPanel,
                BorderLayout.WEST
        );

        // =========================
        // BUTTON PANEL
        // =========================
        JPanel buttonPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.RIGHT
                        )
                );

        buttonPanel.setBackground(Color.WHITE);

        btnAdd =
                createButton(
                        "Thêm",
                        new Color(0, 153, 102)
                );

        btnEdit =
                createButton(
                        "Sửa",
                        new Color(255, 153, 0)
                );

        btnDelete =
                createButton(
                        "Xóa",
                        new Color(220, 53, 69)
                );

        buttonPanel.add(btnAdd);

        buttonPanel.add(btnEdit);

        buttonPanel.add(btnDelete);

        topPanel.add(
                buttonPanel,
                BorderLayout.EAST
        );

        add(topPanel, BorderLayout.NORTH);

        // =========================
        // TABLE
        // =========================
        String[] columns = {

                "ID",

                "Mã SV",

                "Họ tên",

                "Giới tính",

                "Lớp",

                "Khoa",

                "SĐT",

                "Phòng"
        };

        model =
                new DefaultTableModel(
                        columns,
                        0
                ) {

                    @Override
                    public boolean isCellEditable(
                            int row,
                            int column
                    ) {

                        return false;
                    }
                };

        table =
                new JTable(model);

        table.setRowHeight(30);

        table.setFont(
                new Font(
                        "Arial",
                        Font.PLAIN,
                        14
                )
        );

        table.getTableHeader().setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        14
                )
        );

        table.getTableHeader().setBackground(
                new Color(0, 153, 153)
        );

        table.getTableHeader().setForeground(
                Color.WHITE
        );

        JScrollPane scrollPane =
                new JScrollPane(table);

        add(scrollPane, BorderLayout.CENTER);

        // =========================
        // EVENTS
        // =========================
        btnRefresh.addActionListener(
                e -> loadStudents()
        );

        btnSearch.addActionListener(
                e -> searchStudents()
        );

        btnAdd.addActionListener(
                e -> addStudent()
        );

        btnEdit.addActionListener(
                e -> editStudent()
        );

        btnDelete.addActionListener(
                e -> deleteStudent()
        );
    }

    // =========================
    // BUTTON STYLE
    // =========================
    private JButton createButton(
            String text,
            Color color
    ) {

        JButton button =
                new JButton(text);

        button.setFocusPainted(false);

        button.setBackground(color);

        button.setForeground(Color.WHITE);

        button.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        13
                )
        );

        return button;
    }

    // =========================
    // LOAD STUDENTS
    // =========================
    private void loadStudents() {

        model.setRowCount(0);

        List<Student> students =
                studentDAO.findAll();

        for (Student s : students) {

            String roomNumber =
                    "Chưa có";

            if (s.getRoom() != null) {

                roomNumber =
                        s.getRoom()
                                .getRoomNumber();
            }

            model.addRow(new Object[]{

                    s.getId(),

                    s.getStudentCode(),

                    s.getFullName(),

                    s.getGender(),

                    s.getClassName(),

                    s.getFaculty(),

                    s.getPhone(),

                    roomNumber
            });
        }
    }

    // =========================
    // SEARCH
    // =========================
    private void searchStudents() {

        String keyword =
                txtSearch.getText()
                        .trim()
                        .toLowerCase();

        if (keyword.isEmpty()) {

            loadStudents();

            return;
        }

        for (int i = model.getRowCount() - 1;
             i >= 0;
             i--) {

            String code =
                    model.getValueAt(i, 1)
                            .toString()
                            .toLowerCase();

            String name =
                    model.getValueAt(i, 2)
                            .toString()
                            .toLowerCase();

            if (!code.contains(keyword)
                    &&
                    !name.contains(keyword)) {

                model.removeRow(i);
            }
        }
    }

    // =========================
    // ADD STUDENT
    // =========================
    private void addStudent() {

        try {

            String studentCode =
                    JOptionPane.showInputDialog(
                            this,
                            "Nhập mã sinh viên:"
                    );

            if (studentCode == null ||
                    studentCode.trim().isEmpty()) {

                return;
            }

            String fullName =
                    JOptionPane.showInputDialog(
                            this,
                            "Nhập họ tên:"
                    );

            String gender =
                    JOptionPane.showInputDialog(
                            this,
                            "Nhập giới tính:"
                    );

            String className =
                    JOptionPane.showInputDialog(
                            this,
                            "Nhập lớp:"
                    );

            String faculty =
                    JOptionPane.showInputDialog(
                            this,
                            "Nhập khoa:"
                    );

            String phone =
                    JOptionPane.showInputDialog(
                            this,
                            "Nhập số điện thoại:"
                    );

            String roomIdStr =
                    JOptionPane.showInputDialog(
                            this,
                            "Nhập ID phòng:"
                    );

            Room room = null;

            if (roomIdStr != null &&
                    !roomIdStr.trim().isEmpty()) {

                int roomId =
                        Integer.parseInt(
                                roomIdStr
                        );

                room =
                        roomDAO.findById(roomId);
            }

            Student student =
                    new Student();

            student.setStudentCode(studentCode);

            student.setFullName(fullName);

            student.setGender(gender);

            student.setClassName(className);

            student.setFaculty(faculty);

            student.setPhone(phone);

            student.setStatus(true);

            student.setRoom(room);

            boolean result =
                    studentDAO.save(student);

            if (result) {

                JOptionPane.showMessageDialog(
                        this,
                        "Thêm sinh viên thành công!"
                );

                loadStudents();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Phòng đầy hoặc dữ liệu lỗi!"
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    // =========================
    // EDIT STUDENT
    // =========================
    private void editStudent() {

        int row =
                table.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Chọn sinh viên cần sửa!"
            );

            return;
        }

        try {

            int studentId =
                    Integer.parseInt(
                            model.getValueAt(
                                    row,
                                    0
                            ).toString()
                    );

            Student student =
                    studentDAO.findById(
                            studentId
                    );

            if (student == null) {

                return;
            }

            String fullName =
                    JOptionPane.showInputDialog(
                            this,
                            "Họ tên:",
                            student.getFullName()
                    );

            String phone =
                    JOptionPane.showInputDialog(
                            this,
                            "SĐT:",
                            student.getPhone()
                    );

            student.setFullName(fullName);

            student.setPhone(phone);

            boolean result =
                    studentDAO.update(student);

            if (result) {

                JOptionPane.showMessageDialog(
                        this,
                        "Cập nhật thành công!"
                );

                loadStudents();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Cập nhật thất bại!"
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi: " + e.getMessage()
            );
        }
    }

    // =========================
    // DELETE STUDENT
    // =========================
    private void deleteStudent() {

        int row =
                table.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Chọn sinh viên cần xóa!"
            );

            return;
        }

        int confirm =
                JOptionPane.showConfirmDialog(
                        this,
                        "Bạn chắc chắn muốn xóa?",
                        "Xác nhận",
                        JOptionPane.YES_NO_OPTION
                );

        if (confirm !=
                JOptionPane.YES_OPTION) {

            return;
        }

        try {

            int studentId =
                    Integer.parseInt(
                            model.getValueAt(
                                    row,
                                    0
                            ).toString()
                    );

            Student student =
                    studentDAO.findById(
                            studentId
                    );

            if (student == null) {

                return;
            }

            boolean result =
                    studentDAO.delete(student);

            if (result) {

                JOptionPane.showMessageDialog(
                        this,
                        "Xóa thành công!"
                );

                loadStudents();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Xóa thất bại!"
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi: " + e.getMessage()
            );
        }
    }
}