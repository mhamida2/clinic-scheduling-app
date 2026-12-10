package com.clinic;

public class Appointment {

    private final Integer slotId;
    private final Integer bookingId;
    private final String doctor;
    private final String date;
    private final String time;
    private String status;

    public Appointment(String doctor, String date, String time, String status) {
        this(null, null, doctor, date, time, status);
    }

    public Appointment(Integer slotId, String doctor, String date,
                       String time, String status) {
        this(slotId, null, doctor, date, time, status);
    }

    public Appointment(Integer slotId, Integer bookingId, String doctor,
                       String date, String time, String status) {
        this.slotId = slotId;
        this.bookingId = bookingId;
        this.doctor = doctor;
        this.date = date;
        this.time = time;
        this.status = status;
    }

    public Integer getSlotId() {
        return slotId;
    }

    public Integer getBookingId() {
        return bookingId;
    }

    public String getDoctor() {
        return doctor;
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}