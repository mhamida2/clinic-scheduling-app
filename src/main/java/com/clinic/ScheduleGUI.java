package com.clinic;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.geometry.Insets;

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

        // Appointment schedule section
        Label scheduleTitle = new Label("Appointment Schedule");

        scheduleTitle.setStyle("-fx-font-size: 22px;"
                + "-fx-font-weight: bold;");

        Label description = new Label(
                "Find your next clinic appointment.");

        // Create appointment table
        TableView<Appointment> appointmentTable = new TableView<>();

        // Doctor column
        TableColumn<Appointment, String> doctorColumn =
                new TableColumn<>("Doctor");

        doctorColumn.setCellValueFactory(
                new PropertyValueFactory<>("doctor"));

        // Date column
        TableColumn<Appointment, String> dateColumn =
                new TableColumn<>("Date");

        dateColumn.setCellValueFactory(
                new PropertyValueFactory<>("date"));

        // Time column
        TableColumn<Appointment, String> timeColumn =
                new TableColumn<>("Time");

        timeColumn.setCellValueFactory(
                new PropertyValueFactory<>("time"));

        // Status column
        TableColumn<Appointment, String> statusColumn =
                new TableColumn<>("Status");

        statusColumn.setCellValueFactory(
                new PropertyValueFactory<>("status"));

        // Add columns to the table
        appointmentTable.getColumns().add(doctorColumn);
        appointmentTable.getColumns().add(dateColumn);
        appointmentTable.getColumns().add(timeColumn);
        appointmentTable.getColumns().add(statusColumn);

        appointmentTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        appointmentTable.setPrefHeight(220);

        // Temporary sample appointments
        appointmentTable.getItems().addAll(
                new Appointment("Dr. Smith", "12/03/2026",
                        "9:00 AM", "Available"),

                new Appointment("Dr. Ahmed", "12/03/2026",
                        "10:00 AM", "Booked"),

                new Appointment("Dr. Johnson", "12/03/2026",
                        "11:00 AM", "Available"),

                new Appointment("Dr. Smith", "12/04/2026",
                        "1:00 PM", "Available")
        );

        // Schedule container
        VBox scheduleBox = new VBox(15);

        scheduleBox.setPadding(new Insets(25));

        scheduleBox.setStyle("-fx-background-color: white;"
                + "-fx-background-radius: 10;"
                + "-fx-border-color: #d5dce3;"
                + "-fx-border-radius: 10;");

        scheduleBox.getChildren().addAll(
                scheduleTitle, description, appointmentTable);

        // Footer
        Label footer = new Label("Clinic Scheduling System");

        footer.setStyle("-fx-text-fill: gray;"
                + "-fx-font-size: 13px;");

        VBox footerBox = new VBox(footer);

        footerBox.setAlignment(Pos.CENTER);

        // Main application layout
        VBox layout = new VBox(20);

        layout.setPadding(new Insets(25));

        layout.setStyle("-fx-background-color: #f1f6fa;");

        layout.getChildren().addAll(
                header, scheduleBox, footerBox);

        Scene scene = new Scene(layout, 800, 550);

        primaryStage.setTitle("Clinic Scheduling App");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
