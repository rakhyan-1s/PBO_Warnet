package com.belajarjavafx.controllers.pelanggan;

import com.belajarjavafx.models.SessionManager;
import com.belajarjavafx.models.SesiModel;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.time.format.DateTimeFormatter;

public class RiwayatController extends PelangganController {

    private static final DateTimeFormatter FORMAT_WAKTU =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    @FXML private TableView<SesiModel.BarisSesi> tabelRiwayat;
    @FXML private TableColumn<SesiModel.BarisSesi, String> kolPc, kolMulai,
            kolDurasi, kolStatus, kolTotal, kolBayar;

    @FXML
    protected void initialize() {
        super.initialize();
        siapkanKolom();
        muatData();
    }

    private void siapkanKolom() {
        kolPc.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("namaPc"));
        kolMulai.setCellValueFactory(v -> new SimpleStringProperty(
                v.getValue().waktuMulai() == null ? "-" : v.getValue().waktuMulai().format(FORMAT_WAKTU)));
        kolDurasi.setCellValueFactory(v -> new SimpleStringProperty(
                v.getValue().durasi() == null ? "-" : (v.getValue().durasi() + " mnt")));
        kolStatus.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("status"));
        kolTotal.setCellValueFactory(v -> new SimpleStringProperty("Rp " + v.getValue().total()));
        kolBayar.setCellValueFactory(v -> new SimpleStringProperty(
                v.getValue().sudahDibayar() ? "Lunas" : "Belum"));
    }

    private void muatData() {
        int idPelanggan = SessionManager.getCurrentUserId();
        tabelRiwayat.setItems(FXCollections.observableArrayList(
                new SesiModel(db).riwayatPelanggan(idPelanggan)));
    }
}
