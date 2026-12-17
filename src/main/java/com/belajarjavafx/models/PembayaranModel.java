package com.belajarjavafx.models;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Pembayaran sewa (tombol "Bayar" di admin) dan rekap pendapatan. */
public class PembayaranModel {

    private final DatabaseConnection databaseConnection;

    public PembayaranModel(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    /** Satu baris daftar pembayaran. */
    public record BarisPembayaran(int idSesi, String namaPelanggan, String namaPc,
                                  LocalDateTime waktuMulai, Integer durasi, BigDecimal total,
                                  String statusSesi, boolean sudahDibayar,
                                  String metode, LocalDateTime tanggalBayar) {
    }

    private static final String SQL_LIST = """
            SELECT s.id_sesi, p.nama AS nama_pelanggan, k.nama_pc, s.waktu_mulai,
                   s.durasi, s.total, s.status_sesi,
                   (pay.id_pembayaran IS NOT NULL) AS sudah_dibayar,
                   pay.metode_pembayaran, pay.tanggal_pembayaran
            FROM sesi s
            JOIN pelanggan p ON p.id_pelanggan = s.id_pelanggan
            JOIN komputer k ON k.id_pc = s.id_pc
            LEFT JOIN pembayaran pay ON pay.id_sesi = s.id_sesi
            """;

    public List<BarisPembayaran> listPembayaran() {
        String sql = SQL_LIST + " ORDER BY s.waktu_mulai DESC";
        List<BarisPembayaran> hasil = new ArrayList<>();

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                hasil.add(new BarisPembayaran(
                        rs.getInt("id_sesi"),
                        rs.getString("nama_pelanggan"),
                        rs.getString("nama_pc"),
                        rs.getTimestamp("waktu_mulai").toLocalDateTime(),
                        rs.getObject("durasi") == null ? null : rs.getInt("durasi"),
                        rs.getBigDecimal("total"),
                        rs.getString("status_sesi"),
                        rs.getBoolean("sudah_dibayar"),
                        rs.getString("metode_pembayaran"),
                        rs.getTimestamp("tanggal_pembayaran") == null
                                ? null : rs.getTimestamp("tanggal_pembayaran").toLocalDateTime()));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return hasil;
    }

    /** Menandai satu sesi sebagai sudah dibayar dengan metode tertentu. */
    public boolean bayar(int idSesi, String metode) {
        String cek = "SELECT total FROM sesi WHERE id_sesi = ?";
        String sql = "INSERT INTO pembayaran (id_sesi, jumlah, metode_pembayaran, tanggal_pembayaran) VALUES (?, ?, ?, ?)";

        try (Connection conn = databaseConnection.getConnection()) {
            BigDecimal jumlah;
            try (PreparedStatement stmt = conn.prepareStatement(cek)) {
                stmt.setInt(1, idSesi);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) return false;
                    jumlah = rs.getBigDecimal("total");
                }
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, idSesi);
                stmt.setBigDecimal(2, jumlah);
                stmt.setString(3, metode);
                stmt.setTimestamp(4, java.sql.Timestamp.valueOf(LocalDateTime.now()));
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Total pendapatan (jumlah semua pembayaran), untuk kartu dashboard. */
    public BigDecimal totalPendapatan() {
        String sql = "SELECT COALESCE(SUM(jumlah), 0) FROM pembayaran";
        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getBigDecimal(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }

    /** Total pendapatan sesi yang dibayar dalam rentang tanggal, untuk laporan. */
    public BigDecimal totalPendapatan(java.time.LocalDate dari, java.time.LocalDate sampai) {
        String sql = "SELECT COALESCE(SUM(jumlah), 0) FROM pembayaran WHERE DATE(tanggal_pembayaran) BETWEEN ? AND ?";
        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, java.sql.Date.valueOf(dari));
            stmt.setDate(2, java.sql.Date.valueOf(sampai));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }
}
