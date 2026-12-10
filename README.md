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

1. Open the repository in IntelliJ as a Maven project and select JDK 21 or newer (this matches `pom.xml`).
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
| `PROVIDERS` | `OK n` + n lines `providerId\|name\|specialty` |
| `SLOTS providerId` | `OK n` + n lines `slotId\|start\|end` |
| `MINE patientId` | `OK n` + n lines `bookingId\|slotId\|provider\|start\|end` |
| `BOOK patientId slotId` | `OK BOOKED` or `ERR SLOT_TAKEN` |
| `CANCEL patientId bookingId` | `OK CANCELLED` or `ERR NOT_FOUND` |
| `QUIT` | `OK BYE` |

To run it: start `ClinicServer` from the repository root, then run `TwoClientDemo`.

### December 9 — Providers list and full client/server check

Added a `PROVIDERS` request so the GUI can fill its doctor selector from the
database instead of hard-coded names. Then ran the server with Ali's
`ClinicClient` from a fresh checkout. Two clients stayed connected at once,
only one could book the same slot, the booking was still there after the
server restarted, and canceling made the slot available again.

## Run the app

1. Open the repository in IntelliJ as a Maven project with JDK 21 or newer.
2. Run `clinic.server.ClinicServer` first. Set the working directory to the
   repository root so it finds the `database` folder. The first run creates
   `database/clinic.db`, and later runs keep using it, so bookings survive restarts.
3. Start the GUI from the Maven panel: **Plugins → javafx → javafx:run**.
   Start a second copy the same way to act as a second patient.

---

## JavaFX Schedule GUI Development

# clinic-scheduling-app

Java clinic scheduling app with a graphical client, multithreaded server, and shared database for viewing, booking, and canceling appointments.

## Development Progress

### Step 1

**Developer:** Kassim Wasel

**Role:** JavaFX Schedule Screen

#### Completed Tasks

- Configured Maven and JavaFX dependencies.
- Created the Java project structure.
- Created the ScheduleGUI class.
- Implemented the main application window.
- Successfully launched the JavaFX application.

#### Screenshot

![Step 1 - Schedule GUI](screenshots/step1-schedule-gui.png)

---

### Step 2

**Developer:** Kassim Wasel

**Role:** JavaFX Schedule Screen

#### Completed Tasks

- Improved the application design.
- Created a styled application header.
- Added the appointment schedule section.
- Improved colors, spacing, and formatting.
- Added a placeholder for available appointments.
- Successfully tested the updated JavaFX interface.

#### Screenshot

![Step 2 - Schedule GUI](screenshots/step2-schedule-gui.png)

---

### Step 3

**Developer:** Kassim Wasel

**Role:** JavaFX Schedule Screen

#### Completed Tasks

- Created the Appointment class.
- Implemented a JavaFX TableView.
- Added Doctor, Date, Time, and Status columns.
- Added temporary sample appointment data.
- Enabled appointment row selection.
- Improved the appointment schedule layout.
- Successfully tested the appointment table.

#### Screenshot

![Step 3 - Schedule GUI](screenshots/step3-schedule-gui.png)

---

### Step 4

**Developer:** Kassim Wasel

**Role:** JavaFX Schedule Screen

#### Completed Tasks

- Added a JavaFX DatePicker.
- Implemented appointment filtering by selected date.
- Added a Show All button to reset the filter.
- Added a message when no appointments are found.
- Improved the appointment schedule interface.
- Successfully launched the updated application.

#### Screenshot

![Step 4 - Schedule GUI](screenshots/step4-schedule-gui.png)

---

### Step 5

**Developer:** Kassim Wasel

**Role:** JavaFX Schedule Screen

#### Completed Tasks

- Added a doctor selection dropdown menu.
- Added an appointment status dropdown menu.
- Implemented filtering by doctor, date, and status.
- Added combined appointment filtering.
- Updated the Show All button to reset all filters.
- Improved the appointment schedule interface.
- Successfully launched the updated JavaFX application.

#### Screenshot

![Step 5 - Schedule GUI](screenshots/step5-schedule-gui.png)

---

### Step 6

**Developer:** Kassim Wasel

**Role:** JavaFX Schedule Screen

#### Completed Tasks

- Added a selected appointment details section.
- Displayed the selected doctor's name, date, time, and status.
- Added a selection listener to update appointment details automatically.
- Added green status text for available appointments and red for booked appointments.
- Added scrolling to support the larger interface.
- Verified doctor filtering and appointment selection.
- Maintained the previous appointment filtering features.

