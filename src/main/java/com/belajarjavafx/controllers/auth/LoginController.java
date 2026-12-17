
package com.belajarjavafx.controllers.auth;

import com.belajarjavafx.App;
import com.belajarjavafx.models.DatabaseConnection;
import com.belajarjavafx.models.LoginModel;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class LoginController {

    private LoginModel loginModel;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField passwordVisibleField;

    @FXML
    private CheckBox showPasswordCheck;

    @FXML
    private Button loginButton;

    @FXML
    private Label errorLabel;

    public void setLoginModel(LoginModel model) {
        this.loginModel = model;
    }

    // Inisialisasi model: pakai koneksi global dari App.
    private LoginModel model() {
        if (loginModel == null) {
            DatabaseConnection db = App.getDatabase();
            if (db != null) {
                loginModel = new LoginModel(db);
            }
        }
        return loginModel;
    }

    // Aksi pindah ke halaman register
    @FXML
    private void goToRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(
                App.class.getResource("/fxml/auth/Register.fxml")
            );

            Stage stage = (Stage) usernameField.getScene().getWindow();
            Scene scene = new Scene(loader.load(), 900, 650);

            URL css = App.class.getResource("/css/stylelog.css");
            if (css != null) scene.getStylesheets().add(css.toExternalForm());

            // Pertahankan full screen saat berpindah halaman.
            boolean layarPenuh = stage.isFullScreen();
            stage.setScene(scene);
            stage.show();
            if (layarPenuh && !stage.isFullScreen()) {
                stage.setFullScreen(true);
            }

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Gagal membuka halaman registrasi: " + e.getMessage());
        }
    }

    // Aksi login
    @FXML
    private void handleLogin() {
        if (errorLabel != null) errorLabel.setVisible(false);

        String username = usernameField.getText().trim();
        String password = passwordField.isVisible()
                ? passwordField.getText()
                : passwordVisibleField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            tampilError("Username dan password wajib diisi.");
            return;
        }

        LoginModel model = model();
        if (model == null) {
            tampilError("Database belum terhubung. Restart aplikasi.");
            return;
        }

        String role = model.verifyLogin(username, password);

        if (role != null) {
            showSuccessAlert();
            if ("admin".equalsIgnoreCase(role)) {
                loadScene("/fxml/admin/AdminDashboard.fxml", "/css/app.css");
            } else {
                loadScene("/fxml/pelanggan/PelangganDashboard.fxml", "/css/app.css");
            }
        } else {
            showErrorAlert();
        }
    }

    private void tampilError(String msg) {
        if (errorLabel != null) {
            errorLabel.setText(msg);
            errorLabel.setVisible(true);
        } else {
            showErrorAlertDialog(msg);
        }
    }

    private void showSuccessAlert() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Berhasil Login!");
        alert.setHeaderText(null);
        alert.setContentText(usernameField.getText().trim() + " berhasil login.");
        alert.showAndWait();
    }

    private void showErrorAlert() {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Login Gagal!");
        alert.setHeaderText(null);
        alert.setContentText("Username atau password salah.");
        alert.showAndWait();
    }

    private void showErrorAlertDialog(String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Perhatian");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void loadScene(String fxmlFile, String cssFile) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource(fxmlFile));

            Stage stage = (Stage) usernameField.getScene().getWindow();
            Scene scene = new Scene(loader.load(), 960, 640);

            URL css = App.class.getResource(cssFile);
            if (css != null) scene.getStylesheets().add(css.toExternalForm());

            // Pertahankan full screen saat berpindah halaman (login -> dashboard).
            boolean layarPenuh = stage.isFullScreen();
            stage.setScene(scene);
            stage.show();
            if (layarPenuh && !stage.isFullScreen()) {
                stage.setFullScreen(true);
            }

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Gagal memuat halaman: " + e.getMessage());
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
