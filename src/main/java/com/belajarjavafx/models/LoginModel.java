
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

    /**
     * Verifikasi login ADMIN dan PELANGGAN sekaligus menentukan role-nya
     * dalam satu query, sehingga id dan role dijamin berasal dari baris
     * (akun) yang sama.
     *
     * @return role yang berhasil login ("admin" / "pelanggan"),
     *         atau null jika username/password salah.
     */
    public String verifyLogin(String username, String password) {

        String query =
                "SELECT id_admin AS id, password, 'admin' AS role FROM admin WHERE username = ? " +
                "UNION ALL " +
                "SELECT id_pelanggan AS id, password, 'pelanggan' AS role FROM pelanggan WHERE username = ?";

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, username);
            stmt.setString(2, username);

            ResultSet rs = stmt.executeQuery();

            // Loop semua baris: jika username terdaftar di dua tabel sekaligus,
            // baris pertama yang gagal tidak boleh menggagalkan baris kedua.
            while (rs.next()) {
                String storedPasswordHash = rs.getString("password");

                if (storedPasswordHash != null &&
                    BCrypt.checkpw(password, storedPasswordHash)) {

                    int userId = rs.getInt("id");
                    String role = rs.getString("role");

                    SessionManager.setCurrentUserId(userId);
                    SessionManager.setCurrentUsername(username);
                    SessionManager.setCurrentRole(role);

                    return role;
                }
            }

            return null;

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Gagal memverifikasi login: " + e.getMessage());
            return null;
        }
    }

    /** Nama lengkap pemilik username (dari tabel sesuai role), null jika tidak ada. */
    public String getUserNama(String username, String role) {

        String query = "admin".equalsIgnoreCase(role)
                ? "SELECT nama_admin AS nama FROM admin WHERE username = ?"
                : "SELECT nama FROM pelanggan WHERE username = ?";

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, username);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("nama");
            }
            return null;

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Gagal mengambil nama user: " + e.getMessage());
            return null;
        }
    }
}
