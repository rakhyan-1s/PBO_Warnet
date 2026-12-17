package com.belajarjavafx.models;

import java.math.BigDecimal;

/** POJO sederhana untuk satu baris tabel sesi. */
public class Sesi {

    private int idSesi;
    private int idPelanggan;
    private int idAdmin;
    private int idPc;
    private java.time.LocalDateTime waktuMulai;
    private java.time.LocalDateTime waktuSelesai;
    private Integer durasi; // menit, bisa null saat masih berjalan
    private String statusSesi;
    private BigDecimal total;

    public Sesi() {
    }

    public int getIdSesi() {
        return idSesi;
    }

    public void setIdSesi(int idSesi) {
        this.idSesi = idSesi;
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(int idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public int getIdAdmin() {
        return idAdmin;
    }

    public void setIdAdmin(int idAdmin) {
        this.idAdmin = idAdmin;
    }

    public int getIdPc() {
        return idPc;
    }

    public void setIdPc(int idPc) {
        this.idPc = idPc;
    }

    public java.time.LocalDateTime getWaktuMulai() {
        return waktuMulai;
    }

    public void setWaktuMulai(java.time.LocalDateTime waktuMulai) {
        this.waktuMulai = waktuMulai;
    }

    public java.time.LocalDateTime getWaktuSelesai() {
        return waktuSelesai;
    }

    public void setWaktuSelesai(java.time.LocalDateTime waktuSelesai) {
        this.waktuSelesai = waktuSelesai;
    }

    public Integer getDurasi() {
        return durasi;
    }

    public void setDurasi(Integer durasi) {
        this.durasi = durasi;
    }

    public String getStatusSesi() {
        return statusSesi;
    }

    public void setStatusSesi(String statusSesi) {
        this.statusSesi = statusSesi;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }
}
