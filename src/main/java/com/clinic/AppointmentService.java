package com.clinic;

import java.util.ArrayList;

public class AppointmentService {

    private final ArrayList<Appointment> myBookings =
            new ArrayList<Appointment>();

    // Check if an appointment can be booked
    public boolean canBook(Appointment appointment) {

        return appointment != null
                && "Available".equals(appointment.getStatus());
    }

    // Book an appointment
    public boolean bookAppointment(Appointment appointment) {

        if (!canBook(appointment)) {
            return false;
        }

        appointment.setStatus("Booked");
        myBookings.add(appointment);

        return true;
    }

    // Check if an appointment can be canceled
    public boolean canCancel(Appointment appointment) {

        return appointment != null
                && "Booked".equals(appointment.getStatus())
                && myBookings.contains(appointment);
    }

    // Cancel an appointment
    public boolean cancelAppointment(Appointment appointment) {

        if (!canCancel(appointment)) {
            return false;
        }

        appointment.setStatus("Available");
        myBookings.remove(appointment);

        return true;
    }

    // Get the number of personal bookings
    public int getBookingCount() {

        return myBookings.size();
    }
}