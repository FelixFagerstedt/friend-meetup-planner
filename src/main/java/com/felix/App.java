package com.felix;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Entry point of the desktop app.
 *
 * <p>For now it only opens a placeholder window, so you can check that JavaFX
 * works on your machine. The real screens are added as the patterns are built.</p>
 */
public class App extends Application {

    @Override
    public void start(Stage stage) {
        Label title = new Label("Friend Meetup & Event Planner");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label status = new Label("3 of 7 patterns done: Builder, Composite, State. The UI comes in later steps.");

        VBox root = new VBox(10, title, status);
        root.setPadding(new Insets(24));

        stage.setTitle("Friend Meetup Planner");
        stage.setScene(new Scene(root, 480, 160));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
