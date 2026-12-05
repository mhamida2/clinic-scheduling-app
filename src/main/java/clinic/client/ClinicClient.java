package clinic.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;

public class ClinicClient {

    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;

    public ClinicClient(String host, int port) throws IOException {
        socket = new Socket(host, port);
        reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        writer = new PrintWriter(socket.getOutputStream(), true);
    }

    public ArrayList<String> getAvailableSlots(int providerId) throws IOException {
        writer.println("SLOTS " + providerId);
        ArrayList<String> slots = new ArrayList<>();

        String firstLine = reader.readLine();
        int count = Integer.parseInt(firstLine.substring(3));
        for (int i = 0; i < count; i++) {
            slots.add(reader.readLine());
        }
        return slots;
    }

    public void close() throws IOException {
        socket.close();
    }
}