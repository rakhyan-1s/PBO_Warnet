package com.belajarjavafx.models;

/** POJO sederhana untuk satu baris tabel pelanggan. */
public class Pelanggan {

    private int idPelanggan;
    private String username;
    private String nama;
    private String noHp;

    public Pelanggan() {
    }

    public Pelanggan(int idPelanggan, String username, String nama, String noHp) {
        this.idPelanggan = idPelanggan;
        this.username = username;
        this.nama = nama;
        this.noHp = noHp;
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(int idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }
}
