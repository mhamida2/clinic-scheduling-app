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