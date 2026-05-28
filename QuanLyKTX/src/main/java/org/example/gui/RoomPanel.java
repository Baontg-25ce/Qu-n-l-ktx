package org.example.gui;

import org.example.client.KTXClient;
import org.example.dao.RoomDAO;
import org.example.dao.StudentDAO;
import org.example.entity.Room;
import org.example.entity.Student;
import org.example.ui.AppTheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.util.List;

public class RoomPanel extends JPanel {

    private JPanel roomGridPanel;
    private JScrollPane scrollPane;

    private JButton btnAdd;
    private JButton btnDelete;
    private JButton btnRefresh;
    private JButton btnViewStudents;
    private JButton btnApprove;
    private JButton btnRemoveStudent;
    private JButton btnRequestRoom;

    private RoomDAO roomDAO;
    private StudentDAO studentDAO;

    private KTXClient client;
    private String role;

    private Integer selectedRoomId = null;
    private JPanel selectedCard = null;

    private final DecimalFormat moneyFormat =
            new DecimalFormat("#,###");

    public RoomPanel(String role, KTXClient client) {

        this.role = role;
        this.client = client;

        roomDAO = new RoomDAO();
        studentDAO = new StudentDAO();

        initComponents();
        loadRooms();
        checkPermission();
    }

    private void initComponents() {

        setLayout(new BorderLayout(15, 15));
        setBackground(AppTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 25, 25, 25));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(AppTheme.BACKGROUND);

        JLabel lblTitle = new JLabel("Quản lý phòng");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(AppTheme.TEXT);

        JLabel lblSub = new JLabel("Danh sách phòng được hiển thị dạng thẻ");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblSub.setForeground(AppTheme.MUTED);

        JPanel titleBox = new JPanel(new GridLayout(2, 1));
        titleBox.setBackground(AppTheme.BACKGROUND);
        titleBox.add(lblTitle);
        titleBox.add(lblSub);

