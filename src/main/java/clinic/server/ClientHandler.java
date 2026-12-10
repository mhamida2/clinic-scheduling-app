package clinic.server;

import clinic.database.BookingRepository;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/**
 * Talks to one connected client on its own thread.
 *
 * Protocol (one request per line, words separated by spaces):
 *
 *   PROVIDERS                     -> OK count, then count lines: providerId|name|specialty
 *   SLOTS  providerId             -> OK count, then count lines: slotId|start|end
 *   MINE   patientId              -> OK count, then count lines: bookingId|slotId|provider|start|end
 *   BOOK   patientId slotId       -> OK BOOKED      or  ERR SLOT_TAKEN
 *   CANCEL patientId bookingId    -> OK CANCELLED   or  ERR NOT_FOUND
 *   QUIT                          -> OK BYE (then the connection closes)
 *
 * Anything else gets a line starting with ERR.
 */
public class ClientHandler implements Runnable {

    private final Socket socket;
    private final int clientNumber;
    private final BookingRepository repository = new BookingRepository();

    public ClientHandler(Socket socket, int clientNumber) {
        this.socket = socket;
        this.clientNumber = clientNumber;
    }

    @Override
    public void run() {
        // Each client gets its own database connection, so threads never share one.
        try (socket;
             Connection db = openDatabase();
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            String line;
            while ((line = in.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                log("-> " + line);

                if (line.equalsIgnoreCase("QUIT")) {
                    out.println("OK BYE");
                    break;
                }
                handleRequest(line, db, out);
            }
        } catch (IOException | SQLException e) {
            log("error: " + e.getMessage());
        } finally {
            log("disconnected");
        }
    }

    private void handleRequest(String line, Connection db, PrintWriter out) {
        String[] parts = line.split("\\s+");
        String command = parts[0].toUpperCase();

        try {
            switch (command) {
                case "PROVIDERS" -> {
                    requireArgs(parts, 0);
                    List<BookingRepository.Provider> providers = repository.listProviders(db);
                    out.println("OK " + providers.size());
                    for (var p : providers) {
                        out.println(p.providerId() + "|" + p.name() + "|" + p.specialty());
                    }
                }
                case "SLOTS" -> {
                    requireArgs(parts, 1);
                    List<BookingRepository.AvailableSlot> slots =
                            repository.listAvailableSlots(db, Integer.parseInt(parts[1]));
                    out.println("OK " + slots.size());
                    for (var slot : slots) {
                        out.println(slot.slotId() + "|" + slot.startTime() + "|" + slot.endTime());
                    }
                }
                case "MINE" -> {
                    requireArgs(parts, 1);
                    List<BookingRepository.Appointment> appointments =
                            repository.listMyAppointments(db, Integer.parseInt(parts[1]));
                    out.println("OK " + appointments.size());
                    for (var a : appointments) {
                        out.println(a.bookingId() + "|" + a.slotId() + "|" + a.providerName()
                                + "|" + a.startTime() + "|" + a.endTime());
                    }
                }
                case "BOOK" -> {
                    requireArgs(parts, 2);
                    boolean booked = repository.bookSlot(db,
                            Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
                    out.println(booked ? "OK BOOKED" : "ERR SLOT_TAKEN");
                }
                case "CANCEL" -> {
                    requireArgs(parts, 2);
                    boolean cancelled = repository.cancelBooking(db,
                            Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
                    out.println(cancelled ? "OK CANCELLED" : "ERR NOT_FOUND");
                }
                default -> out.println("ERR UNKNOWN_COMMAND " + command);
            }
        } catch (NumberFormatException e) {
            out.println("ERR BAD_NUMBER");
        } catch (IllegalArgumentException e) {
            out.println("ERR " + e.getMessage());
        } catch (SQLException e) {
            log("database error: " + e.getMessage());
            out.println("ERR DATABASE");
        }
    }

    private static void requireArgs(String[] parts, int count) {
        if (parts.length != count + 1) {
            throw new IllegalArgumentException("WRONG_ARGUMENT_COUNT");
        }
    }

    private static Connection openDatabase() throws SQLException {
        Connection db = DriverManager.getConnection(ClinicServer.DATABASE_URL);
        try (Statement sql = db.createStatement()) {
            sql.execute("PRAGMA foreign_keys = ON");
            // Wait (instead of failing) if another client's thread is writing at the same moment.
            sql.execute("PRAGMA busy_timeout = 5000");
        }
        return db;
    }

    private void log(String message) {
        System.out.println("[client " + clientNumber + " | " + Thread.currentThread().getName() + "] " + message);
    }
}
