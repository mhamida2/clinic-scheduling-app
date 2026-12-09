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

