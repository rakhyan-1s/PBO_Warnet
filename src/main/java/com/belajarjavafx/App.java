
package com.belajarjavafx;

import java.net.URL;

import com.belajarjavafx.models.DatabaseConnection;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    /** Koneksi database tunggal, dipakai semua controller. */
    private static DatabaseConnection database;

    /** Stage utama; semua perpindahan halaman memakai stage ini (bukan stage baru). */
    private static Stage primaryStage;

    public static DatabaseConnection getDatabase() {
        return database;
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    /** Dipakai integration test untuk menyuntikkan koneksi tanpa menjalankan App.start(). */
    public static void setDatabase(DatabaseConnection db) {
        database = db;
    }

    @Override
    public void start(Stage primaryStage) {
        try {

            // Sambungkan database sekali di awal (auto-create DB, tabel, seeder)
            database = new DatabaseConnection();

            // Load FXML Login
            URL fxmlLocation = getClass().getResource("/fxml/auth/login.fxml");

            if (fxmlLocation == null) {
                throw new RuntimeException(
                    "FXML file not found at /fxml/auth/login.fxml"
                );
            }

            FXMLLoader loader = new FXMLLoader(fxmlLocation);
            Scene scene = new Scene(loader.load(), 900, 650);

            // Load CSS
            URL cssLocation = getClass().getResource("/css/stylelog.css");

            if (cssLocation != null) {
                scene.getStylesheets().add(cssLocation.toExternalForm());
            }

            primaryStage.setTitle("VOID NET - Sistem Informasi Warnet");
            primaryStage.setScene(scene);
            primaryStage.show();
            App.primaryStage = primaryStage;

        } catch (Exception e) {
            e.printStackTrace();
            showErrorAndExit(e);
        }
    }

    private void showErrorAndExit(Exception e) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle("Gagal Memulai Aplikasi");
        alert.setHeaderText(null);
        alert.setContentText("Aplikasi tidak bisa berjalan. Pastikan MySQL menyala.\n"
                + "Detail: " + e.getMessage());
        alert.showAndWait();
        javafx.application.Platform.exit();
        System.exit(1);
    }

    @Override
    public void stop() {
        if (database != null) {
            database.close();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
