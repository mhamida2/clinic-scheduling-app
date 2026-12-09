package com.clinic;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.GridPane;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;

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

    private Button bookButton;
    private Button cancelButton;
    private Label bookingMessage;

    // Step 9: Appointment service
    private final AppointmentService appointmentService =
            new AppointmentService();

    @Override
    public void start(Stage primaryStage) {

        // Application header
        Label title = new Label("Clinic Scheduling App");

        title.setStyle("-fx-font-size: 28px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: white;");

        Label subtitle =
                new Label("View and manage appointments");

        subtitle.setStyle("-fx-font-size: 15px;"
                + "-fx-text-fill: white;");

        VBox header = new VBox(8);

        header.setPadding(new Insets(25));

        header.setStyle("-fx-background-color: #194b70;"
                + "-fx-background-radius: 10;");

        header.getChildren().addAll(title, subtitle);

        // Schedule section
        Label scheduleTitle =
                new Label("Appointment Schedule");

        scheduleTitle.setStyle("-fx-font-size: 22px;"
                + "-fx-font-weight: bold;");

        Label description =
                new Label("Find your next clinic appointment.");

        // Date filter
        Label dateLabel = new Label("Select Date:");

        datePicker = new DatePicker();
        datePicker.setPromptText("Choose date");

        // Doctor filter
        Label doctorLabel = new Label("Doctor:");

        doctorFilter = new ComboBox<String>();

        doctorFilter.getItems().addAll(
                "All Doctors",
                "Dr. Smith",
                "Dr. Ahmed",
                "Dr. Johnson"
        );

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

        showAllButton.setStyle(
                "-fx-background-color: #194b70;"
                        + "-fx-text-fill: white;"
                        + "-fx-font-weight: bold;"
        );

        HBox dateRow = new HBox(15);

        dateRow.setAlignment(Pos.CENTER_LEFT);

        dateRow.getChildren().addAll(
                dateLabel,
                datePicker,
                showAllButton
        );

        HBox filterRow = new HBox(15);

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

        table.getColumns().add(doctorColumn);
        table.getColumns().add(dateColumn);
        table.getColumns().add(timeColumn);
        table.getColumns().add(statusColumn);

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        table.setPrefHeight(200);

        table.setPlaceholder(
                new Label("No appointments found.")
        );

        // Temporary sample appointment data
        appointments = FXCollections.observableArrayList();

        appointments.add(new Appointment(
                "Dr. Smith", "12/03/2026",
                "9:00 AM", "Available"));

        appointments.add(new Appointment(
                "Dr. Ahmed", "12/03/2026",
                "10:00 AM", "Booked"));

        appointments.add(new Appointment(
                "Dr. Johnson", "12/03/2026",
                "11:00 AM", "Available"));

        appointments.add(new Appointment(
                "Dr. Smith", "12/04/2026",
                "1:00 PM", "Available"));

        table.setItems(appointments);

        // Appointment details section
        Label detailsTitle =
                new Label("Selected Appointment Details");

        detailsTitle.setStyle(
                "-fx-font-size: 20px;"
                        + "-fx-font-weight: bold;"
        );

        Label detailsDescription =
                new Label("Select an appointment from the table.");

        detailsDescription.setStyle(
                "-fx-text-fill: gray;"
        );

        doctorDetails = new Label("Not selected");
        dateDetails = new Label("Not selected");
        timeDetails = new Label("Not selected");
        statusDetails = new Label("Not selected");

        GridPane detailsGrid = new GridPane();

        detailsGrid.setHgap(25);
        detailsGrid.setVgap(12);

        detailsGrid.add(new Label("Doctor:"), 0, 0);
        detailsGrid.add(doctorDetails, 1, 0);

        detailsGrid.add(new Label("Date:"), 0, 1);
        detailsGrid.add(dateDetails, 1, 1);

        detailsGrid.add(new Label("Time:"), 0, 2);
        detailsGrid.add(timeDetails, 1, 2);

        detailsGrid.add(new Label("Status:"), 0, 3);
        detailsGrid.add(statusDetails, 1, 3);

        // Step 7: Book Appointment button
        bookButton = new Button("Book Appointment");

        bookButton.setStyle(
                "-fx-background-color: #194b70;"
                        + "-fx-text-fill: white;"
                        + "-fx-font-weight: bold;"
                        + "-fx-font-size: 14px;"
                        + "-fx-padding: 10 20 10 20;"
                        + "-fx-background-radius: 6;"
        );

        bookButton.setDisable(true);

        // Step 8: Cancel Appointment button
        cancelButton = new Button("Cancel Appointment");

        cancelButton.setStyle(
                "-fx-background-color: #b83232;"
                        + "-fx-text-fill: white;"
                        + "-fx-font-weight: bold;"
                        + "-fx-font-size: 14px;"
                        + "-fx-padding: 10 20 10 20;"
                        + "-fx-background-radius: 6;"
        );

        cancelButton.setDisable(true);

        bookingMessage = new Label("");

        bookingMessage.setWrapText(true);

        // Booking button event
        bookButton.setOnAction(new EventHandler<ActionEvent>() {

            @Override
            public void handle(ActionEvent event) {
                bookAppointment();
            }
        });

        // Cancellation button event
        cancelButton.setOnAction(new EventHandler<ActionEvent>() {

            @Override
            public void handle(ActionEvent event) {
                cancelAppointment();
            }
        });

        // Appointment buttons layout
        HBox buttonRow = new HBox(15);

        buttonRow.setAlignment(Pos.CENTER_LEFT);

        buttonRow.getChildren().addAll(
                bookButton,
                cancelButton
        );

        VBox detailsSection = new VBox(12);

        detailsSection.setPadding(new Insets(20));

        detailsSection.setStyle(
                "-fx-background-color: #f1f6fa;"
                        + "-fx-background-radius: 8;"
                        + "-fx-border-color: #d5dce3;"
                        + "-fx-border-radius: 8;"
        );

        detailsSection.getChildren().addAll(
                detailsTitle,
                detailsDescription,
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

                datePicker.setValue(null);
                doctorFilter.setValue("All Doctors");
                statusFilter.setValue("All Statuses");

                table.getSelectionModel().clearSelection();

                table.setItems(appointments);

                updateAppointmentDetails(null);

                bookingMessage.setText("");
            }
        });

        // Schedule layout
        VBox scheduleSection = new VBox(15);

        scheduleSection.setPadding(new Insets(25));

        scheduleSection.setStyle(
                "-fx-background-color: white;"
                        + "-fx-background-radius: 10;"
                        + "-fx-border-color: #d5dce3;"
                        + "-fx-border-radius: 10;"
        );

        scheduleSection.getChildren().addAll(
                scheduleTitle,
                description,
                dateRow,
                filterRow,
                table,
                detailsSection
        );

        // Footer
        Label footer =
                new Label("Clinic Scheduling System - Demo Mode");

        footer.setStyle(
                "-fx-font-size: 13px;"
                        + "-fx-text-fill: gray;"
        );

        HBox footerLayout = new HBox(footer);

        footerLayout.setAlignment(Pos.CENTER);

        // Main layout
        VBox layout = new VBox(20);

        layout.setPadding(new Insets(25));

        layout.setStyle(
                "-fx-background-color: #f1f6fa;"
        );

        layout.getChildren().addAll(
                header,
                scheduleSection,
                footerLayout
        );

        ScrollPane scrollPane = new ScrollPane(layout);

        scrollPane.setFitToWidth(true);

        Scene scene = new Scene(scrollPane, 850, 850);

        primaryStage.setTitle("Clinic Scheduling App");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Filter appointments
    private void filterAppointments() {

        ObservableList<Appointment> filteredAppointments =
                FXCollections.observableArrayList();

        LocalDate selectedDate = datePicker.getValue();

        String selectedDoctor = doctorFilter.getValue();
        String selectedStatus = statusFilter.getValue();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MM/dd/yyyy");

        for (Appointment appointment : appointments) {

            boolean dateMatches =
                    selectedDate == null
                            || appointment.getDate().equals(
                            selectedDate.format(formatter));

            boolean doctorMatches =
                    "All Doctors".equals(selectedDoctor)
                            || appointment.getDoctor().equals(selectedDoctor);

            boolean statusMatches =
                    "All Statuses".equals(selectedStatus)
                            || appointment.getStatus().equals(selectedStatus);

            if (dateMatches && doctorMatches && statusMatches) {

                filteredAppointments.add(appointment);
            }
        }

        table.getSelectionModel().clearSelection();

        table.setItems(filteredAppointments);

        updateAppointmentDetails(null);

        bookingMessage.setText("");
    }

    // Display selected appointment information
    private void updateAppointmentDetails(Appointment appointment) {

        if (appointment == null) {

            doctorDetails.setText("Not selected");
            dateDetails.setText("Not selected");
            timeDetails.setText("Not selected");
            statusDetails.setText("Not selected");

            statusDetails.setStyle("-fx-text-fill: gray;");

            bookButton.setDisable(true);
            cancelButton.setDisable(true);

        } else {

            doctorDetails.setText(appointment.getDoctor());
            dateDetails.setText(appointment.getDate());
            timeDetails.setText(appointment.getTime());
            statusDetails.setText(appointment.getStatus());

            if ("Available".equals(appointment.getStatus())) {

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

            // Step 9: Validate using AppointmentService
            bookButton.setDisable(
                    !appointmentService.canBook(appointment)
            );

            cancelButton.setDisable(
                    !appointmentService.canCancel(appointment)
            );
        }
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

        // Step 9: Validate booking through service
        if (!appointmentService.canBook(selectedAppointment)) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Appointment Unavailable",
                    "This appointment is not available."
            );

            return;
        }

        // Booking confirmation
        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Confirm Appointment");

        confirmation.setHeaderText(
                "Would you like to book this appointment?"
        );

        confirmation.setContentText(
                "Doctor: " + selectedAppointment.getDoctor()
                        + "\nDate: " + selectedAppointment.getDate()
                        + "\nTime: " + selectedAppointment.getTime()
        );

        Optional<ButtonType> result =
                confirmation.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            // Step 9: Process booking through service
            boolean bookingSuccessful =
                    appointmentService.bookAppointment(
                            selectedAppointment
                    );

            if (!bookingSuccessful) {

                showAlert(
                        Alert.AlertType.ERROR,
                        "Booking Failed",
                        "This appointment cannot be booked."
                );

                return;
            }

            refreshAppointmentTable(selectedAppointment);

            bookingMessage.setText(
                    "Appointment booked successfully! (Demo)"
            );

            bookingMessage.setStyle(
                    "-fx-text-fill: green;"
                            + "-fx-font-weight: bold;"
            );

            showAlert(
                    Alert.AlertType.INFORMATION,
                    "Booking Successful",
                    "Your demo appointment with "
                            + selectedAppointment.getDoctor()
                            + " has been booked successfully."
            );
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

        // Check appointment status
        if (!"Booked".equals(selectedAppointment.getStatus())) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Cancellation Unavailable",
                    "This appointment is not booked."
            );

            return;
        }

        // Step 9: Validate cancellation through service
        if (!appointmentService.canCancel(selectedAppointment)) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Cancellation Not Allowed",
                    "You can only cancel your own appointments."
            );

            return;
        }

        // Cancellation confirmation
        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Confirm Cancellation");

        confirmation.setHeaderText(
                "Are you sure you want to cancel this appointment?"
        );

        confirmation.setContentText(
                "Doctor: " + selectedAppointment.getDoctor()
                        + "\nDate: " + selectedAppointment.getDate()
                        + "\nTime: " + selectedAppointment.getTime()
        );

        Optional<ButtonType> result =
                confirmation.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            // Step 9: Process cancellation through service
            boolean cancellationSuccessful =
                    appointmentService.cancelAppointment(
                            selectedAppointment
                    );

            if (!cancellationSuccessful) {

                showAlert(
                        Alert.AlertType.ERROR,
                        "Cancellation Failed",
                        "This appointment cannot be canceled."
                );

                return;
            }

            refreshAppointmentTable(selectedAppointment);

            bookingMessage.setText(
                    "Appointment canceled successfully! (Demo)"
            );

            bookingMessage.setStyle(
                    "-fx-text-fill: green;"
                            + "-fx-font-weight: bold;"
            );

            showAlert(
                    Alert.AlertType.INFORMATION,
                    "Cancellation Successful",
                    "Your demo appointment with "
                            + selectedAppointment.getDoctor()
                            + " has been canceled successfully."
            );
        }
    }

    // Step 9: Refresh table after booking or cancellation
    private void refreshAppointmentTable(
            Appointment selectedAppointment) {

        filterAppointments();

        table.refresh();

        if (table.getItems().contains(selectedAppointment)) {

            table.getSelectionModel().select(
                    selectedAppointment
            );

            updateAppointmentDetails(selectedAppointment);

        } else {

            updateAppointmentDetails(null);
        }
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



