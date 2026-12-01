package clinic.database;

import java.sql.DriverManager;
import java.sql.SQLException;

public class BookingDemo {
    public static void main(String[] args) throws SQLException {
        var repository = new BookingRepository();

        try (var db = DriverManager.getConnection("jdbc:sqlite:database/clinic.db");
             var sql = db.createStatement()) {

            sql.execute("PRAGMA foreign_keys = ON");
            db.setAutoCommit(false);

            try {
                System.out.println("Available before Alex books:");
                for (var slot : repository.listAvailableSlots(db, 1)) {
                    System.out.println("  Slot " + slot.slotId() + " starts at " + slot.startTime());
                }
                if (!repository.bookSlot(db, 1, 1)) {
                    System.out.println("The demo needs slot 1 to be available.");
                    return;
                }
                System.out.println("Alex booked the 9:00 AM slot.");

                System.out.println("Available after Alex books:");
                for (var slot : repository.listAvailableSlots(db, 1)) {
                    System.out.println("  Slot " + slot.slotId() + " starts at " + slot.startTime());
                }

                var alexAppointments = repository.listMyAppointments(db, 1);
                var alexBooking = alexAppointments.stream()
                        .filter(appointment -> appointment.slotId() == 1)
                        .findFirst()
                        .orElseThrow(() -> new SQLException("Could not find Alex's booking."));

                int bookingId = alexBooking.bookingId();

                System.out.println("Alex's appointment: " + alexBooking.providerName()
                        + " at " + alexBooking.startTime());
                System.out.println("Jordan's appointment count before rebooking: "
                        + repository.listMyAppointments(db, 2).size());

                System.out.println("Jordan books the same slot: "
                        + repository.bookSlot(db, 2, 1));
                System.out.println("Jordan cancels Alex's booking: "
                        + repository.cancelBooking(db, 2, bookingId));
                System.out.println("Alex cancels his booking: "
                        + repository.cancelBooking(db, 1, bookingId));
                System.out.println("Jordan books the reopened slot: "
                        + repository.bookSlot(db, 2, 1));
            } finally {
                db.rollback();
            }
        }
    }
}