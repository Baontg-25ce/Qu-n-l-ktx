package org.example.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class PasswordUtil {

    // =========================
    // HASH PASSWORD
    // =========================
    public static String hashPassword(String password) {

        try {

            MessageDigest md =
                    MessageDigest.getInstance("SHA-256");

            byte[] hashBytes =
                    md.digest(
                            password.getBytes(
                                    StandardCharsets.UTF_8
                            )
                    );

            StringBuilder sb =
                    new StringBuilder();

            for (byte b : hashBytes) {

                sb.append(
                        String.format("%02x", b)
                );
            }

            return sb.toString();

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }

    // =========================
    // VERIFY PASSWORD
    // =========================
    public static boolean verifyPassword(
            String rawPassword,
            String hashedPassword
    ) {

        // kiểm tra null
        if (rawPassword == null
                || hashedPassword == null) {

            return false;
        }

        // hash mật khẩu nhập vào
        String hashedInput =
                hashPassword(rawPassword);

        // so sánh
        return hashedInput != null
                && hashedInput.equals(hashedPassword);
    }
}