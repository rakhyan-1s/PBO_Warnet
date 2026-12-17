package com.belajarjavafx.models;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** CRUD pelanggan + registrasi akun baru. */
public class PelangganModel {

    private final DatabaseConnection databaseConnection;

    public PelangganModel(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    public List<Pelanggan> findAll() {
        List<Pelanggan> hasil = new ArrayList<>();
        String sql = "SELECT id_pelanggan, username, nama, no_hp FROM pelanggan ORDER BY id_pelanggan";

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                hasil.add(new Pelanggan(
                        rs.getInt("id_pelanggan"),
                        rs.getString("username"),
                        rs.getString("nama"),
                        rs.getString("no_hp")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return hasil;
    }

    public Pelanggan findById(int idPelanggan) {
        String sql = "SELECT id_pelanggan, username, nama, no_hp FROM pelanggan WHERE id_pelanggan = ?";

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idPelanggan);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Pelanggan(
                            rs.getInt("id_pelanggan"),
                            rs.getString("username"),
                            rs.getString("nama"),
                            rs.getString("no_hp"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Apakah username sudah dipakai akun admin atau pelanggan lain. */
    public boolean isUsernameTaken(String username, int kecualiIdPelanggan) {
        String sqlAdmin = "SELECT 1 FROM admin WHERE username = ? LIMIT 1";
        String sqlPelanggan = "SELECT 1 FROM pelanggan WHERE username = ? AND id_pelanggan <> ? LIMIT 1";

        try (Connection conn = databaseConnection.getConnection()) {
            try (PreparedStatement stmt = conn.prepareStatement(sqlAdmin)) {
                stmt.setString(1, username);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) return true;
                }
            }
            try (PreparedStatement stmt = conn.prepareStatement(sqlPelanggan)) {
                stmt.setString(1, username);
                stmt.setInt(2, kecualiIdPelanggan);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) return true;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean insert(Pelanggan p, String passwordPlain) {
        String sql = "INSERT INTO pelanggan (username, password, nama, no_hp) VALUES (?, ?, ?, ?)";

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, p.getUsername());
            stmt.setString(2, org.mindrot.jbcrypt.BCrypt.hashpw(passwordPlain, org.mindrot.jbcrypt.BCrypt.gensalt()));
            stmt.setString(3, p.getNama());
            stmt.setString(4, p.getNoHp());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    p.setIdPelanggan(keys.getInt(1));
                }
            }
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean update(Pelanggan p) {
        String sql = "UPDATE pelanggan SET username = ?, nama = ?, no_hp = ? WHERE id_pelanggan = ?";

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, p.getUsername());
            stmt.setString(2, p.getNama());
            stmt.setString(3, p.getNoHp());
            stmt.setInt(4, p.getIdPelanggan());
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int idPelanggan) {
        String sql = "DELETE FROM pelanggan WHERE id_pelanggan = ?";

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idPelanggan);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int countAll() {
        String sql = "SELECT COUNT(*) FROM pelanggan";

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
