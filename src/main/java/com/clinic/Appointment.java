package com.clinic;

public class Appointment {

    private String doctor;
    private String date;
    private String time;
    private String status;

    public Appointment(String doctor, String date,
                       String time, String status) {

        this.doctor = doctor;
        this.date = date;
        this.time = time;
        this.status = status;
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

    // Day 7: Update appointment status
    public void setStatus(String status) {
        this.status = status;
    }
}
