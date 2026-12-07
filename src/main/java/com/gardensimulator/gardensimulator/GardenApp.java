package com.gardensimulator.gardensimulator;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class GardenApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(GardenApp.class.getResource("garden-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1340, 800);
        stage.setTitle("Computerized Garden Simulator");
        stage.setScene(scene);
        stage.show();
    }
}
