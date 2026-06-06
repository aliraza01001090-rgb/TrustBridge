package com.trustbridge.trustbridge;

import com.trustbridge.trustbridge.ui.MainApp;
import javafx.application.Application;
import javafx.stage.Stage;

public class Launcher extends Application {
    @Override
    public void start(Stage primaryStage) {
        MainApp app = new MainApp();
        app.startApp(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}