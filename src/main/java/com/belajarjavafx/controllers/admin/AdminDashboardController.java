package com.belajarjavafx.controllers.admin;

import com.belajarjavafx.models.KomputerModel;
import com.belajarjavafx.models.PelangganModel;
import com.belajarjavafx.models.PembayaranModel;
import com.belajarjavafx.models.SesiModel;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.format.DateTimeFormatter;

public class AdminDashboardController extends AdminController {

    private static final DateTimeFormatter FORMAT_WAKTU =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    @FXML private Label statKomputer, statPelanggan, statSesi, statPendapatan;
    @FXML private TableView<SesiModel.BarisSesi> tabelAktivitas;
    @FXML private TableColumn<SesiModel.BarisSesi, String> kolWaktu, kolNama, kolPc,
            kolDurasi, kolStatus, kolTotal;

    @FXML
    protected void initialize() {
        super.initialize();
        isiStatistik();
        siapkanTabel();
        muatAktivitas();
    }

    private void isiStatistik() {
        KomputerModel komputerModel = new KomputerModel(db);
        PelangganModel pelangganModel = new PelangganModel(db);
        SesiModel sesiModel = new SesiModel(db);
        PembayaranModel pembayaranModel = new PembayaranModel(db);

        statKomputer.setText(String.valueOf(komputerModel.countAll()));
        statPelanggan.setText(String.valueOf(pelangganModel.countAll()));
        statSesi.setText(String.valueOf(sesiModel.countAll()));
        statPendapatan.setText("Rp " + pembayaranModel.totalPendapatan()
                .toBigInteger().toString());
    }

    private void siapkanTabel() {
        kolWaktu.setCellValueFactory(v -> new SimpleStringProperty(
                v.getValue().waktuMulai() == null ? "-"
                        : v.getValue().waktuMulai().format(FORMAT_WAKTU)));
        kolNama.setCellValueFactory(new PropertyValueFactory<>("namaPelanggan"));
        kolPc.setCellValueFactory(new PropertyValueFactory<>("namaPc"));
        kolDurasi.setCellValueFactory(v -> new SimpleStringProperty(
                v.getValue().durasi() == null ? "-" : (v.getValue().durasi() + " mnt")));
        kolStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        kolTotal.setCellValueFactory(v -> new SimpleStringProperty(
                "Rp " + v.getValue().total()));
    }

    private void muatAktivitas() {
        tabelAktivitas.getItems().setAll(new SesiModel(db).aktivitasTerbaru(8));
    }
}
