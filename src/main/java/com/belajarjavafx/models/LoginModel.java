
package com.belajarjavafx.models;

import org.mindrot.jbcrypt.BCrypt;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginModel {

    private final DatabaseConnection databaseConnection;

    public LoginModel(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    // Verifikasi login ADMIN dan PELANGGAN
    public Integer verifyLogin(String username, String password) {

        String query =
                "SELECT id_admin AS id, password FROM admin WHERE username = ? " +
                "UNION ALL " +
                "SELECT id_pelanggan AS id, password FROM pelanggan WHERE username = ?";

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, username);
            stmt.setString(2, username);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String storedPasswordHash = rs.getString("password");

                if (storedPasswordHash != null &&
                    BCrypt.checkpw(password, storedPasswordHash)) {

                    int userId = rs.getInt("id");
                    SessionManager.setCurrentUserId(userId);

                    return userId;
                }
            }

            return null;

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Gagal memverifikasi login: " + e.getMessage());
            return null;
        }
    }

    // Mengambil jenis akun
    public String getUserRole(String username) {

        String query =
                "SELECT username, 'admin' AS role FROM admin WHERE username = ? " +
                "UNION ALL " +
                "SELECT username, 'pelanggan' AS role FROM pelanggan WHERE username = ?";

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, username);
            stmt.setString(2, username);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getString("role");
            }

            return null;

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Gagal mengambil jenis akun: " + e.getMessage());
            return null;
        }
    }
}
