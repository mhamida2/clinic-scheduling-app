package com.clinic;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.Label;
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

        // Appointment section
        Label scheduleTitle = new Label("Appointment Schedule");

        scheduleTitle.setStyle("-fx-font-size: 22px;"
                + "-fx-font-weight: bold;");

        Label description = new Label(
                "Find your next clinic appointment.");

        Label placeholder = new Label(
                "Available appointments will appear here.");

        placeholder.setStyle("-fx-font-size: 16px;"
                + "-fx-text-fill: gray;");

        VBox appointmentArea = new VBox(25);

        appointmentArea.setPadding(new Insets(25));
        appointmentArea.setMinHeight(230);

        appointmentArea.setStyle("-fx-background-color: white;"
                + "-fx-background-radius: 10;"
                + "-fx-border-color: #dce1e7;"
                + "-fx-border-radius: 10;");

        appointmentArea.getChildren().addAll(
                scheduleTitle, description, placeholder);

        // Footer
        Label footer = new Label("Clinic Scheduling System");

        footer.setStyle("-fx-text-fill: gray;");

        VBox footerArea = new VBox(footer);
        footerArea.setAlignment(Pos.CENTER);

        // Main layout
        VBox layout = new VBox(20);

        layout.setPadding(new Insets(25));
        layout.setStyle("-fx-background-color: #f4f7fb;");

        layout.getChildren().addAll(
                header, appointmentArea, footerArea);

        Scene scene = new Scene(layout, 800, 500);

        primaryStage.setTitle("Clinic Scheduling App");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
