package com.clinic;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;

public class ScheduleGUI extends Application {

    @Override
    public void start(Stage primaryStage) {

        Label title = new Label("Clinic Scheduling App");

        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold;");

        Label subtitle = new Label("Welcome to the Clinic Scheduling System");

        VBox layout = new VBox(15);

        layout.setAlignment(Pos.CENTER);

        layout.getChildren().addAll(title, subtitle);

        Scene scene = new Scene(layout, 800, 500);

        primaryStage.setTitle("Clinic Scheduling App");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
