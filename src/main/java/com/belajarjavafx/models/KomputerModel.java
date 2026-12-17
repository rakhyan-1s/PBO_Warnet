package com.belajarjavafx.models;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** CRUD komputer + query khusus untuk dashboard. */
public class KomputerModel {

    private final DatabaseConnection databaseConnection;

    public KomputerModel(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    public List<Komputer> findAll() {
        List<Komputer> hasil = new ArrayList<>();
        String sql = "SELECT id_pc, nama_pc, spesifikasi, tarif_per_jam, status FROM komputer ORDER BY id_pc";

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                hasil.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return hasil;
    }

    /** Komputer berstatus 'tersedia' saja, untuk halaman pelanggan. */
    public List<Komputer> findTersedia() {
        List<Komputer> hasil = new ArrayList<>();
        String sql = "SELECT id_pc, nama_pc, spesifikasi, tarif_per_jam, status FROM komputer WHERE status = 'tersedia' ORDER BY id_pc";

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                hasil.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return hasil;
    }

    public Komputer findById(int idPc) {
        String sql = "SELECT id_pc, nama_pc, spesifikasi, tarif_per_jam, status FROM komputer WHERE id_pc = ?";

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idPc);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean insert(Komputer k) {
        String sql = "INSERT INTO komputer (nama_pc, spesifikasi, tarif_per_jam, status) VALUES (?, ?, ?, ?)";

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            isiStmt(stmt, k);
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    k.setIdPc(keys.getInt(1));
                }
            }
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean update(Komputer k) {
        String sql = "UPDATE komputer SET nama_pc = ?, spesifikasi = ?, tarif_per_jam = ?, status = ? WHERE id_pc = ?";

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            isiStmt(stmt, k);
            stmt.setInt(5, k.getIdPc());
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int idPc) {
        String sql = "DELETE FROM komputer WHERE id_pc = ?";

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idPc);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Total komputer per status untuk kartu statistik dashboard.
    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM komputer WHERE status = ?";

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int countAll() {
        String sql = "SELECT COUNT(*) FROM komputer";

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // ===================== helper =====================

    private static void isiStmt(PreparedStatement stmt, Komputer k) throws SQLException {
        stmt.setString(1, k.getNamaPc());
        stmt.setString(2, k.getSpesifikasi());
        stmt.setBigDecimal(3, k.getTarifPerJam() == null ? new BigDecimal("5000") : k.getTarifPerJam());
        stmt.setString(4, k.getStatus() == null || k.getStatus().isBlank() ? "tersedia" : k.getStatus());
    }

    private static Komputer mapRow(ResultSet rs) throws SQLException {
        return new Komputer(
                rs.getInt("id_pc"),
                rs.getString("nama_pc"),
                rs.getString("spesifikasi"),
                rs.getBigDecimal("tarif_per_jam"),
                rs.getString("status"));
    }
}
