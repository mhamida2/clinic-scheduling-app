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