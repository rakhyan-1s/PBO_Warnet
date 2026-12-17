package com.belajarjavafx.models;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Mengisi data awal (admin, pelanggan, komputer) bila tabel masih kosong.
 * Password di-hash dengan BCrypt, sama seperti saat login/register.
 */
public class DataSeeder {

    public static void seedAll(Connection connection) {
        try {
            seedAdmin(connection);
            seedPelanggan(connection);
            seedKomputer(connection);
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Gagal dalam memasukkan data awal: " + e.getMessage());
        }
    }

    // ===================== ADMIN =====================
    // Akun demo: admin / admin123
    private static void seedAdmin(Connection connection) throws SQLException {
        if (countRows(connection, "admin") > 0) return;

        String sql = "INSERT INTO admin (username, password, nama_admin) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, "admin");
            stmt.setString(2, BCrypt.hashpw("admin123", BCrypt.gensalt()));
            stmt.setString(3, "Admin Warnet");
            stmt.executeUpdate();
            System.out.println("Seeder admin berhasil ditambahkan!");
        }
    }

    // ===================== PELANGGAN =====================
    // Akun demo: budi / budi123
    private static void seedPelanggan(Connection connection) throws SQLException {
        if (countRows(connection, "pelanggan") > 0) return;

        String sql = "INSERT INTO pelanggan (username, password, nama, no_hp) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, "budi");
            stmt.setString(2, BCrypt.hashpw("budi123", BCrypt.gensalt()));
            stmt.setString(3, "Budi Santoso");
            stmt.setString(4, "081234567890");
            stmt.executeUpdate();
            System.out.println("Seeder pelanggan berhasil ditambahkan!");
        }
    }

    // ===================== KOMPUTER =====================
    private static void seedKomputer(Connection connection) throws SQLException {
        if (countRows(connection, "komputer") > 0) return;

        String sql = "INSERT INTO komputer (nama_pc, spesifikasi, tarif_per_jam, status) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            String[][] data = {
                    {"PC 01", "Intel i5-12400F | RTX 3050 | RAM 16GB | SSD 512GB | Monitor 144Hz", "6000", "tersedia"},
                    {"PC 02", "Intel i5-12400F | RTX 3050 | RAM 16GB | SSD 512GB | Monitor 144Hz", "6000", "tersedia"},
                    {"PC 03", "Intel i5-12400F | GTX 1660S | RAM 16GB | SSD 512GB | Monitor 144Hz", "5000", "tersedia"},
                    {"PC 04", "Intel i5-12400F | GTX 1660S | RAM 16GB | SSD 512GB | Monitor 144Hz", "5000", "tersedia"},
                    {"PC 05", "Ryzen 5 5600 | RTX 4060 | RAM 32GB | SSD 1TB | Monitor 165Hz", "8000", "tersedia"},
                    {"PC 06", "Ryzen 5 5600 | RTX 4060 | RAM 32GB | SSD 1TB | Monitor 165Hz", "8000", "dipakai"},
                    {"PC 07", "Ryzen 5 5600 | RTX 4060 | RAM 32GB | SSD 1TB | Monitor 165Hz", "8000", "tersedia"},
                    {"PC 08", "Ryzen 7 7800X3D | RTX 4070 | RAM 32GB | SSD 1TB | Monitor 240Hz", "10000", "perawatan"},
            };
            for (String[] row : data) {
                stmt.setString(1, row[0]);
                stmt.setString(2, row[1]);
                stmt.setBigDecimal(3, new java.math.BigDecimal(row[2]));
                stmt.setString(4, row[3]);
                stmt.addBatch();
            }
            stmt.executeBatch();
            System.out.println("Seeder komputer berhasil ditambahkan!");
        }
    }

    // Hitung jumlah baris sebuah tabel
    private static int countRows(Connection connection, String table) throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement("SELECT COUNT(*) FROM " + table);
             ResultSet rs = stmt.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
