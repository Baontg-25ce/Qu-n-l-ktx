package org.example.util;

import org.example.entity.Student;

import java.io.*;
import java.util.List;

public class FileUtil {

    public static void exportStudentsToCSV(List<Student> students, String filePath) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {

            writer.println("ID,StudentCode,FullName,Gender,ClassName,Faculty,Phone,Email");

            for (Student s : students) {
                writer.println(
                        s.getId() + "," +
                                s.getStudentCode() + "," +
                                s.getFullName() + "," +
                                s.getGender() + "," +
                                s.getClassName() + "," +
                                s.getFaculty() + "," +
                                s.getPhone() + "," +
                                s.getEmail()
                );
            }

            System.out.println("Export CSV successful: " + filePath);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void exportStudentsToTXT(List<Student> students, String filePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {

            for (Student s : students) {
                writer.write("=====================================");
                writer.newLine();
                writer.write("ID: " + s.getId());
                writer.newLine();
                writer.write("Mã SV: " + s.getStudentCode());
                writer.newLine();
                writer.write("Họ tên: " + s.getFullName());
                writer.newLine();
                writer.write("Giới tính: " + s.getGender());
                writer.newLine();
                writer.write("Lớp: " + s.getClassName());
                writer.newLine();
                writer.write("Khoa: " + s.getFaculty());
                writer.newLine();
                writer.write("SĐT: " + s.getPhone());
                writer.newLine();
                writer.write("Email: " + s.getEmail());
                writer.newLine();
                writer.write("=====================================");
                writer.newLine();
            }

            System.out.println("Export TXT successful: " + filePath);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String readTextFile(String filePath) {
        StringBuilder content = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;

            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return content.toString();
    }

    public static void writeTextFile(String filePath, String content) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write(content);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}