        JPanel buttonPanel =
                new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));

        buttonPanel.setBackground(AppTheme.BACKGROUND);

        btnAdd = createButton("+ Thêm phòng", AppTheme.PRIMARY);
        btnDelete = createButton("Xóa phòng", AppTheme.DANGER);
        btnRefresh = createButton("Làm mới", AppTheme.BLUE);
        btnViewStudents = createButton("Xem sinh viên", AppTheme.ORANGE);
        btnApprove = createButton("Duyệt yêu cầu", new Color(111, 66, 193));
        btnRemoveStudent = createButton("Xóa SV khỏi phòng", new Color(255, 92, 92));
        btnRequestRoom = createButton("Đăng ký phòng", AppTheme.BLUE);

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnViewStudents);
        buttonPanel.add(btnApprove);
        buttonPanel.add(btnRemoveStudent);
        buttonPanel.add(btnRequestRoom);

        headerPanel.add(titleBox, BorderLayout.WEST);
        headerPanel.add(buttonPanel, BorderLayout.EAST);

        roomGridPanel = new JPanel(new GridLayout(0, 2, 18, 18));
        roomGridPanel.setBackground(AppTheme.BACKGROUND);

        scrollPane = new JScrollPane(roomGridPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setBackground(AppTheme.BACKGROUND);

        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        btnRefresh.addActionListener(e -> loadRooms());
        btnAdd.addActionListener(e -> addRoom());
        btnDelete.addActionListener(e -> deleteRoom());
        btnViewStudents.addActionListener(e -> viewStudents());
        btnApprove.addActionListener(e -> approveRequest());
        btnRemoveStudent.addActionListener(e -> removeStudent());
        btnRequestRoom.addActionListener(e -> requestRoom());
    }

    private void checkPermission() {

        if (role == null) return;

        if (role.equalsIgnoreCase("STUDENT")) {
            btnAdd.setVisible(false);
            btnDelete.setVisible(false);
            btnApprove.setVisible(false);
            btnRemoveStudent.setVisible(false);
        } else {
            btnRequestRoom.setVisible(false);
        }
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFocusPainted(false);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

        return button;
    }

    private void loadRooms() {

        selectedRoomId = null;
        selectedCard = null;

        roomGridPanel.removeAll();

        List<Room> rooms = roomDAO.findAll();

        if (rooms == null || rooms.isEmpty()) {
            JLabel empty = new JLabel("Chưa có phòng nào", SwingConstants.CENTER);
            empty.setFont(new Font("Segoe UI", Font.BOLD, 20));
            empty.setForeground(AppTheme.MUTED);
            roomGridPanel.add(empty);
        } else {
            for (Room room : rooms) {
                roomGridPanel.add(createRoomCard(room));
            }
        }

        roomGridPanel.revalidate();
        roomGridPanel.repaint();
    }

    private JPanel createRoomCard(Room room) {

        RoundedPanel card = new RoundedPanel(22);
        card.setLayout(new BorderLayout(15, 15));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        card.setPreferredSize(new Dimension(430, 220));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        Color accent = getRoomColor(room);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JPanel leftInfo = new JPanel(new GridLayout(2, 1, 0, 4));
        leftInfo.setOpaque(false);

        JLabel lblRoomNumber = new JLabel(room.getRoomNumber());
        lblRoomNumber.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblRoomNumber.setForeground(accent);

        JLabel lblType = new JLabel("Loại phòng: " + safe(room.getRoomType()));
        lblType.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblType.setForeground(AppTheme.TEXT);

        leftInfo.add(lblRoomNumber);
        leftInfo.add(lblType);

        JLabel lblStatus = new JLabel(room.getStatus(), SwingConstants.CENTER);
        lblStatus.setOpaque(true);
        lblStatus.setForeground(Color.WHITE);
        lblStatus.setBackground(
                "FULL".equalsIgnoreCase(room.getStatus())
                        ? AppTheme.DANGER
                        : new Color(40, 167, 69)
        );
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblStatus.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));

        top.add(leftInfo, BorderLayout.WEST);
        top.add(lblStatus, BorderLayout.EAST);

        JPanel center = new JPanel(new GridLayout(3, 1, 0, 8));
        center.setOpaque(false);

        center.add(createInfoLine("Sức chứa", String.valueOf(room.getCapacity())));
        center.add(createInfoLine("Đang ở", room.getCurrentOccupancy() + "/" + room.getCapacity()));
        center.add(createInfoLine("Còn trống", String.valueOf(room.getCapacity() - room.getCurrentOccupancy())));

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);

        JLabel lblPrice = new JLabel(
                moneyFormat.format(room.getPrice()) + " đ / tháng"
        );
        lblPrice.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblPrice.setForeground(AppTheme.TEXT);

        bottom.add(lblPrice, BorderLayout.WEST);

        card.add(top, BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);

        card.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {
                selectRoomCard(card, room.getId());
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                if (selectedCard != card) {
                    card.setBackground(new Color(250, 255, 254));
                    card.repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (selectedCard != card) {
                    card.setBackground(Color.WHITE);
                    card.repaint();
                }
            }
        });

        return card;
    }

    private JPanel createInfoLine(String label, String value) {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lbl.setForeground(AppTheme.MUTED);

        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 15));
        val.setForeground(AppTheme.TEXT);

        panel.add(lbl, BorderLayout.WEST);
        panel.add(val, BorderLayout.EAST);

        return panel;
    }

    private void selectRoomCard(JPanel card, Integer roomId) {

        if (selectedCard != null) {
            selectedCard.setBackground(Color.WHITE);
            selectedCard.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        }

        selectedCard = card;
        selectedRoomId = roomId;

        selectedCard.setBackground(new Color(230, 250, 247));
        selectedCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.PRIMARY, 2),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        selectedCard.repaint();
    }

    private Color getRoomColor(Room room) {

        if ("VIP".equalsIgnoreCase(room.getRoomType())) {
            return new Color(111, 66, 193);
        }

        if ("Nữ".equalsIgnoreCase(room.getRoomType())
                || "Nu".equalsIgnoreCase(room.getRoomType())) {
            return new Color(232, 62, 140);
        }

        return AppTheme.PRIMARY_DARK;
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private Integer requireSelectedRoom() {

        if (selectedRoomId == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng chọn một phòng trước!"
            );
            return null;
        }

        return selectedRoomId;
    }

    private void addRoom() {

        try {
            String roomNumber =
                    JOptionPane.showInputDialog(this, "Nhập số phòng:");

            if (roomNumber == null || roomNumber.trim().isEmpty()) return;

            String roomType =
                    JOptionPane.showInputDialog(this, "Nhập loại phòng:");

            int capacity =
                    Integer.parseInt(
                            JOptionPane.showInputDialog(this, "Nhập sức chứa:")
                    );

            double price =
                    Double.parseDouble(
                            JOptionPane.showInputDialog(this, "Nhập giá phòng:")
                    );

            Room room = new Room();
            room.setRoomNumber(roomNumber.trim());
            room.setRoomType(roomType);
            room.setCapacity(capacity);
            room.setCurrentOccupancy(0);
            room.setPrice(price);
            room.setStatus("AVAILABLE");

            boolean result = roomDAO.save(room);

            if (result) {
                JOptionPane.showMessageDialog(this, "Thêm phòng thành công!");
                loadRooms();
            } else {
                JOptionPane.showMessageDialog(this, "Thêm phòng thất bại!");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
        }
    }

    private void deleteRoom() {

        Integer roomId = requireSelectedRoom();
        if (roomId == null) return;

        Room room = roomDAO.findById(roomId);

        if (room == null) return;

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Xóa phòng " + room.getRoomNumber() + "?",
                "Xác nhận",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            boolean result = roomDAO.delete(room);

            if (result) {
                JOptionPane.showMessageDialog(this, "Xóa thành công!");
                loadRooms();
            } else {
                JOptionPane.showMessageDialog(this, "Xóa thất bại!");
            }
        }
    }

    private void viewStudents() {

        Integer roomId = requireSelectedRoom();
        if (roomId == null) return;

        List<Student> students = roomDAO.getStudentsInRoom(roomId);

        if (students == null || students.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Phòng chưa có sinh viên!");
            return;
        }

        StringBuilder builder = new StringBuilder();

        for (Student s : students) {
            builder.append("ID: ").append(s.getId()).append("\n");
            builder.append("MSSV: ").append(s.getStudentCode()).append("\n");
            builder.append("Họ tên: ").append(s.getFullName()).append("\n");
            builder.append("----------------------\n");
        }

        JTextArea area = new JTextArea(builder.toString());
        area.setEditable(false);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JOptionPane.showMessageDialog(
                this,
                new JScrollPane(area),
                "Danh sách sinh viên",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void requestRoom() {

        Integer roomId = requireSelectedRoom();
        if (roomId == null) return;

        try {
            String studentIdInput =
                    JOptionPane.showInputDialog(this, "Nhập ID sinh viên:");

            if (studentIdInput == null
                    || studentIdInput.trim().isEmpty()) {
                return;
            }

            int studentId = Integer.parseInt(studentIdInput);

            boolean result = studentDAO.requestRoom(studentId, roomId);

            if (result) {
                JOptionPane.showMessageDialog(this, "Đã gửi yêu cầu tới admin!");
            } else {
                JOptionPane.showMessageDialog(this, "Không thể gửi yêu cầu!");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
        }
    }

    private void approveRequest() {

        List<Student> requests = studentDAO.getPendingRequests();

        if (requests == null || requests.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không có yêu cầu nào!");
            return;
        }

        StringBuilder builder = new StringBuilder();

        for (Student s : requests) {
            builder.append("ID: ").append(s.getId());
            builder.append(" | ").append(s.getFullName());
            builder.append(" | Phòng: ");

            if (s.getRequestRoom() != null) {
                builder.append(s.getRequestRoom().getRoomNumber());
            }

            builder.append("\n");
        }

        JTextArea area = new JTextArea(builder.toString());
        area.setEditable(false);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JOptionPane.showMessageDialog(
                this,
                new JScrollPane(area),
                "Danh sách yêu cầu",
                JOptionPane.INFORMATION_MESSAGE
        );

        String input =
                JOptionPane.showInputDialog(
                        this,
                        "Nhập ID sinh viên cần duyệt:"
                );

        if (input == null || input.trim().isEmpty()) return;

        int studentId = Integer.parseInt(input);

        boolean result =
                studentDAO.approveRoomRequest(studentId);

        if (result) {
            JOptionPane.showMessageDialog(this, "Duyệt thành công!");
            loadRooms();
        } else {
            JOptionPane.showMessageDialog(this, "Duyệt thất bại!");
        }
    }

    private void removeStudent() {

        try {
            String input =
                    JOptionPane.showInputDialog(this, "Nhập ID sinh viên:");

            if (input == null || input.trim().isEmpty()) return;

            int studentId = Integer.parseInt(input);

            boolean result =
                    roomDAO.removeStudentFromRoom(studentId);

            if (result) {
                JOptionPane.showMessageDialog(this, "Đã xóa sinh viên!");
                loadRooms();
            } else {
                JOptionPane.showMessageDialog(this, "Không thể xóa!");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
        }
    }

    private static class RoundedPanel extends JPanel {

        private final int radius;

        public RoundedPanel(int radius) {
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(getBackground());

            g2.fillRoundRect(
                    0,
                    0,
                    getWidth() - 1,
                    getHeight() - 1,
                    radius,
                    radius
            );

            g2.setColor(new Color(220, 235, 233));

            g2.drawRoundRect(
                    0,
                    0,
                    getWidth() - 1,
                    getHeight() - 1,
                    radius,
                    radius
            );

            g2.dispose();

            super.paintComponent(g);
        }
    }
}