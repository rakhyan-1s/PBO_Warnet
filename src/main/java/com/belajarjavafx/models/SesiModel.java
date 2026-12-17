package com.belajarjavafx.models;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Operasi terkait sesi penyewaan:
 * mulai sewa, akhiri sesi, riwayat, laporan, dan statistik dashboard.
 */
public class SesiModel {

    private final DatabaseConnection databaseConnection;

    public SesiModel(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    // ===================== PENYEWAAN (pelanggan) =====================

    /**
     * Pelanggan menyewa sebuah komputer.
     * Sesi dibuat berstatus 'berjalan', komputer diubah menjadi 'dipakai',
     * dan total dihitung dari tarif per jam x durasi (jam).
     *
     * @return id sesi baru, atau -1 jika gagal.
     */
    public int mulaiSewa(int idPelanggan, int idPc, int durasiJam) {
        String sqlSesi = """
                INSERT INTO sesi (id_pelanggan, id_admin, id_pc, waktu_mulai, durasi, status_sesi, total)
                VALUES (?, ?, ?, ?, ?, 'berjalan', ?)
                """;
        String sqlPc = "SELECT tarif_per_jam FROM komputer WHERE id_pc = ?";
        String sqlUpdatePc = "UPDATE komputer SET status = 'dipakai' WHERE id_pc = ?";

        try (Connection conn = databaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                BigDecimal tarif;
                try (PreparedStatement stmt = conn.prepareStatement(sqlPc)) {
                    stmt.setInt(1, idPc);
                    try (ResultSet rs = stmt.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Komputer tidak ditemukan");
                        tarif = rs.getBigDecimal("tarif_per_jam");
                    }
                }

                BigDecimal total = tarif.multiply(BigDecimal.valueOf(durasiJam))
                        .setScale(2, RoundingMode.HALF_UP);
                LocalDateTime mulai = LocalDateTime.now();

                int idSesiBaru;
                try (PreparedStatement stmt = conn.prepareStatement(
                        sqlSesi, PreparedStatement.RETURN_GENERATED_KEYS)) {
                    stmt.setInt(1, idPelanggan);
                    stmt.setInt(2, 1); // id_admin default: 1 (Sistem, otomatis)
                    stmt.setInt(3, idPc);
                    stmt.setTimestamp(4, Timestamp.valueOf(mulai));
                    stmt.setInt(5, durasiJam * 60);
                    stmt.setBigDecimal(6, total);
                    stmt.executeUpdate();

                    try (ResultSet keys = stmt.getGeneratedKeys()) {
                        idSesiBaru = keys.next() ? keys.getInt(1) : -1;
                    }
                }

                try (PreparedStatement stmt = conn.prepareStatement(sqlUpdatePc)) {
                    stmt.setInt(1, idPc);
                    stmt.executeUpdate();
                }

                conn.commit();
                return idSesiBaru;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    /**
     * Mengakhiri sesi yang sedang berjalan:
     * isi waktu_selesai, ubah status jadi 'selesai', komputer kembali 'tersedia'.
     */
    public boolean akhiriSesi(int idSesi) {
        String sqlSesi = "UPDATE sesi SET waktu_selesai = ?, status_sesi = 'selesai' WHERE id_sesi = ?";
        String sqlPc = "UPDATE komputer SET status = 'tersedia' WHERE id_pc = (SELECT id_pc FROM sesi WHERE id_sesi = ?)";

        try (Connection conn = databaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement stmt = conn.prepareStatement(sqlSesi)) {
                    stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
                    stmt.setInt(2, idSesi);
                    stmt.executeUpdate();
                }
                try (PreparedStatement stmt = conn.prepareStatement(sqlPc)) {
                    stmt.setInt(1, idSesi);
                    stmt.executeUpdate();
                }
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ===================== RIWAYAT & LAPORAN =====================

    /** Satu baris riwayat/laporan. */
    public record BarisSesi(int idSesi, String namaPelanggan, String namaPc,
                            LocalDateTime waktuMulai, Integer durasi, String status, BigDecimal total,
                            boolean sudahDibayar) {
    }

    private static final String SQL_RIWAYAT = """
            SELECT s.id_sesi, p.nama AS nama_pelanggan, k.nama_pc, s.waktu_mulai,
                   s.durasi, s.status_sesi, s.total,
                   (pay.id_pembayaran IS NOT NULL) AS sudah_dibayar
            FROM sesi s
            JOIN pelanggan p ON p.id_pelanggan = s.id_pelanggan
            JOIN komputer k ON k.id_pc = s.id_pc
            LEFT JOIN pembayaran pay ON pay.id_sesi = s.id_sesi
            """;

    /** Riwayat penyewaan milik satu pelanggan (terbaru di atas). */
    public List<BarisSesi> riwayatPelanggan(int idPelanggan) {
        String sql = SQL_RIWAYAT + " WHERE s.id_pelanggan = ? ORDER BY s.waktu_mulai DESC";
        List<BarisSesi> hasil = new ArrayList<>();

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idPelanggan);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) hasil.add(mapBaris(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return hasil;
    }

    /** Semua sesi untuk laporan admin, bisa difilter rentang tanggal. */
    public List<BarisSesi> laporan(LocalDate dari, LocalDate sampai) {
        String sql = SQL_RIWAYAT
                + " WHERE DATE(s.waktu_mulai) BETWEEN ? AND ?"
                + " ORDER BY s.waktu_mulai DESC";
        List<BarisSesi> hasil = new ArrayList<>();

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, java.sql.Date.valueOf(dari));
            stmt.setDate(2, java.sql.Date.valueOf(sampai));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) hasil.add(mapBaris(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return hasil;
    }

    /** Aktivitas terbaru untuk dashboard admin (maksimal n sesi terakhir). */
    public List<BarisSesi> aktivitasTerbaru(int limit) {
        String sql = SQL_RIWAYAT + " ORDER BY s.waktu_mulai DESC LIMIT " + limit;
        List<BarisSesi> hasil = new ArrayList<>();

        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) hasil.add(mapBaris(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return hasil;
    }

    // ===================== STATISTIK DASHBOARD =====================

    public int countAll() {
        String sql = "SELECT COUNT(*) FROM sesi";
        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM sesi WHERE status_sesi = ?";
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

    /** Sesi yang sedang berjalan milik seorang pelanggan (untuk tombol Selesai). */
    public Integer sesiBerjalan(int idPelanggan) {
        String sql = "SELECT id_sesi FROM sesi WHERE id_pelanggan = ? AND status_sesi = 'berjalan' ORDER BY id_sesi DESC LIMIT 1";
        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPelanggan);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // ===================== helper =====================

    private static BarisSesi mapBaris(ResultSet rs) throws SQLException {
        Integer durasi = rs.getObject("durasi") == null ? null : rs.getInt("durasi");
        return new BarisSesi(
                rs.getInt("id_sesi"),
                rs.getString("nama_pelanggan"),
                rs.getString("nama_pc"),
                rs.getTimestamp("waktu_mulai").toLocalDateTime(),
                durasi,
                rs.getString("status_sesi"),
                rs.getBigDecimal("total"),
                rs.getBoolean("sudah_dibayar"));
    }
}
