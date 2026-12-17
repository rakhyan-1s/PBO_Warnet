
package com.belajarjavafx.controllers.auth;

import com.belajarjavafx.App;
import com.belajarjavafx.models.DatabaseConnection;
import com.belajarjavafx.models.Pelanggan;
import com.belajarjavafx.models.PelangganModel;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class RegisterController {

    @FXML private TextField namaField;
    @FXML private TextField usernameField;
    @FXML private TextField noHpField;
    @FXML private TextField passwordField;
    @FXML private TextField passwordVisibleField;
    @FXML private javafx.scene.control.CheckBox showPasswordCheck;
    @FXML private Button registerButton;
    @FXML private Label errorLabel;

    private PelangganModel pelangganModel;

    private PelangganModel model() {
        if (pelangganModel == null) {
            DatabaseConnection db = App.getDatabase();
            if (db != null) {
                pelangganModel = new PelangganModel(db);
            }
        }
        return pelangganModel;
    }

    @FXML
    private void initialize() {
        if (errorLabel != null) errorLabel.setVisible(false);
    }

    @FXML
    private void goToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/fxml/auth/login.fxml"));
            Stage stage = (Stage) namaField.getScene().getWindow();
            Scene scene = new Scene(loader.load(), 900, 650);

            URL css = App.class.getResource("/css/stylelog.css");
            if (css != null) scene.getStylesheets().add(css.toExternalForm());

            // Pertahankan full screen saat berpindah halaman (register -> login).
            boolean layarPenuh = stage.isFullScreen();
            stage.setScene(scene);
            stage.show();
            if (layarPenuh && !stage.isFullScreen()) {
                stage.setFullScreen(true);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRegister() {
        if (errorLabel != null) errorLabel.setVisible(false);

        String nama = namaField.getText().trim();
        String username = usernameField.getText().trim();
        String noHp = noHpField.getText().trim();
        String password = passwordField.isVisible()
                ? passwordField.getText()
                : passwordVisibleField.getText();

        if (nama.isEmpty() || username.isEmpty() || noHp.isEmpty() || password.isEmpty()) {
            tampilError("Semua field wajib diisi.");
            return;
        }
        if (password.length() < 6) {
            tampilError("Password minimal 6 karakter.");
            return;
        }
        if (!noHp.matches("\\d{10,15}")) {
            tampilError("No. HP harus angka 10-15 digit.");
            return;
        }

        PelangganModel model = model();
        if (model == null) {
            tampilError("Database belum terhubung. Restart aplikasi.");
            return;
        }

        if (model.isUsernameTaken(username, 0)) {
            tampilError("Username sudah dipakai, coba yang lain.");
            return;
        }

        Pelanggan baru = new Pelanggan(0, username, nama, noHp);
        if (model.insert(baru, password)) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Registrasi Berhasil");
            alert.setHeaderText(null);
            alert.setContentText("Akun " + username + " berhasil dibuat. Silakan login.");
            alert.showAndWait();
            goToLogin();
        } else {
            tampilError("Gagal menyimpan ke database.");
        }
    }

    private void tampilError(String msg) {
        if (errorLabel != null) {
            errorLabel.setText(msg);
            errorLabel.setVisible(true);
        } else {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setHeaderText(null);
            alert.setContentText(msg);
            alert.showAndWait();
        }
    }

    // Toggle lihat password
    @FXML
    private void togglePasswordVisibility() {
        if (showPasswordCheck.isSelected()) {
            passwordVisibleField.setText(passwordField.getText());
            passwordVisibleField.setVisible(true);
            passwordVisibleField.setManaged(true);
            passwordField.setVisible(false);
            passwordField.setManaged(false);
        } else {
            passwordField.setText(passwordVisibleField.getText());
            passwordField.setVisible(true);
            passwordField.setManaged(true);
            passwordVisibleField.setVisible(false);
            passwordVisibleField.setManaged(false);
        }
    }
}