#### Screenshot

![Step 6 - Schedule GUI](screenshots/step6-schedule-gui.png)

---

### Step 7

**Developer:** Kassim Wasel

**Role:** JavaFX Schedule Screen

#### Completed Tasks

- Added a Book Appointment button.
- Added a booking confirmation dialog.
- Implemented local appointment booking.
- Updated the appointment status from Available to Booked.
- Disabled the booking button when no appointment is selected.
- Disabled the booking button for booked appointments.
- Added a successful booking message.
- Updated the appointment table automatically after booking.
- Successfully tested the local booking feature.

#### Screenshots

**Booking Success Dialog**

![Step 7 - Booking Confirmation](screenshots/step7-booking-confirmation.png)

**Updated Appointment Schedule**

![Step 7 - Schedule GUI](screenshots/step7-schedule-gui.png)

#### Current Status

Appointment booking currently uses temporary local data. Server and database integration will be completed in later development steps.

## Step 8 - Appointment Cancellation

**Developer:** Kassim Wasel

**Role:** JavaFX Schedule Screen (GUI)

### Completed Features

- Added a Cancel Appointment button.
- Added a cancellation confirmation window.
- Added a cancellation success message.
- Changed canceled appointments back to Available.
- Updated the appointment table automatically.
- Added restrictions to prevent users from canceling other users' appointments.
- Tested booking and cancellation using local demo data.

### Screenshots

#### Cancellation Confirmation
![Cancellation Confirmation](screenshots/step8-cancellation-confirmation.png)

#### Cancellation Successful
![Cancellation Successful](screenshots/step8-cancellation-success.png)

#### Updated Schedule GUI
![Schedule GUI](screenshots/step8-schedule-gui.png)

## Step 9 - Appointment Service Integration

**Developer:** Kassim Wasel

**Role:** JavaFX Schedule Screen (GUI)

### Completed Features

- Created the AppointmentService class.
- Separated appointment management logic from the GUI.
- Connected appointment booking to AppointmentService.
- Connected appointment cancellation to AppointmentService.
- Added validation and error messages.
- Prevented duplicate appointment bookings in demo mode.
- Prevented users from canceling other users' demo appointments.
- Improved automatic appointment table refreshing.
- Prepared the GUI for future client/server integration.

### Testing

- Successfully launched the application.
- Tested appointment booking.
- Tested appointment cancellation.
- Tested booking and cancellation restrictions.
- Tested date filtering.
- Tested doctor filtering.
- Tested status filtering.

All tested features worked successfully using local demo data.

### Screenshots

#### Schedule GUI
![Schedule GUI](screenshots/step9-schedule-gui.png)

#### Appointment Booking
![Booking Test](screenshots/step9-booking-test.png)

#### Appointment Cancellation
![Cancellation Test](screenshots/step9-cancellation-test.png)

#### Booking Restrictions
![Booking Restrictions](screenshots/step9-booking-restriction.png)

#### Date Filtering
![Date Filter](screenshots/step9-date-filter.png)

#### Doctor Filtering
![Doctor Filter](screenshots/step9-doctor-filter.png)

### Current Status

The GUI is prepared for future client/server integration.
The application currently uses local demo data.
Live server and database integration are still pending.

## Step 10 - Final GUI Improvements

**Developer:** Kassim Wasel

**Role:** JavaFX Schedule Screen (GUI)

### Completed Features

- Added total appointment counter.
- Added available appointment counter.
- Added booked appointment counter.
- Added personal booking counter.
- Added My Appointments button.
- Added color-coded appointment statuses.
- Improved the GUI layout.
- Added automatic future appointment dates.
- Added automatic counter updates.
- Improved success and error messages.

### Testing

- Successfully launched the final GUI.
- Verified appointment counters.
- Tested appointment booking.
- Tested appointment cancellation.
- Tested My Appointments filtering.
- Verified automatic counter updates.

### Screenshots

#### Final Schedule GUI
![Schedule GUI](screenshots/step10-schedule-gui.png)

#### Empty My Appointments
![Empty Appointments](screenshots/step10-empty-appointments.png)

#### My Appointments
![My Appointments](screenshots/step10-my-appointments.png)

#### Cancellation Test
![Cancellation Test](screenshots/step10-cancellation-test.png)

### Current Status

Standalone GUI development is complete.
Booking and cancellation work using local demo data.
Live client/server and database integration are pending.
