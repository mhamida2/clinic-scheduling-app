package com.clinic;

import clinic.client.ClinicClient;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AppointmentService {

    // Defaults for the existing GUI on your Mac. Patient 1 is Alex.
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 5001;
    private static final int DEFAULT_PATIENT_ID = 1;

    private static final DateTimeFormatter SERVER_TIME =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DISPLAY_DATE =
            DateTimeFormatter.ofPattern("MM/dd/yyyy");
    private static final DateTimeFormatter DISPLAY_TIME =
            DateTimeFormatter.ofPattern("h:mm a", Locale.US);

    private volatile int bookingCount;

    public record Provider(int id, String name, String specialty) {
        @Override
        public String toString() {
            return name;
        }
    }

    public List<Provider> loadProviders(String host, int port) throws IOException {
        List<Provider> providers = new ArrayList<>();

        try (var client = new ClinicClient(host, port)) {
            for (String row : client.getProviders()) {
                String[] fields = splitRow(row, 3);
                providers.add(new Provider(
                        parseId(fields[0]), fields[1], fields[2]));
            }
        }

        return providers;
    }

    public List<Appointment> loadAvailableAppointments(
            String host, int port, List<Provider> providers) throws IOException {
        List<Appointment> appointments = new ArrayList<>();

        try (var client = new ClinicClient(host, port)) {
            for (Provider provider : providers) {
                for (String row : client.getAvailableSlots(provider.id())) {
                    // SLOTS returns slotId | start | end
                    String[] fields = splitRow(row, 3);
                    appointments.add(makeAppointment(
                            parseId(fields[0]), null, provider.name(), fields[1]));
                }
            }
        }

        return appointments;
    }

    public List<Appointment> loadMyAppointments(
            String host, int port, int patientId) throws IOException {
        List<Appointment> bookings = new ArrayList<>();

        try (var client = new ClinicClient(host, port)) {
            for (String row : client.getMyAppointments(patientId)) {
                // MINE returns bookingId | slotId | provider | start | end
                String[] fields = splitRow(row, 5);
                int bookingId = parseId(fields[0]);
                int slotId = parseId(fields[1]);
                bookings.add(makeAppointment(
                        slotId, bookingId, fields[2], fields[3]));
            }
        }

        bookingCount = bookings.size();
        return bookings;
    }

    public boolean canBook(Appointment appointment) {
        return appointment != null
                && appointment.getSlotId() != null
                && appointment.getBookingId() == null
                && "Available".equals(appointment.getStatus());
    }

    public boolean canCancel(Appointment appointment) {
        return appointment != null
                && appointment.getBookingId() != null
                && "Booked".equals(appointment.getStatus());
    }

    public String bookAppointment(String host, int port, int patientId, int slotId)
            throws IOException {
        try (var client = new ClinicClient(host, port)) {
            return client.bookAppointment(patientId, slotId);
        }
    }

    public String cancelAppointment(
            String host, int port, int patientId, int bookingId) throws IOException {
        try (var client = new ClinicClient(host, port)) {
            return client.cancelAppointment(patientId, bookingId);
        }
    }

    // Supports GUI handlers that still pass just the selected row.
    public boolean bookAppointment(Appointment appointment) {
        if (!canBook(appointment)) {
            return false;
        }

        try {
            String reply = bookAppointment(DEFAULT_HOST, DEFAULT_PORT,
                    DEFAULT_PATIENT_ID, appointment.getSlotId());
            if ("Appointment booked!".equals(reply)) {
                appointment.setStatus("Booked");
                bookingCount++;
                return true;
            }
        } catch (IOException e) {
            System.err.println("Could not confirm booking: " + e.getMessage());
        }
        return false;
    }

    public boolean cancelAppointment(Appointment appointment) {
        if (!canCancel(appointment)) {
            return false;
        }

        try {
            String reply = cancelAppointment(DEFAULT_HOST, DEFAULT_PORT,
                    DEFAULT_PATIENT_ID, appointment.getBookingId());
            if ("Appointment canceled.".equals(reply)) {
                appointment.setStatus("Available");
                bookingCount = Math.max(0, bookingCount - 1);
                return true;
            }
        } catch (IOException e) {
            System.err.println("Could not confirm cancellation: " + e.getMessage());
        }
        return false;
    }

    public int getBookingCount() {
        return bookingCount;
    }

    private static Appointment makeAppointment(
            int slotId, Integer bookingId, String doctor, String startTime)
            throws IOException {
        try {
            LocalDateTime start = LocalDateTime.parse(startTime, SERVER_TIME);
            String status = bookingId == null ? "Available" : "Booked";
            return new Appointment(slotId, bookingId, doctor,
                    start.format(DISPLAY_DATE), start.format(DISPLAY_TIME), status);
        } catch (DateTimeParseException e) {
            throw new IOException("Invalid appointment start time: " + startTime, e);
        }
    }

    private static String[] splitRow(String row, int expectedFields)
            throws IOException {
        String[] fields = row.split("\\|", -1);
        if (fields.length != expectedFields) {
            throw new IOException("Unexpected server row: " + row);
        }
        return fields;
    }

    private static int parseId(String value) throws IOException {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IOException("Invalid ID from server: " + value, e);
        }
    }
}