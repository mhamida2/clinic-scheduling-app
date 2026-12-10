package clinic.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;

public class ClinicClient implements AutoCloseable {

    private final Socket socket;
    private final BufferedReader reader;
    private final PrintWriter writer;

    public ClinicClient(String host, int port) throws IOException {
        socket = new Socket(host, port);
        try {
            socket.setSoTimeout(5000);
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new PrintWriter(socket.getOutputStream(), true);
        } catch (IOException e) {
            socket.close();
            throw e;
        }
    }

    public ArrayList<String> getProviders() throws IOException {
        return readList("PROVIDERS");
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

    private String sendCommand(String command) throws IOException {
        writer.println(command);
        if (writer.checkError()) {
            throw new IOException("Could not send the request to the server.");
        }

        String answer = reader.readLine();
        if (answer == null) {
            throw new IOException("Lost connection to the server.");
        }
        return answer;
    }

    private ArrayList<String> readList(String command) throws IOException {
        String firstLine = sendCommand(command);
        if (!firstLine.startsWith("OK ")) {
            throw new IOException("Unexpected server response: " + firstLine);
        }

        int count;
        try {
            count = Integer.parseInt(firstLine.substring(3));
        } catch (NumberFormatException e) {
            throw new IOException("Invalid row count: " + firstLine, e);
        }
        if (count < 0) {
            throw new IOException("Invalid row count: " + count);
        }

        ArrayList<String> results = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String line = reader.readLine();
            if (line == null) {
                throw new IOException("Lost connection while reading the results.");
            }
            results.add(line);
        }
        return results;
    }

    @Override
    public void close() throws IOException {
        if (socket.isClosed()) {
            return;
        }
        try {
            sendCommand("QUIT");
        } finally {
            socket.close();
        }
    }

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 5001;

        try (ClinicClient client = new ClinicClient("localhost", port)) {
            System.out.println("Providers: " + client.getProviders());
            System.out.println("Open slots for provider 1: " + client.getAvailableSlots(1));
        }
    }
}