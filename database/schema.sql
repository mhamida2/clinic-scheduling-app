PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS patients (
                                        patient_id INTEGER PRIMARY KEY,
                                        name TEXT NOT NULL,
                                        email TEXT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS providers (
                                         provider_id INTEGER PRIMARY KEY,
                                         name TEXT NOT NULL,
                                         specialty TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS time_slots (
                                          slot_id INTEGER PRIMARY KEY,
                                          provider_id INTEGER NOT NULL,
                                          start_time TEXT NOT NULL,
                                          end_time TEXT NOT NULL,
                                          FOREIGN KEY (provider_id) REFERENCES providers(provider_id),
    UNIQUE (provider_id, start_time),
    CHECK (end_time > start_time)
    );

CREATE TABLE IF NOT EXISTS bookings (
                                        booking_id INTEGER PRIMARY KEY,
                                        patient_id INTEGER NOT NULL,
                                        slot_id INTEGER NOT NULL UNIQUE,
                                        booked_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                        FOREIGN KEY (patient_id) REFERENCES patients(patient_id),
    FOREIGN KEY (slot_id) REFERENCES time_slots(slot_id)
    );