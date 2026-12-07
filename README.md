# clinic-scheduling-app
Java clinic scheduling app with a graphical client, multithreaded server, and shared database for viewing, booking, and canceling appointments.


### November 30 — First available appointments

Created the clinic database and loaded sample data. The availability query shows two openings with Dr. Taylor on December 10 at 9:00 AM and 9:30 AM.

![Query showing Dr. Taylor’s two available appointments](docs/screenshots/day-01-availability.png)

### December 1 — Java booking and cancellation rules

Ran `BookingDemo` in IntelliJ against SQLite. Alex’s reservation disappeared
from the available schedule and appeared in his appointment list. Jordan
could book the same slot only after Alex canceled it.

![Booking and cancellation demo output](docs/screenshots/dec-01-booking-rules.png)

### December 2 - Run the SQLite booking demo

1. Open the repository in IntelliJ as a Maven project and select JDK 17 or newer.
2. From the repository root, create the local SQLite database and load the sample data:

   ```bash
   sqlite3 -bail database/clinic.db < database/schema.sql
   sqlite3 -bail database/clinic.db < database/seed.sql
   ```

3. Open [`BookingDemo.java`](src/main/java/clinic/database/BookingDemo.java) and click the green Run button beside `main`. Use the repository root as the working directory.

With the sample data and slot 1 open, Alex’s booking removes the 9:00 AM slot from the available schedule. Jordan can book that slot only after Alex cancels. The demo rolls back its changes at the end so you can run it again.

### December 6 — Multithreaded server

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
