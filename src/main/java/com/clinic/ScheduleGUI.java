package com.clinic;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ScheduleGUI extends Application {

    @Override
    public void start(Stage primaryStage) {

        // Application header
        Label title = new Label("Clinic Scheduling App");

        title.setStyle("-fx-font-size: 28px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: white;");

        Label subtitle = new Label("View available appointments");

        subtitle.setStyle("-fx-font-size: 15px;"
                + "-fx-text-fill: white;");

        VBox header = new VBox(8);

        header.setPadding(new Insets(25));
        header.setStyle("-fx-background-color: #194b70;"
                + "-fx-background-radius: 10;");

        header.getChildren().addAll(title, subtitle);

        // Appointment section
        Label scheduleTitle = new Label("Appointment Schedule");

        scheduleTitle.setStyle("-fx-font-size: 22px;"
                + "-fx-font-weight: bold;");

        Label description = new Label(
                "Find your next clinic appointment.");

        // Date selection
        Label dateLabel = new Label("Select Date:");

        DatePicker datePicker = new DatePicker();

        datePicker.setPromptText("Choose a date");
        datePicker.setEditable(false);

        Button showAllButton = new Button("Show All");

        showAllButton.setStyle("-fx-background-color: #194b70;"
                + "-fx-text-fill: white;"
                + "-fx-font-weight: bold;"
                + "-fx-cursor: hand;");

        HBox filterBar = new HBox(15);

        filterBar.setAlignment(Pos.CENTER_LEFT);

        filterBar.getChildren().addAll(
                dateLabel, datePicker, showAllButton);

        // Appointment table
        TableView<Appointment> table = new TableView<>();

        TableColumn<Appointment, String> doctorColumn =
                new TableColumn<>("Doctor");

        doctorColumn.setCellValueFactory(
                new PropertyValueFactory<>("doctor"));

        TableColumn<Appointment, String> dateColumn =
                new TableColumn<>("Date");

        dateColumn.setCellValueFactory(
                new PropertyValueFactory<>("date"));

        TableColumn<Appointment, String> timeColumn =
                new TableColumn<>("Time");

        timeColumn.setCellValueFactory(
                new PropertyValueFactory<>("time"));

        TableColumn<Appointment, String> statusColumn =
                new TableColumn<>("Status");

        statusColumn.setCellValueFactory(
                new PropertyValueFactory<>("status"));

        table.getColumns().addAll(
                doctorColumn,
                dateColumn,
                timeColumn,
                statusColumn);

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        table.setPrefHeight(230);

        table.setPlaceholder(
                new Label("No appointments found for this date."));

        // Temporary sample appointment data
        ObservableList<Appointment> appointments =
                FXCollections.observableArrayList(

                        new Appointment("Dr. Smith",
                                "12/03/2026",
                                "9:00 AM",
                                "Available"),

                        new Appointment("Dr. Ahmed",
                                "12/03/2026",
                                "10:00 AM",
                                "Booked"),

                        new Appointment("Dr. Johnson",
                                "12/03/2026",
                                "11:00 AM",
                                "Available"),

                        new Appointment("Dr. Smith",
                                "12/04/2026",
                                "1:00 PM",
                                "Available")
                );

        // Filtered appointment list
        FilteredList<Appointment> filteredAppointments =
                new FilteredList<>(appointments);

        table.setItems(filteredAppointments);

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MM/dd/yyyy");

        // Filter appointments by selected date
        datePicker.setOnAction(new EventHandler<ActionEvent>() {

            @Override
            public void handle(ActionEvent event) {

                LocalDate selectedDate = datePicker.getValue();

                if (selectedDate == null) {

                    filteredAppointments.setPredicate(null);

                } else {

                    String formattedDate =
                            selectedDate.format(formatter);

                    filteredAppointments.setPredicate(
                            new java.util.function.Predicate<Appointment>() {

                                @Override
                                public boolean test(Appointment appointment) {

                                    return appointment.getDate()
                                            .equals(formattedDate);
                                }
                            });
                }
            }
        });

        // Show all appointments
        showAllButton.setOnAction(new EventHandler<ActionEvent>() {

            @Override
            public void handle(ActionEvent event) {

                datePicker.setValue(null);

                filteredAppointments.setPredicate(null);
            }
        });

        // Schedule layout
        VBox scheduleSection = new VBox(15);

        scheduleSection.setPadding(new Insets(25));

        scheduleSection.setStyle(
                "-fx-background-color: white;"
                        + "-fx-background-radius: 10;"
                        + "-fx-border-color: #d5dde5;"
                        + "-fx-border-radius: 10;");

        scheduleSection.getChildren().addAll(
                scheduleTitle,
                description,
                filterBar,
                table);

        // Footer
        Label footer = new Label("Clinic Scheduling System");

        footer.setStyle("-fx-text-fill: gray;"
                + "-fx-font-size: 13px;");

        HBox footerBox = new HBox(footer);

        footerBox.setAlignment(Pos.CENTER);

        // Main layout
        VBox layout = new VBox(20);

        layout.setPadding(new Insets(25));

        layout.setStyle("-fx-background-color: #f1f6fa;");

        layout.getChildren().addAll(
                header,
                scheduleSection,
                footerBox);

        Scene scene = new Scene(layout, 800, 600);

        primaryStage.setTitle("Clinic Scheduling App");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
