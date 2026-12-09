
package com.belajarjavafx.models;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class CreateTables {

    public static void setupTables(Connection connection) {
        try {
            createTablePelanggan(connection);
            createTableAdmin(connection);
            createTableKomputer(connection);
            createTableSesi(connection);
            createTablePembayaran(connection);

            System.out.println("Semua tabel warnet berhasil dibuat.");

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Gagal membuat tabel: " + e.getMessage());
        }
    }

    private static void createTablePelanggan(Connection connection)
            throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS pelanggan (" +
                "id_pelanggan INT AUTO_INCREMENT PRIMARY KEY, " +
                "username VARCHAR(50) NOT NULL UNIQUE, " +
                "password VARCHAR(255) NOT NULL)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.executeUpdate();
        }
    }

    private static void createTableAdmin(Connection connection)
            throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS admin (" +
                "id_admin INT AUTO_INCREMENT PRIMARY KEY, " +
                "username VARCHAR(50) NOT NULL UNIQUE, " +
                "password VARCHAR(255) NOT NULL)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.executeUpdate();
        }
    }

    private static void createTableKomputer(Connection connection)
            throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS komputer (" +
                "id_pc INT AUTO_INCREMENT PRIMARY KEY, " +
                "status VARCHAR(30) NOT NULL)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.executeUpdate();
        }
    }

    private static void createTableSesi(Connection connection)
            throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS sesi (" +
                "id_sesi INT AUTO_INCREMENT PRIMARY KEY, " +
                "id_pelanggan INT NOT NULL, " +
                "id_pc INT NOT NULL, " +
                "waktu_mulai DATETIME NOT NULL, " +
                "waktu_selesai DATETIME, " +
                "durasi INT, " +
                "total_biaya DECIMAL(12,2), " +
                "FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan), " +
                "FOREIGN KEY (id_pc) REFERENCES komputer(id_pc))";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.executeUpdate();
        }
    }

    private static void createTablePembayaran(Connection connection)
            throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS pembayaran (" +
                "id_pembayaran INT AUTO_INCREMENT PRIMARY KEY, " +
                "id_sesi INT NOT NULL, " +
                "jumlah DECIMAL(12,2) NOT NULL, " +
                "metode_pembayaran VARCHAR(50) NOT NULL, " +
                "FOREIGN KEY (id_sesi) REFERENCES sesi(id_sesi))";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.executeUpdate();
        }
    }
}
