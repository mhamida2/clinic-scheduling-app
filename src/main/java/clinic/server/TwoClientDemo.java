package clinic.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;

/**
 * Shows the server handling two clients at once.
 *
 * Start ClinicServer first, then run this. Alex (patient 1) and Jordan
 * (patient 2) connect at the same time, both see slot 1, and both try to
 * book it at the same moment. Exactly one succeeds. Then Alex disconnects
 * and Jordan keeps using the server.
 */
public class TwoClientDemo {

    private static final int SLOT_TO_FIGHT_OVER = 1;

    public static void main(String[] args) throws Exception {
        try (DemoClient alex = new DemoClient("Alex", 1);
             DemoClient jordan = new DemoClient("Jordan", 2)) {

            System.out.println("Both clients connected.");
            alex.show("SLOTS 1");
            jordan.show("SLOTS 1");

            // Release both booking requests at the same instant.
            CountDownLatch go = new CountDownLatch(1);
            String[] results = new String[2];
            Thread t1 = new Thread(() -> results[0] = alex.bookWhen(go, SLOT_TO_FIGHT_OVER));
            Thread t2 = new Thread(() -> results[1] = jordan.bookWhen(go, SLOT_TO_FIGHT_OVER));
            t1.start();
            t2.start();
            go.countDown();
            t1.join();
            t2.join();

            System.out.println("Alex   BOOK slot " + SLOT_TO_FIGHT_OVER + " -> " + results[0]);
            System.out.println("Jordan BOOK slot " + SLOT_TO_FIGHT_OVER + " -> " + results[1]);

            DemoClient winner = results[0].equals("OK BOOKED") ? alex : jordan;
            winner.show("MINE " + winner.patientId);
            winner.show("SLOTS 1");

            // Undo the booking so the demo can be run again.
            String bookingId = winner.firstBookingIdForSlot(SLOT_TO_FIGHT_OVER);
            winner.show("CANCEL " + winner.patientId + " " + bookingId);

            System.out.println("\nAlex disconnects...");
            alex.show("QUIT");
            alex.close();

            System.out.println("Jordan is still connected:");
            jordan.show("SLOTS 1");
            jordan.show("QUIT");
        }
    }

    /** Minimal socket client used only for this demo (Ali's ClinicClient is the real one). */
    private static class DemoClient implements AutoCloseable {
        final String name;
        final int patientId;
        final Socket socket;
        final BufferedReader in;
        final PrintWriter out;

        DemoClient(String name, int patientId) throws IOException {
            this.name = name;
            this.patientId = patientId;
            socket = new Socket("localhost", ClinicServer.DEFAULT_PORT);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
        }

        /** Sends a request and returns the full response (status line plus any data lines). */
        synchronized String send(String request) throws IOException {
            out.println(request);
            StringBuilder response = new StringBuilder(in.readLine());
            String[] status = response.toString().split(" ");
            if (status[0].equals("OK") && status.length == 2 && status[1].matches("\\d+")) {
                int count = Integer.parseInt(status[1]);
                for (int i = 0; i < count; i++) {
                    response.append("\n      ").append(in.readLine());
                }
            }
            return response.toString();
        }

        void show(String request) throws IOException {
            System.out.println(name + " " + request + " -> " + send(request));
        }

        String bookWhen(CountDownLatch go, int slotId) {
            try {
                go.await();
                return send("BOOK " + patientId + " " + slotId);
            } catch (Exception e) {
                return "FAILED: " + e.getMessage();
            }
        }

        String firstBookingIdForSlot(int slotId) throws IOException {
            for (String row : send("MINE " + patientId).split("\n")) {
                String[] fields = row.trim().split("\\|");
                if (fields.length == 5 && fields[1].equals(String.valueOf(slotId))) {
                    return fields[0];
                }
            }
            throw new IOException(name + " has no booking for slot " + slotId);
        }

        @Override
        public void close() throws IOException {
            socket.close();
        }
    }
}
