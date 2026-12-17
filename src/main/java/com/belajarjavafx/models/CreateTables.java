package com.belajarjavafx.models;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class CreateTables {

    /** Versi struktur database; dinaikkan jika ada perubahan skema. */
    public static final int SCHEMA_VERSION = 2;

    public static void setupTables(Connection connection)
            throws SQLException {

        try (Statement statement = connection.createStatement()) {

            // 1. Tabel PELANGGAN
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS pelanggan (
                    id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
                    username VARCHAR(50) NOT NULL UNIQUE,
                    password VARCHAR(255) NOT NULL,
                    nama VARCHAR(100) NOT NULL,
                    no_hp VARCHAR(20)
                )
                """);

            // 2. Tabel ADMIN
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS admin (
                    id_admin INT AUTO_INCREMENT PRIMARY KEY,
                    username VARCHAR(50) NOT NULL UNIQUE,
                    password VARCHAR(255) NOT NULL,
                    nama_admin VARCHAR(100) NOT NULL
                )
                """);

            // 3. Tabel KOMPUTER
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS komputer (
                    id_pc INT AUTO_INCREMENT PRIMARY KEY,
                    nama_pc VARCHAR(50) NOT NULL,
                    spesifikasi VARCHAR(255) NOT NULL DEFAULT '-',
                    tarif_per_jam DECIMAL(10,2) NOT NULL DEFAULT 5000,
                    status VARCHAR(30) NOT NULL DEFAULT 'tersedia'
                )
                """);

            // 4. Tabel SESI
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS sesi (
                    id_sesi INT AUTO_INCREMENT PRIMARY KEY,
                    id_pelanggan INT NOT NULL,
                    id_admin INT NOT NULL,
                    id_pc INT NOT NULL,
                    waktu_mulai DATETIME NOT NULL,
                    waktu_selesai DATETIME,
                    durasi INT,
                    status_sesi VARCHAR(30) NOT NULL,
                    total DECIMAL(12,2) NOT NULL DEFAULT 0,

                    FOREIGN KEY (id_pelanggan)
                        REFERENCES pelanggan(id_pelanggan),

                    FOREIGN KEY (id_admin)
                        REFERENCES admin(id_admin),

                    FOREIGN KEY (id_pc)
                        REFERENCES komputer(id_pc)
                )
                """);

            // 5. Tabel PEMBAYARAN
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS pembayaran (
                    id_pembayaran INT AUTO_INCREMENT PRIMARY KEY,
                    id_sesi INT NOT NULL UNIQUE,
                    jumlah DECIMAL(12,2) NOT NULL,
                    metode_pembayaran VARCHAR(30) NOT NULL,
                    tanggal_pembayaran DATETIME NOT NULL,

                    FOREIGN KEY (id_sesi)
                        REFERENCES sesi(id_sesi)
                )
                """);

            // 6. Tabel PEGAWAI (operator warnet), untuk sesi yang dibuat mandiri
            //    oleh pelanggan (tanpa bantuan admin).
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS pegawai (
                    id_pegawai INT AUTO_INCREMENT PRIMARY KEY,
                    nama_pegawai VARCHAR(100) NOT NULL,
                    jabatan VARCHAR(50) NOT NULL DEFAULT 'Operator'
                )
                """);
            statement.executeUpdate("""
                INSERT INTO pegawai (id_pegawai, nama_pegawai, jabatan)
                VALUES (1, 'Sistem', 'Otomatis')
                ON DUPLICATE KEY UPDATE nama_pegawai = VALUES(nama_pegawai)
                """);

            // ---- Upgrade untuk database lama (v1 -> v2) ----
            upgradeSchema(statement);

            System.out.println("Semua tabel Sistem Informasi Warnet berhasil dibuat.");
        }
    }

    /**
     * Menambahkan kolom yang baru di v2 pada database yang sudah dibuat
     * dengan versi lama (CREATE TABLE IF NOT EXISTS tidak mengubah tabel
     * yang sudah ada).
     */
    private static void upgradeSchema(Statement statement) throws SQLException {
        for (String sql : List.of(
                "ALTER TABLE komputer ADD COLUMN spesifikasi VARCHAR(255) NOT NULL DEFAULT '-'",
                "ALTER TABLE komputer ADD COLUMN tarif_per_jam DECIMAL(10,2) NOT NULL DEFAULT 5000",
                "ALTER TABLE sesi ADD COLUMN total DECIMAL(12,2) NOT NULL DEFAULT 0"
        )) {
            try {
                statement.executeUpdate(sql);
            } catch (SQLException e) {
                // Kolom sudah ada (duplikat) -> aman diabaikan.
                if (!e.getMessage().toLowerCase().contains("duplicate")) {
                    throw e;
                }
            }
        }
    }
}
