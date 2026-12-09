
package com.belajarjavafx.models;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class DatabaseConnection {

    private final HikariDataSource dataSource;
    private final String DB_NAME = "sistem_informasi_warnet";

    public DatabaseConnection() throws SQLException {

        // 1. Pastikan database tersedia
        createDatabaseIfNotExists(DB_NAME);

        // 2. Konfigurasi koneksi HikariCP
        HikariConfig config = new HikariConfig();

        config.setJdbcUrl("jdbc:mysql://localhost:3306/" + DB_NAME);
        config.setUsername("root");
        config.setPassword("");

        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

        config.setMaximumPoolSize(20);
        config.setMinimumIdle(5);
        config.setIdleTimeout(30000);
        config.setMaxLifetime(1800000);

        this.dataSource = new HikariDataSource(config);

        System.out.println(
            "Berhasil terhubung ke database '" + DB_NAME + "'!"
        );

        // 3. Membuat tabel sistem informasi warnet
        try (Connection connection = getConnection()) {
            CreateTables.setupTables(connection);
        }
    }

    // Mengambil koneksi database
    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    // Membuat database jika belum tersedia
    private void createDatabaseIfNotExists(String dbName)
            throws SQLException {

        String sql = "CREATE DATABASE IF NOT EXISTS " + dbName
                + " CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci";

        try (Connection connection = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/", "root", "");
             var statement = connection.createStatement()) {

            statement.executeUpdate(sql);
            System.out.println("Database '" + dbName + "' siap.");
        }
    }

    // Menutup koneksi HikariCP
    public void close() {
        if (dataSource != null) {
            dataSource.close();
            System.out.println("Koneksi database berhasil ditutup.");
        }
    }
}
