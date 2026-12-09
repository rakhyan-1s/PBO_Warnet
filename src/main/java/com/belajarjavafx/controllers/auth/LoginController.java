
package com.belajarjavafx.controllers.auth;

import com.belajarjavafx.models.DatabaseConnection;
import com.belajarjavafx.models.LoginModel;
import com.belajarjavafx.models.SessionManager;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.fxml.FXMLLoader;

import java.io.IOException;
import java.sql.SQLException;

public class LoginController {

    private LoginModel loginModel;

    private String username;
    private String password;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField passwordVisibleField;

    @FXML
    private CheckBox showPasswordCheck;

    public LoginController() {
        try {
            DatabaseConnection dbConnection = new DatabaseConnection();
            this.loginModel = new LoginModel(dbConnection);
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Gagal terhubung ke database: " + e.getMessage());
        }
    }

    // Getter & Setter
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // Aksi pindah ke halaman register
    @FXML
    private void goToRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/auth/Register.fxml")
            );

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(loader.load()));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Gagal membuka halaman registrasi: " + e.getMessage());
        }
    }

    // Aksi login
    @FXML
    private void handleLogin() {
        setUsername(usernameField.getText());

        setPassword(passwordField.isVisible()
            ? passwordField.getText()
            : passwordVisibleField.getText());

        Integer userId = loginModel.verifyLogin(getUsername(), getPassword());

        if (userId != null) {
            System.out.println("Login berhasil untuk user: " + getUsername());
            showSuccessAlert();

            String userRole = loginModel.getUserRole(getUsername());

            if (userRole != null) {
                    switch (userRole.toLowerCase()) {
                        case "admin":
                            loadScene("/fxml/admin/AdminDashboard.fxml");
                            break;

                        case "pelanggan":
                            loadScene("/fxml/pelanggan/PelangganDashboard.fxml");
                            break;

                        default:
                            System.err.println("Role pengguna tidak valid.");
                    }
            } else {
                System.err.println("Role user tidak ditemukan.");
            }

        } else {
            System.out.println("Login gagal untuk user: " + getUsername());
            showErrorAlert();
        }
    }

    private void showSuccessAlert() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Berhasil Login!");
        alert.setHeaderText(null);
        alert.setContentText(getUsername() + " berhasil login.");
        alert.showAndWait();
    }

    private void showErrorAlert() {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Login Gagal!");
        alert.setHeaderText(null);
        alert.setContentText("Username atau password salah.");
        alert.showAndWait();
    }

    private void loadScene(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(loader.load()));
            stage.show();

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
