# Clinic Scheduling App

Java clinic scheduling app with a graphical client, multithreaded server, and shared SQLite database for viewing, booking, and canceling appointments.

## Database Development Progress

**Developer:** Mohamad Hamida  
**Role:** SQLite database and booking rules

### Step 1 — Design the SQLite database

I created four tables in `database/schema.sql` to store patients, providers, time slots, and bookings. Foreign keys connect each slot to a provider and each booking to a patient and a slot.

**Why:** A slot is a time the provider offers. A booking is a patient's reservation for that time. By storing them separately, the app can remove a booking and make the original slot available again.

![SQLite schema showing the time slots, bookings, and their constraints](docs/screenshots/step1-database-schema.png)

### Step 2 — Load sample data and query available slots

I used `database/seed.sql` to add two fictional patients, Dr. Taylor, and two appointment slots. I ran a query that returned the 9:00 AM and 9:30 AM openings.

**Why:** The sample data gives everyone on the team the same starting schedule so they can reproduce the demo.

![SQLite query showing Dr. Taylor's two available appointments](docs/screenshots/step2-availability.png)

### Step 3 — Read availability and patient appointments from Java

I wrote `listAvailableSlots` and `listMyAppointments` in `BookingRepository.java`. The availability query filters by provider ID and uses `NOT EXISTS` to skip booked slots. The appointments query filters by patient ID and returns the booking ID used for cancellation.

**Why:** The server can show a provider's current openings and look up the reservations for a specific patient.

![Java query that lists a provider's unbooked appointment slots](docs/screenshots/step3-availability-query.png)

### Step 4 — Enforce booking and cancellation rules

I wrote `bookSlot` and `cancelBooking`. SQLite enforces one booking per slot with a `UNIQUE` constraint on `bookings.slot_id`. When a slot is already booked, the insert skips it and `bookSlot` returns `false`. The cancel method deletes a reservation only when both the booking ID and patient ID match.

**Why:** Two clients can both see the same opening before either books it. SQLite enforces the rule when the reservation is saved.

![Java methods for booking a slot and canceling a patient's reservation](docs/screenshots/step4-booking-rules.png)

### Step 5 — Run the booking demo

I ran `BookingDemo` in IntelliJ. When Alex booked 9:00 AM, the slot disappeared from availability and appeared in his appointment list. Jordan's attempts to book the same slot and cancel Alex's reservation both failed. After Alex canceled, Jordan booked the reopened slot.

**Why:** The demo shows how all four database operations work together. It rolls back its changes at the end so the same scenario can be run again.

![IntelliJ output showing booking, duplicate rejection, cancellation, and rebooking](docs/screenshots/step5-booking-rules.png)

## Run the SQLite booking demo

1. Open the repository in IntelliJ as a Maven project and select JDK 17 or newer.
2. From the repository root, create the local SQLite database and load the sample data.

   ```bash
   sqlite3 -bail database/clinic.db < database/schema.sql
   sqlite3 -bail database/clinic.db < database/seed.sql
   ```

3. Run [`BookingDemo.java`](src/main/java/clinic/database/BookingDemo.java) from IntelliJ. Use the repository root as the working directory and make sure slot 1 is open before starting.

## Server Development Progress

**Developer:** Waseem  
**Role:** Multithreaded Java server

### Multithreaded server

Added `clinic.server.ClinicServer`. It listens on port 5000 and runs each
connected client on its own thread from a thread pool. Each thread has its
own SQLite connection and calls `BookingRepository` to list slots, list a
patient's appointments, book, and cancel. If `database/clinic.db` is missing,
the server creates it from `schema.sql` and `seed.sql`.

`TwoClientDemo` connects two clients at the same time. Both try to book slot 1
at the same moment, and exactly one gets the slot. Then one client disconnects
and the other keeps working.

```
Alex   BOOK slot 1 -> OK BOOKED
Jordan BOOK slot 1 -> ERR SLOT_TAKEN
Alex disconnects...
Jordan is still connected:
Jordan SLOTS 1 -> OK 2
```

**Protocol** (one request per line):

| Request | Response |
|---|---|
| `SLOTS providerId` | `OK n` + n lines `slotId\|start\|end` |
| `MINE patientId` | `OK n` + n lines `bookingId\|slotId\|provider\|start\|end` |
| `BOOK patientId slotId` | `OK BOOKED` or `ERR SLOT_TAKEN` |
| `CANCEL patientId bookingId` | `OK CANCELLED` or `ERR NOT_FOUND` |
| `QUIT` | `OK BYE` |

To run it: start `ClinicServer` from the repository root, then run `TwoClientDemo`.
