package com.belajarjavafx.controllers.admin;

import com.belajarjavafx.models.DatabaseConnection;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Controller dasar untuk semua halaman admin.
 * Menyediakan sidebar (Dashboard, Data Komputer, Data Pelanggan,
 * Pembayaran, Laporan), header dengan nama user + tombol logout,
 * dan method navigasi antar halaman.
 */
public class AdminController {

    @FXML protected BorderPane rootPane;
    @FXML protected Button navDashboard, navKomputer, navPelanggan,
            navPembayaran, navLaporan;
    @FXML protected javafx.scene.control.Label headerUserLabel;
    @FXML protected Button logoutButton;

    protected DatabaseConnection db;

    @FXML
    protected void initialize() {
        db = com.belajarjavafx.App.getDatabase();
        if (headerUserLabel != null) {
            headerUserLabel.setText(com.belajarjavafx.models.SessionManager.getCurrentUsername());
        }
        pasangNavigasi();
    }

    private void pasangNavigasi() {
        if (navDashboard != null) navDashboard.setOnAction(e -> buka("/fxml/admin/AdminDashboard.fxml"));
        if (navKomputer != null) navKomputer.setOnAction(e -> buka("/fxml/admin/DataKomputer.fxml"));
        if (navPelanggan != null) navPelanggan.setOnAction(e -> buka("/fxml/admin/DataPelanggan.fxml"));
        if (navPembayaran != null) navPembayaran.setOnAction(e -> buka("/fxml/admin/Pembayaran.fxml"));
        if (navLaporan != null) navLaporan.setOnAction(e -> buka("/fxml/admin/Laporan.fxml"));
        if (logoutButton != null) logoutButton.setOnAction(e -> logout());
    }

    /** Ganti layar penuh ke FXML tujuan (stage yang sama, full screen dipertahankan). */
    protected void buka(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    com.belajarjavafx.App.class.getResource(fxml));
            Scene scene = new Scene(loader.load(), 960, 640);
            URL css = com.belajarjavafx.App.class.getResource("/css/app.css");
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
        com.belajarjavafx.models.SessionManager.logout();
        buka("/fxml/auth/login.fxml");
    }

    protected void showAlert(Alert.AlertType type, String msg) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
