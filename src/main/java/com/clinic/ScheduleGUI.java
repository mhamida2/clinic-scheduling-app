package com.clinic;

import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.util.Callback;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class ScheduleGUI extends Application {

    private TableView<Appointment> table;
    private ObservableList<Appointment> appointments;

    private DatePicker datePicker;
    private ComboBox<String> doctorFilter;
    private ComboBox<String> statusFilter;

    private Label doctorDetails;
    private Label dateDetails;
    private Label timeDetails;
    private Label statusDetails;

    private Label totalCount;
    private Label availableCount;
    private Label myBookingCount;

    private Label bookingMessage;
    private Label resultsLabel;

    private Button bookButton;
    private Button cancelButton;
    private Button myAppointmentsButton;

    private boolean showMyAppointments = false;
    private ComboBox<String> patientSelector;
    private ScrollPane schedulePane;

    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 5001;

    private final AppointmentService appointmentService =
            new AppointmentService();

    private final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("MM/dd/yyyy");

    @Override
    public void start(Stage primaryStage) {

        // Application header
        Label title = new Label("Clinic Scheduling App");

        title.setStyle(
                "-fx-font-size: 28px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: white;"
        );

        Label subtitle =
                new Label("View and manage your appointments");

        subtitle.setStyle(
                "-fx-font-size: 14px;"
                        + "-fx-text-fill: white;"
        );

        VBox header = new VBox(5);

        header.setPadding(new Insets(18));

        header.setStyle(
                "-fx-background-color: #194b70;"
                        + "-fx-background-radius: 10;"
        );

        header.getChildren().addAll(title, subtitle);

        // Step 10: Appointment summary counters
        totalCount = new Label("0");
        availableCount = new Label("0");
        myBookingCount = new Label("0");

        VBox totalCard = createSummaryCard(
                "Visible Slots",
                totalCount,
                "#194b70"
        );

        VBox availableCard = createSummaryCard(
                "Available",
                availableCount,
                "#218838"
        );

        VBox myBookingCard = createSummaryCard(
                "My Bookings",
                myBookingCount,
                "#7253a2"
        );

        HBox summaryRow = new HBox(12);

        summaryRow.getChildren().addAll(
                totalCard,
                availableCard,
                myBookingCard
        );

        HBox.setHgrow(totalCard, Priority.ALWAYS);
        HBox.setHgrow(availableCard, Priority.ALWAYS);
        HBox.setHgrow(myBookingCard, Priority.ALWAYS);

        // Schedule section
        Label scheduleTitle =
                new Label("Appointment Schedule");

        scheduleTitle.setStyle(
                "-fx-font-size: 21px;"
                        + "-fx-font-weight: bold;"
        );

        Label description =
                new Label("Find your next clinic appointment.");

        description.setStyle("-fx-text-fill: #555555;");

        // Date filter
        Label dateLabel = new Label("Select Date:");

        datePicker = new DatePicker();
        datePicker.setPromptText("Choose date");
        datePicker.setEditable(false);

        // Doctor filter
        Label doctorLabel = new Label("Doctor:");

        doctorFilter = new ComboBox<String>();

        doctorFilter.getItems().add("All Doctors");

        doctorFilter.setValue("All Doctors");

        // Status filter
        Label statusLabel = new Label("Status:");

        statusFilter = new ComboBox<String>();

        statusFilter.getItems().addAll(
                "All Statuses",
                "Available",
                "Booked"
        );

        statusFilter.setValue("All Statuses");

        // Show All button
        Button showAllButton = new Button("Show All");

        styleButton(showAllButton, "#194b70");

        // Step 10: My Appointments button
        myAppointmentsButton =
                new Button("My Appointments");

        styleButton(myAppointmentsButton, "#7253a2");

        HBox dateRow = new HBox(12);

        dateRow.setAlignment(Pos.CENTER_LEFT);

        dateRow.getChildren().addAll(
                dateLabel,
                datePicker,
                showAllButton,
                myAppointmentsButton
        );

        patientSelector = new ComboBox<>();
        patientSelector.getItems().addAll("Alex Smith", "Jordan Lee");
        patientSelector.getSelectionModel().selectFirst();
        patientSelector.setOnAction(event -> refreshSchedule(null, false));

        Button refresh = new Button("Refresh Schedule");
        styleButton(refresh, "#194b70");
        refresh.setOnAction(event -> refreshSchedule(null, false));
        HBox connectionRow = new HBox(12, new Label("Demo Patient"), patientSelector, refresh);
        connectionRow.setAlignment(Pos.CENTER_LEFT);

        HBox filterRow = new HBox(12);

        filterRow.setAlignment(Pos.CENTER_LEFT);

        filterRow.getChildren().addAll(
                doctorLabel,
                doctorFilter,
                statusLabel,
                statusFilter
        );

        // Appointment table
        table = new TableView<Appointment>();

        TableColumn<Appointment, String> doctorColumn =
                new TableColumn<Appointment, String>("Doctor");

        doctorColumn.setCellValueFactory(
                new PropertyValueFactory<Appointment, String>("doctor")
        );

        TableColumn<Appointment, String> dateColumn =
                new TableColumn<Appointment, String>("Date");

        dateColumn.setCellValueFactory(
                new PropertyValueFactory<Appointment, String>("date")
        );

        TableColumn<Appointment, String> timeColumn =
                new TableColumn<Appointment, String>("Time");

        timeColumn.setCellValueFactory(
                new PropertyValueFactory<Appointment, String>("time")
        );

        TableColumn<Appointment, String> statusColumn =
                new TableColumn<Appointment, String>("Status");

        statusColumn.setCellValueFactory(
                new PropertyValueFactory<Appointment, String>("status")
        );

        // Step 10: Color-coded appointment statuses
        statusColumn.setCellFactory(
                new Callback<
                        TableColumn<Appointment, String>,
                        TableCell<Appointment, String>>() {

                    @Override
                    public TableCell<Appointment, String> call(
                            TableColumn<Appointment, String> column) {

                        return new TableCell<Appointment, String>() {

                            @Override
                            protected void updateItem(
                                    String status,
                                    boolean empty) {

                                super.updateItem(status, empty);

                                if (empty || status == null) {

                                    setText(null);
                                    setStyle("");

                                } else {

                                    setText(status);

                                    if ("Available".equals(status)) {

                                        setStyle(
                                                "-fx-text-fill: #218838;"
                                                        + "-fx-font-weight: bold;"
                                        );

                                    } else {

                                        setStyle(
                                                "-fx-text-fill: #b83232;"
                                                        + "-fx-font-weight: bold;"
                                        );
                                    }
                                }
                            }
                        };
                    }
                }
        );

        table.getColumns().add(doctorColumn);
        table.getColumns().add(dateColumn);
        table.getColumns().add(timeColumn);
        table.getColumns().add(statusColumn);

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        table.setPrefHeight(165);

        table.setPlaceholder(
                new Label("No appointments found.")
        );

        appointments = FXCollections.observableArrayList();

        table.setItems(appointments);

        resultsLabel = new Label("");

        resultsLabel.setStyle(
                "-fx-text-fill: #555555;"
                        + "-fx-font-size: 12px;"
        );

        // Appointment details section
        Label detailsTitle =
                new Label("Selected Appointment Details");

        detailsTitle.setStyle(
                "-fx-font-size: 19px;"
                        + "-fx-font-weight: bold;"
        );

        doctorDetails = new Label("Not selected");
        dateDetails = new Label("Not selected");
        timeDetails = new Label("Not selected");
        statusDetails = new Label("Not selected");

        GridPane detailsGrid = new GridPane();

        detailsGrid.setHgap(20);
        detailsGrid.setVgap(10);

        detailsGrid.add(new Label("Doctor:"), 0, 0);
        detailsGrid.add(doctorDetails, 1, 0);

        detailsGrid.add(new Label("Date:"), 2, 0);
        detailsGrid.add(dateDetails, 3, 0);

        detailsGrid.add(new Label("Time:"), 0, 1);
        detailsGrid.add(timeDetails, 1, 1);

        detailsGrid.add(new Label("Status:"), 2, 1);
        detailsGrid.add(statusDetails, 3, 1);

        // Appointment buttons
        bookButton = new Button("Book Appointment");

        styleButton(bookButton, "#194b70");

        bookButton.setDisable(true);

        cancelButton = new Button("Cancel Appointment");

        styleButton(cancelButton, "#b83232");

        cancelButton.setDisable(true);

        bookingMessage = new Label("");

        bookingMessage.setWrapText(true);

        // Booking event
        bookButton.setOnAction(new EventHandler<ActionEvent>() {

            @Override
            public void handle(ActionEvent event) {

                bookAppointment();
            }
        });

        // Cancellation event
        cancelButton.setOnAction(new EventHandler<ActionEvent>() {

            @Override
            public void handle(ActionEvent event) {

                cancelAppointment();
            }
        });

        HBox buttonRow = new HBox(12);

        buttonRow.setAlignment(Pos.CENTER_LEFT);

        buttonRow.getChildren().addAll(
                bookButton,
                cancelButton
        );

        VBox detailsSection = new VBox(12);

        detailsSection.setPadding(new Insets(16));

        detailsSection.setStyle(
                "-fx-background-color: #f1f6fa;"
                        + "-fx-background-radius: 8;"
                        + "-fx-border-color: #d5dce3;"
                        + "-fx-border-radius: 8;"
        );

        detailsSection.getChildren().addAll(
                detailsTitle,
                detailsGrid,
                buttonRow,
                bookingMessage
        );

        // Appointment selection listener
        table.getSelectionModel()
                .selectedItemProperty()
                .addListener(new ChangeListener<Appointment>() {

                    @Override
                    public void changed(
                            ObservableValue<? extends Appointment> observable,
                            Appointment oldValue,
                            Appointment newValue) {

                        bookingMessage.setText("");

                        updateAppointmentDetails(newValue);
                    }
                });

        // Date filter event
        datePicker.setOnAction(new EventHandler<ActionEvent>() {

            @Override
            public void handle(ActionEvent event) {

                filterAppointments();
            }
        });

        // Doctor filter event
        doctorFilter.setOnAction(new EventHandler<ActionEvent>() {

            @Override
            public void handle(ActionEvent event) {

                filterAppointments();
            }
        });

        // Status filter event
        statusFilter.setOnAction(new EventHandler<ActionEvent>() {

            @Override
            public void handle(ActionEvent event) {

                filterAppointments();
            }
        });

        // Reset all filters
        showAllButton.setOnAction(new EventHandler<ActionEvent>() {

            @Override
            public void handle(ActionEvent event) {

                showMyAppointments = false;

                styleButton(
                        myAppointmentsButton,
                        "#7253a2"
                );

                myAppointmentsButton.setText(
                        "My Appointments"
                );

                datePicker.setValue(null);
                doctorFilter.setValue("All Doctors");
                statusFilter.setValue("All Statuses");

                filterAppointments();
            }
        });

        // Step 10: Display personal appointments
        myAppointmentsButton.setOnAction(
                new EventHandler<ActionEvent>() {

                    @Override
                    public void handle(ActionEvent event) {

                        showMyAppointments =
                                !showMyAppointments;

                        if (showMyAppointments) {

                            myAppointmentsButton.setText(
                                    "Showing My Appointments"
                            );

                            styleButton(
                                    myAppointmentsButton,
                                    "#218838"
                            );

                            datePicker.setValue(null);

                            doctorFilter.setValue(
                                    "All Doctors"
                            );

                            statusFilter.setValue(
                                    "All Statuses"
                            );

                        } else {

                            myAppointmentsButton.setText(
                                    "My Appointments"
                            );

                            styleButton(
                                    myAppointmentsButton,
                                    "#7253a2"
                            );
                        }

                        filterAppointments();
                    }
                }
        );

        // Schedule layout
        VBox scheduleSection = new VBox(12);

        scheduleSection.setPadding(new Insets(18));

        scheduleSection.setStyle(
                "-fx-background-color: white;"
                        + "-fx-background-radius: 10;"
                        + "-fx-border-color: #d5dce3;"
                        + "-fx-border-radius: 10;"
        );

        scheduleSection.getChildren().addAll(
                scheduleTitle,
                description,
                connectionRow,
                dateRow,
                filterRow,
                table,
                resultsLabel,
                detailsSection
        );

        // Footer
        Label footer = new Label(
                "Clinic Scheduling System | Shared Schedule"
        );

        footer.setStyle(
                "-fx-font-size: 12px;"
                        + "-fx-text-fill: gray;"
        );

        HBox footerLayout = new HBox(footer);

        footerLayout.setAlignment(Pos.CENTER);

        // Main layout
        VBox layout = new VBox(14);

        layout.setPadding(new Insets(18));

        layout.setStyle(
                "-fx-background-color: #f1f6fa;"
        );

        layout.getChildren().addAll(
                header,
                summaryRow,
                scheduleSection,
                footerLayout
        );

        ScrollPane scrollPane = new ScrollPane(layout);
        schedulePane = scrollPane;

        scrollPane.setFitToWidth(true);

        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        updateSummary();

        filterAppointments();

        Scene scene = new Scene(scrollPane, 900, 760);

        primaryStage.setTitle("Clinic Scheduling App");

        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);

        primaryStage.setScene(scene);

        primaryStage.show();
        refreshSchedule(null, false);
    }

    // Create a summary card
    private VBox createSummaryCard(
            String title,
            Label count,
            String color) {

        Label titleLabel = new Label(title);

        titleLabel.setStyle(
                "-fx-font-size: 12px;"
                        + "-fx-text-fill: #555555;"
                        + "-fx-font-weight: bold;"
        );

        count.setStyle(
                "-fx-font-size: 27px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: " + color + ";"
        );

        VBox card = new VBox(5);

        card.setPadding(new Insets(14));

        card.setAlignment(Pos.CENTER);

        card.setMaxWidth(Double.MAX_VALUE);

        card.setStyle(
                "-fx-background-color: white;"
                        + "-fx-background-radius: 8;"
                        + "-fx-border-color: #d5dce3;"
                        + "-fx-border-radius: 8;"
        );

        card.getChildren().addAll(
                titleLabel,
                count
        );

        return card;
    }

    // Apply consistent button styling
    private void styleButton(
            Button button,
            String color) {

        button.setStyle(
                "-fx-background-color: " + color + ";"
                        + "-fx-text-fill: white;"
                        + "-fx-font-weight: bold;"
                        + "-fx-font-size: 12px;"
                        + "-fx-padding: 8 14 8 14;"
                        + "-fx-background-radius: 6;"
        );
    }

    private void refreshSchedule(Appointment selection, boolean cancel) {
        int patientId = patientSelector.getSelectionModel().getSelectedIndex() + 1;
        Task<RefreshResult> task = new Task<>() {
            @Override
            protected RefreshResult call() {
                String message = null;
                boolean actionSucceeded = false;
                if (selection != null) {
                    try {
                        if (cancel) {
                            message = appointmentService.cancelAppointment(
                                    SERVER_HOST, SERVER_PORT, patientId, selection.getBookingId());
                            actionSucceeded = "Appointment canceled.".equals(message);
                        } else {
                            message = appointmentService.bookAppointment(
                                    SERVER_HOST, SERVER_PORT, patientId, selection.getSlotId());
                            actionSucceeded = "Appointment booked!".equals(message);
                        }
                    } catch (IOException e) {
                        message = "Request failed: " + e.getMessage();
                    }
                }

                try {
                    var providers = appointmentService.loadProviders(SERVER_HOST, SERVER_PORT);
                    var rows = appointmentService.loadAvailableAppointments(SERVER_HOST, SERVER_PORT, providers);
                    rows.addAll(appointmentService.loadMyAppointments(SERVER_HOST, SERVER_PORT, patientId));
                    var doctors = providers.stream().map(AppointmentService.Provider::name).distinct().toList();
                    return new RefreshResult(new Schedule(doctors, rows), message, actionSucceeded, null);
                } catch (IOException | RuntimeException e) {
                    return new RefreshResult(null, message, actionSucceeded, "Could not load the schedule: " + e.getMessage()
                            + " Check that ClinicServer is running on port " + SERVER_PORT + ", then click Refresh Schedule.");
                }
            }
        };

        schedulePane.setDisable(true);
        bookingMessage.setStyle("");
        bookingMessage.setText("Contacting clinic server...");
        task.setOnSucceeded(event -> {
            RefreshResult result = task.getValue();
            applySchedule(result.schedule());
            schedulePane.setDisable(false);
            if (result.loadError() != null) {
                showErrorMessage(result.message() == null ? result.loadError()
                        : result.message() + " " + result.loadError());
            } else if (result.message() != null && !result.actionSucceeded()) {
                showErrorMessage(result.message());
            } else if (result.message() != null) {
                showSuccessMessage(result.message());
            }
        });
        task.setOnFailed(event -> {
            applySchedule(null);
            schedulePane.setDisable(false);
            showErrorMessage("Could not contact the clinic server. Try Refresh Schedule.");
        });

        Thread worker = new Thread(task, "clinic-schedule-request");
        worker.setDaemon(true);
        worker.start();
    }

    private void applySchedule(Schedule schedule) {
        String currentDoctor = doctorFilter.getValue();
        appointments.clear();
        doctorFilter.getItems().setAll("All Doctors");
        if (schedule != null) {
            appointments.setAll(schedule.appointments());
            doctorFilter.getItems().addAll(schedule.doctors());
        }
        doctorFilter.setValue(doctorFilter.getItems().contains(currentDoctor) ? currentDoctor : "All Doctors");
        updateSummary();
        filterAppointments();
    }

    private record Schedule(java.util.List<String> doctors, java.util.List<Appointment> appointments) {}

    private record RefreshResult(Schedule schedule, String message, boolean actionSucceeded, String loadError) {}

    // Update appointment summary counters
    private void updateSummary() {

        int available = 0;
        int booked = 0;

        for (Appointment appointment : appointments) {

            if ("Available".equals(
                    appointment.getStatus())) {

                available++;

            } else if ("Booked".equals(
                    appointment.getStatus())) {

                booked++;
            }
        }

        totalCount.setText(
                String.valueOf(appointments.size())
        );

        availableCount.setText(
                String.valueOf(available)
        );

        myBookingCount.setText(String.valueOf(booked));
    }

    // Filter appointments
    private void filterAppointments() {

        ObservableList<Appointment> filteredAppointments =
                FXCollections.observableArrayList();

        LocalDate selectedDate = datePicker.getValue();

        String selectedDoctor = doctorFilter.getValue();

        String selectedStatus = statusFilter.getValue();

        for (Appointment appointment : appointments) {

            boolean dateMatches =
                    selectedDate == null
                            || appointment.getDate().equals(
                            selectedDate.format(formatter));

            boolean doctorMatches =
                    "All Doctors".equals(selectedDoctor)
                            || appointment.getDoctor().equals(
                            selectedDoctor);

            boolean statusMatches =
                    "All Statuses".equals(selectedStatus)
                            || appointment.getStatus().equals(
                            selectedStatus);

            boolean ownershipMatches =
                    !showMyAppointments
                            || appointmentService.canCancel(
                            appointment);

            if (dateMatches
                    && doctorMatches
                    && statusMatches
                    && ownershipMatches) {

                filteredAppointments.add(appointment);
            }
        }

        table.getSelectionModel().clearSelection();

        table.setItems(filteredAppointments);

        updateAppointmentDetails(null);

        bookingMessage.setText("");

        resultsLabel.setText(
                "Showing "
                        + filteredAppointments.size()
                        + " of "
                        + appointments.size()
                        + " appointments"
        );

        if (showMyAppointments) {

            table.setPlaceholder(
                    new Label(
                            "No personal appointments match the filters."
                    )
            );

        } else {

            table.setPlaceholder(
                    new Label("No appointments found.")
            );
        }

        updateSummary();
    }

    // Display selected appointment information
    private void updateAppointmentDetails(
            Appointment appointment) {

        if (appointment == null) {

            doctorDetails.setText("Not selected");
            dateDetails.setText("Not selected");
            timeDetails.setText("Not selected");
            statusDetails.setText("Not selected");

            statusDetails.setStyle(
                    "-fx-text-fill: gray;"
            );

            bookButton.setDisable(true);

            cancelButton.setDisable(true);

            return;
        }

        doctorDetails.setText(
                appointment.getDoctor()
        );

        dateDetails.setText(
                appointment.getDate()
        );

        timeDetails.setText(
                appointment.getTime()
        );

        statusDetails.setText(
                appointment.getStatus()
        );

        if ("Available".equals(
                appointment.getStatus())) {

            statusDetails.setStyle(
                    "-fx-text-fill: green;"
                            + "-fx-font-weight: bold;"
            );

        } else {

            statusDetails.setStyle(
                    "-fx-text-fill: red;"
                            + "-fx-font-weight: bold;"
            );
        }

        bookButton.setDisable(
                !appointmentService.canBook(appointment)
        );

        cancelButton.setDisable(
                !appointmentService.canCancel(appointment)
        );
    }

    // Book selected appointment
    private void bookAppointment() {

        Appointment selectedAppointment =
                table.getSelectionModel().getSelectedItem();

        if (selectedAppointment == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "No Appointment Selected",
                    "Please select an appointment first."
            );

            return;
        }

        if (!appointmentService.canBook(
                selectedAppointment)) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Appointment Unavailable",
                    "This appointment is not available."
            );

            return;
        }

        Alert confirmation =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Confirm Appointment");

        confirmation.setHeaderText(
                "Would you like to book this appointment?"
        );

        confirmation.setContentText(
                getAppointmentInformation(
                        selectedAppointment
                )
        );

        Optional<ButtonType> result =
                confirmation.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            refreshSchedule(selectedAppointment, false);
        }
    }

    // Cancel selected appointment
    private void cancelAppointment() {

        Appointment selectedAppointment =
                table.getSelectionModel().getSelectedItem();

        if (selectedAppointment == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "No Appointment Selected",
                    "Please select an appointment first."
            );

            return;
        }

        if (!appointmentService.canCancel(
                selectedAppointment)) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Cancellation Not Allowed",
                    "You can only cancel your own appointments."
            );

            return;
        }

        Alert confirmation =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle(
                "Confirm Cancellation"
        );

        confirmation.setHeaderText(
                "Are you sure you want to cancel this appointment?"
        );

        confirmation.setContentText(
                getAppointmentInformation(
                        selectedAppointment
                )
        );

        Optional<ButtonType> result =
                confirmation.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            refreshSchedule(selectedAppointment, true);
        }
    }

    // Return appointment information
    private String getAppointmentInformation(
            Appointment appointment) {

        return "Doctor: " + appointment.getDoctor()
                + "\nDate: " + appointment.getDate()
                + "\nTime: " + appointment.getTime();
    }

    // Display success message
    private void showSuccessMessage(String message) {

        bookingMessage.setText(message);

        bookingMessage.setStyle(
                "-fx-text-fill: #218838;"
                        + "-fx-font-weight: bold;"
        );
    }

    // Display error message
    private void showErrorMessage(String message) {

        bookingMessage.setText(message);

        bookingMessage.setStyle(
                "-fx-text-fill: #b83232;"
                        + "-fx-font-weight: bold;"
        );
    }

    // Display alert messages
    private void showAlert(
            Alert.AlertType alertType,
            String title,
            String message) {

        Alert alert = new Alert(alertType);

        alert.setTitle(title);

        alert.setHeaderText(null);

        alert.setContentText(message);

        alert.showAndWait();
    }

    public static void main(String[] args) {

        launch(args);
    }
}
