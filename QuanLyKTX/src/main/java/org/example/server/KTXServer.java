package org.example.server;

import org.example.dao.RoomDAO;
import org.example.dao.StudentDAO;
import org.example.dao.UserDAO;
import org.example.entity.Room;
import org.example.entity.Student;
import org.example.entity.User;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;

public class KTXServer {

    private static final int PORT = 9999;

    public static void main(String[] args) {
        System.out.println("KTX Server đang khởi động...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server đang lắng nghe tại cổng " + PORT);

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Client đã kết nối: " + socket.getInetAddress());

                new ClientHandler(socket).start();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static class ClientHandler extends Thread {

        private Socket socket;
        private BufferedReader reader;
        private PrintWriter writer;

        private UserDAO userDAO = new UserDAO();
        private StudentDAO studentDAO = new StudentDAO();
        private RoomDAO roomDAO = new RoomDAO();

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                reader = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));
                writer = new PrintWriter(
                        socket.getOutputStream(), true);

                String request;

                while ((request = reader.readLine()) != null) {
                    System.out.println("Nhận yêu cầu: " + request);
                    String response = processRequest(request);
                    writer.println(response);
                }

            } catch (Exception e) {
                System.out.println("Client ngắt kết nối.");
            } finally {
                try {
                    socket.close();
                } catch (Exception ignored) {
                }
            }
        }

        private String processRequest(String request) {
            try {
                String[] parts = request.split("\\|");

                switch (parts[0].toUpperCase()) {

                    case "LOGIN":
                        return handleLogin(parts);

                    case "GET_STUDENTS":
                        return handleGetStudents();

                    case "GET_ROOMS":
                        return handleGetRooms();

                    default:
                        return "ERROR|Unknown command";
                }

            } catch (Exception e) {
                e.printStackTrace();
                return "ERROR|" + e.getMessage();
            }
        }

        private String handleLogin(String[] parts) {
            if (parts.length < 3) {
                return "ERROR|Invalid LOGIN command";
            }

            String username = parts[1];
            String password = parts[2];

            User user = userDAO.login(username, password);

            if (user != null) {
                // Response format: SUCCESS|userId|username|fullName|role
                String response = "SUCCESS|" +
                        user.getId() + "|" +
                        user.getUsername() + "|" +
                        user.getFullName() + "|" +
                        user.getRole();

                System.out.println("Đăng nhập thành công: " + response);
                return response;
            }

            System.out.println("Đăng nhập thất bại cho user: " + username);
            return "ERROR|Sai tên đăng nhập hoặc mật khẩu";
        }

        private String handleGetStudents() {
            List<Student> students = studentDAO.findAll();

            StringBuilder sb = new StringBuilder();
            sb.append("SUCCESS|").append(students.size());

            for (Student s : students) {
                sb.append("|")
                        .append(s.getStudentCode()).append(";")
                        .append(s.getFullName()).append(";")
                        .append(s.getGender()).append(";")
                        .append(s.getClassName());
            }

            return sb.toString();
        }

        private String handleGetRooms() {
            List<Room> rooms = roomDAO.findAll();

            StringBuilder sb = new StringBuilder();
            sb.append("SUCCESS|").append(rooms.size());

            for (Room r : rooms) {
                sb.append("|")
                        .append(r.getRoomNumber()).append(";")
                        .append(r.getRoomType()).append(";")
                        .append(r.getCurrentOccupancy()).append("/")
                        .append(r.getCapacity()).append(";")
                        .append(r.getPrice());
            }

            return sb.toString();
        }
    }
}