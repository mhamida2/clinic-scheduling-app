package clinic.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class BookingRepository {

    public record Provider(int providerId, String name, String specialty) {}

    public List<Provider> listProviders(Connection connection) throws SQLException {
        String sql = "SELECT provider_id, name, specialty FROM providers ORDER BY name";

        List<Provider> providers = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                providers.add(new Provider(
                        rows.getInt("provider_id"),
                        rows.getString("name"),
                        rows.getString("specialty")
                ));
            }
        }
        return providers;
    }

    public record AvailableSlot(int slotId, String startTime, String endTime) {}

    public List<AvailableSlot> listAvailableSlots(Connection connection, int providerId)
            throws SQLException {
        String sql = """
                SELECT s.slot_id, s.start_time, s.end_time
                FROM time_slots AS s
                WHERE s.provider_id = ?
                  AND NOT EXISTS (
                      SELECT 1
                      FROM bookings AS b
                      WHERE b.slot_id = s.slot_id
                  )
                ORDER BY s.start_time
                """;

        List<AvailableSlot> slots = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, providerId);

            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    slots.add(new AvailableSlot(
                            rows.getInt("slot_id"),
                            rows.getString("start_time"),
                            rows.getString("end_time")
                    ));
                }
            }
        }

        return slots;
    }

    public record Appointment(int bookingId, int slotId, String providerName,
                              String startTime, String endTime) {}

    public List<Appointment> listMyAppointments(Connection connection, int patientId)
            throws SQLException {
        String sql = """
            SELECT b.booking_id, s.slot_id, p.name AS provider_name,
                   s.start_time, s.end_time
            FROM bookings AS b
            JOIN time_slots AS s ON s.slot_id = b.slot_id
            JOIN providers AS p ON p.provider_id = s.provider_id
            WHERE b.patient_id = ?
            ORDER BY s.start_time, b.booking_id
            """;

        List<Appointment> appointments = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, patientId);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    appointments.add(new Appointment(
                            rows.getInt("booking_id"),
                            rows.getInt("slot_id"),
                            rows.getString("provider_name"),
                            rows.getString("start_time"),
                            rows.getString("end_time")
                    ));
                }
            }
        }
        return appointments;
    }

    public boolean bookSlot(Connection connection, int patientId, int slotId)
            throws SQLException {
        String sql = "INSERT INTO bookings (patient_id, slot_id) VALUES (?, ?) "
                + "ON CONFLICT(slot_id) DO NOTHING";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, patientId);
            statement.setInt(2, slotId);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean cancelBooking(Connection connection, int patientId, int bookingId)
            throws SQLException {
        String sql = "DELETE FROM bookings WHERE booking_id = ? AND patient_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookingId);
            statement.setInt(2, patientId);
            return statement.executeUpdate() == 1;
        }
    }
}