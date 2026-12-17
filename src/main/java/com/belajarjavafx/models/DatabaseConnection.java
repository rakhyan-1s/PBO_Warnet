
package com.belajarjavafx.models;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class DatabaseConnection {

    public static final String DB_NAME = "sistem_informasi_warnet";

    private final HikariDataSource dataSource;

    public DatabaseConnection() throws SQLException {

        createDatabaseIfNotExists(DB_NAME);

        HikariConfig config = new HikariConfig();

        config.setJdbcUrl(dbHost() + "/" + DB_NAME);
        config.setUsername(dbUser());
        config.setPassword(dbPassword());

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

        // Membuat/memperbarui tabel sistem informasi warnet
        try (Connection connection = getConnection()) {
            CreateTables.setupTables(connection);
            DataSeeder.seedAll(connection);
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
                dbHost() + "/", dbUser(), dbPassword());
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

    // ----- Kredensial bisa dioverride lewat environment variable -----
    // DB_HOST, DB_USER, DB_PASSWORD (default: localhost / root / kosong)

    static String dbHost() {
        String host = System.getenv("DB_HOST");
        return (host == null || host.isBlank())
                ? "jdbc:mysql://localhost:3306"
                : host;
    }

    static String dbUser() {
        String user = System.getenv("DB_USER");
        return (user == null || user.isBlank()) ? "root" : user;
    }

    static String dbPassword() {
        String pass = System.getenv("DB_PASSWORD");
        return pass == null ? "" : pass;
    }
}
