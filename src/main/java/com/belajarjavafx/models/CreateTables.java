package com.belajarjavafx.models;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class CreateTables {

    public static void setupTables(Connection connection)
            throws SQLException {

        try (Statement statement = connection.createStatement()) {

            // 1. Tabel PELANGGAN
            String pelanggan = """
                CREATE TABLE IF NOT EXISTS pelanggan (
                    id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
                    username VARCHAR(50) NOT NULL UNIQUE,
                    password VARCHAR(255) NOT NULL,
                    nama VARCHAR(100) NOT NULL,
                    no_hp VARCHAR(20)
                )
                """;

            statement.executeUpdate(pelanggan);

            // 2. Tabel ADMIN
            String admin = """
                CREATE TABLE IF NOT EXISTS admin (
                    id_admin INT AUTO_INCREMENT PRIMARY KEY,
                    username VARCHAR(50) NOT NULL UNIQUE,
                    password VARCHAR(255) NOT NULL,
                    nama_admin VARCHAR(100) NOT NULL
                )
                """;

            statement.executeUpdate(admin);

            // 3. Tabel KOMPUTER
            String komputer = """
                CREATE TABLE IF NOT EXISTS komputer (
                    id_pc INT AUTO_INCREMENT PRIMARY KEY,
                    nama_pc VARCHAR(50) NOT NULL,
                    status VARCHAR(30) NOT NULL
                )
                """;

            statement.executeUpdate(komputer);

            // 4. Tabel SESI
            String sesi = """
                CREATE TABLE IF NOT EXISTS sesi (
                    id_sesi INT AUTO_INCREMENT PRIMARY KEY,
                    id_pelanggan INT NOT NULL,
                    id_admin INT NOT NULL,
                    id_pc INT NOT NULL,
                    waktu_mulai DATETIME NOT NULL,
                    waktu_selesai DATETIME,
                    durasi INT,
                    status_sesi VARCHAR(30) NOT NULL,

                    FOREIGN KEY (id_pelanggan)
                        REFERENCES pelanggan(id_pelanggan),

                    FOREIGN KEY (id_admin)
                        REFERENCES admin(id_admin),

                    FOREIGN KEY (id_pc)
                        REFERENCES komputer(id_pc)
                )
                """;

            statement.executeUpdate(sesi);

            // 5. Tabel PEMBAYARAN
            String pembayaran = """
                CREATE TABLE IF NOT EXISTS pembayaran (
                    id_pembayaran INT AUTO_INCREMENT PRIMARY KEY,
                    id_sesi INT NOT NULL UNIQUE,
                    jumlah DECIMAL(12,2) NOT NULL,
                    metode_pembayaran VARCHAR(30) NOT NULL,
                    tanggal_pembayaran DATETIME NOT NULL,

                    FOREIGN KEY (id_sesi)
                        REFERENCES sesi(id_sesi)
                )
                """;

            statement.executeUpdate(pembayaran);

            System.out.println("Semua tabel Sistem Informasi Warnet berhasil dibuat.");
        }
    }
}
