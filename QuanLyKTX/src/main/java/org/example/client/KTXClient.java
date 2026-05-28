package org.example.client;

import java.io.*;
import java.net.Socket;

public class KTXClient {

    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 9999;

    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;

    public boolean connect() {
        try {
            socket = new Socket(SERVER_HOST, SERVER_PORT);

            reader = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            writer = new PrintWriter(
                    socket.getOutputStream(), true);

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public String sendRequest(String request) {
        try {
            writer.println(request);
            return reader.readLine();
        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR|" + e.getMessage();
        }
    }

    public String login(String username, String password) {
        return sendRequest("LOGIN|" + username + "|" + password);
    }

    public String getStudents() {
        return sendRequest("GET_STUDENTS");
    }

    public String getRooms() {
        return sendRequest("GET_ROOMS");
    }

    public void disconnect() {
        try {
            if (reader != null) reader.close();
            if (writer != null) writer.close();
            if (socket != null) socket.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}