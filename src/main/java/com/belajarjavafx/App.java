
package com.belajarjavafx;

import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {

            // Load FXML Login
            URL fxmlLocation = getClass().getResource("/fxml/auth/login.fxml");

            if (fxmlLocation == null) {
                throw new RuntimeException(
                    "FXML file not found at /fxml/auth/login.fxml"
                );
            }

            FXMLLoader loader = new FXMLLoader(fxmlLocation);
            Scene scene = new Scene(loader.load());

            // Load CSS
            URL cssLocation = getClass().getResource("/css/stylelog.css");

            if (cssLocation != null) {
                scene.getStylesheets().add(cssLocation.toExternalForm());
            }

            primaryStage.setTitle("BelajarJavaFX - ValidasiLogin");
            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
