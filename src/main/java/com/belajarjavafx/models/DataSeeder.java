package com.belajarjavafx.models;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class DataSeeder {

    public static void addSeederData(Connection connection) {
        try {
            addSeederDataProduk(connection);
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Gagal dalam memasukkan data dummy: " + e.getMessage());
        }
    }

    private static void addSeederDataProduk(Connection connection) throws SQLException {
        String sql = "INSERT INTO produk (nama, deskripsi, harga, stok) VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setString(1, "Beras Premium");
            stmt.setString(2, "Beras kualitas tinggi.");
            stmt.setDouble(3, 15000);
            stmt.setInt(4, 50);
            stmt.executeUpdate();

            stmt.setString(1, "Telur Ayam");
            stmt.setString(2, "Telur ayam segar.");
            stmt.setDouble(3, 2500);
            stmt.setInt(4, 200);
            stmt.executeUpdate();

            System.out.println("Dummy produk berhasil ditambahkan!");

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Gagal menambahkan dummy produk: " + e.getMessage());
        }
    }
}
