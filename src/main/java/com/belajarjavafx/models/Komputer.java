package com.belajarjavafx.models;

import java.math.BigDecimal;

/** POJO sederhana untuk satu baris tabel komputer. */
public class Komputer {

    private int idPc;
    private String namaPc;
    private String spesifikasi;
    private BigDecimal tarifPerJam;
    private String status;

    public Komputer() {
    }

    public Komputer(int idPc, String namaPc, String spesifikasi,
                     BigDecimal tarifPerJam, String status) {
        this.idPc = idPc;
        this.namaPc = namaPc;
        this.spesifikasi = spesifikasi;
        this.tarifPerJam = tarifPerJam;
        this.status = status;
    }

    public int getIdPc() {
        return idPc;
    }

    public void setIdPc(int idPc) {
        this.idPc = idPc;
    }

    public String getNamaPc() {
        return namaPc;
    }

    public void setNamaPc(String namaPc) {
        this.namaPc = namaPc;
    }

    public String getSpesifikasi() {
        return spesifikasi;
    }

    public void setSpesifikasi(String spesifikasi) {
        this.spesifikasi = spesifikasi;
    }

    public BigDecimal getTarifPerJam() {
        return tarifPerJam;
    }

    public void setTarifPerJam(BigDecimal tarifPerJam) {
        this.tarifPerJam = tarifPerJam;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
