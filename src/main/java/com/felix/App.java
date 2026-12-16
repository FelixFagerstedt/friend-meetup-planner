package com.felix;

import com.felix.ui.MainView;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("Friend Meetup Planner");
        stage.setScene(new MainView().buildScene());
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
