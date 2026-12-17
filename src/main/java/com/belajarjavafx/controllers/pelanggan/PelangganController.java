package com.belajarjavafx.controllers.pelanggan;

import com.belajarjavafx.App;
import com.belajarjavafx.models.DatabaseConnection;
import com.belajarjavafx.models.SessionManager;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Controller dasar untuk halaman pelanggan.
 * Halaman pelanggan tidak punya sidebar, hanya header dengan
 * nama user + tombol Riwayat + Logout.
 */
public class PelangganController {

    @FXML protected javafx.scene.layout.BorderPane rootPane;
    @FXML protected Button navBeranda, navRiwayat;
    @FXML protected Label headerUserLabel;
    @FXML protected Button logoutButton;

    protected DatabaseConnection db;

    @FXML
    protected void initialize() {
        db = App.getDatabase();
        if (headerUserLabel != null) {
            headerUserLabel.setText(SessionManager.getCurrentUsername());
        }
        if (navBeranda != null) navBeranda.setOnAction(e -> buka("/fxml/pelanggan/PelangganDashboard.fxml"));
        if (navRiwayat != null) navRiwayat.setOnAction(e -> buka("/fxml/pelanggan/Riwayat.fxml"));
        if (logoutButton != null) logoutButton.setOnAction(e -> logout());
    }

    protected void buka(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource(fxml));
            Scene scene = new Scene(loader.load(), 960, 640);
            URL css = App.class.getResource("/css/app.css");
            if (css != null) scene.getStylesheets().add(css.toExternalForm());

            Stage stage = (Stage) rootPane.getScene().getWindow();

            // JavaFX bisa keluar dari full screen ketika Scene diganti,
            // jadi statusnya dicatat dan di-assert ulang setelahnya.
            boolean layarPenuh = stage.isFullScreen();
            stage.setScene(scene);
            stage.show();
            if (layarPenuh && !stage.isFullScreen()) {
                stage.setFullScreen(true);
            }
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Gagal membuka halaman: " + e.getMessage());
        }
    }

    protected void logout() {
        SessionManager.logout();
        buka("/fxml/auth/login.fxml");
    }

    protected void showAlert(Alert.AlertType type, String msg) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
