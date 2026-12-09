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
        return readList("SLOTS " + providerId);
    }

    public ArrayList<String> getMyAppointments(int patientId) throws IOException {
        return readList("MINE " + patientId);
    }

    public String bookAppointment(int patientId, int slotId) throws IOException {
        String answer = sendCommand("BOOK " + patientId + " " + slotId);

        if (answer.equals("OK BOOKED")) {
            return "Appointment booked!";
        } else if (answer.equals("ERR SLOT_TAKEN")) {
            return "Sorry, another patient just took that time. Please pick another one.";
        } else {
            return "Could not book: " + answer;
        }
    }

    public String cancelAppointment(int patientId, int bookingId) throws IOException {
        String answer = sendCommand("CANCEL " + patientId + " " + bookingId);

        if (answer.equals("OK CANCELLED")) {
            return "Appointment canceled.";
        } else if (answer.equals("ERR NOT_FOUND")) {
            return "Could not find that appointment.";
        } else {
            return "Could not cancel: " + answer;
        }
    }

    public void close() {
        try {
            writer.println("QUIT");
            reader.readLine();
            socket.close();
        } catch (IOException e) {
            System.out.println("Connection was already closed.");
        }
    }

    private String sendCommand(String command) throws IOException {
        writer.println(command);
        String answer = reader.readLine();

        if (answer == null) {
            throw new IOException("Lost connection to the server.");
        }
        return answer;
    }

    private ArrayList<String> readList(String command) throws IOException {
        String firstLine = sendCommand(command);

        if (firstLine.startsWith("ERR")) {
            throw new IOException("Server error: " + firstLine);
        }

        ArrayList<String> results = new ArrayList<>();
        int count = Integer.parseInt(firstLine.substring(3));

        for (int i = 0; i < count; i++) {
            String line = reader.readLine();
            if (line == null) {
                throw new IOException("Lost connection to the server.");
            }
            results.add(line);
        }
        return results;
    }

    public static void main(String[] args) throws IOException {
        ClinicClient client = new ClinicClient("localhost", 5000);

        System.out.println("Open slots: " + client.getAvailableSlots(1));
        System.out.println(client.bookAppointment(1, 1));

        ArrayList<String> mine = client.getMyAppointments(1);
        System.out.println("My appointments: " + mine);

        if (!mine.isEmpty()) {
            int bookingId = Integer.parseInt(mine.get(0).split("\\|")[0]);
            System.out.println(client.cancelAppointment(1, bookingId));
        }

        client.close();
    }
}