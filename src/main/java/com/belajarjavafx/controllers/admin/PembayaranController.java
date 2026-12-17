package com.belajarjavafx.controllers.admin;

import com.belajarjavafx.models.PembayaranModel;
import com.belajarjavafx.models.SesiModel;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.util.Callback;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class PembayaranController extends AdminController {

    private static final DateTimeFormatter FORMAT_WAKTU =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    @FXML private Label statDibayar, statBelum, statTotal;
    @FXML private TableView<PembayaranModel.BarisPembayaran> tabelPembayaran;
    @FXML private TableColumn<PembayaranModel.BarisPembayaran, String> kolNama, kolPc,
            kolMulai, kolDurasi, kolTotal, kolDibayar;
    @FXML private TableColumn<PembayaranModel.BarisPembayaran, Number> kolId;
    @FXML private TableColumn<PembayaranModel.BarisPembayaran, Void> kolAksi;

    private PembayaranModel pembayaranModel;
    private SesiModel sesiModel;

    @FXML
    protected void initialize() {
        super.initialize();
        pembayaranModel = new PembayaranModel(db);
        sesiModel = new SesiModel(db);
        siapkanKolom();
        muatData();
    }

    private void siapkanKolom() {
        kolId.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("idSesi"));
        kolNama.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("namaPelanggan"));
        kolPc.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("namaPc"));
        kolMulai.setCellValueFactory(v -> new SimpleStringProperty(
                v.getValue().waktuMulai() == null ? "-" : v.getValue().waktuMulai().format(FORMAT_WAKTU)));
        kolDurasi.setCellValueFactory(v -> new SimpleStringProperty(
                v.getValue().durasi() == null ? "-" : (v.getValue().durasi() + " mnt")));
        kolTotal.setCellValueFactory(v -> new SimpleStringProperty("Rp " + v.getValue().total()));
        kolDibayar.setCellFactory(col -> new javafx.scene.control.TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("badge-lunas", "badge-belum");
                if (empty) {
                    setText(null);
                } else if (Boolean.parseBoolean(item)) {
                    setText("Lunas");
                    getStyleClass().add("badge-lunas");
                } else {
                    setText("Belum");
                    getStyleClass().add("badge-belum");
                }
            }
        });
        kolDibayar.setCellValueFactory(v -> new SimpleStringProperty(
                String.valueOf(v.getValue().sudahDibayar())));
        kolAksi.setCellFactory(buatKolomAksi());
    }

    private Callback<TableColumn<PembayaranModel.BarisPembayaran, Void>, javafx.scene.control.TableCell<PembayaranModel.BarisPembayaran, Void>>
    buatKolomAksi() {
        return col -> new javafx.scene.control.TableCell<>() {
            private final Button bayarBtn = new Button("Bayar");
            {
                bayarBtn.getStyleClass().add("mini-button, success-button");
                bayarBtn.setOnAction(e -> handleBayar(getTableRow().getItem()));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else if (getTableRow().getItem().sudahDibayar()) {
                    setGraphic(new Label("-"));
                    setStyle("");
                } else {
                    setGraphic(bayarBtn);
                }
            }
        };
    }

    private void muatData() {
        List<PembayaranModel.BarisPembayaran> data = pembayaranModel.listPembayaran();
        tabelPembayaran.setItems(FXCollections.observableArrayList(data));

        long dibayar = data.stream().filter(PembayaranModel.BarisPembayaran::sudahDibayar).count();
        statDibayar.setText(String.valueOf(dibayar));
        statBelum.setText(String.valueOf(data.size() - dibayar));
        statTotal.setText("Rp " + pembayaranModel.totalPendapatan().toBigInteger());
    }

    private void handleBayar(PembayaranModel.BarisPembayaran baris) {
        if (baris == null || baris.sudahDibayar()) return;

        ChoiceDialog<String> dialog = new ChoiceDialog<>("Tunai", List.of("Tunai", "QRIS", "E-Wallet"));
        dialog.setTitle("Konfirmasi Pembayaran");
        dialog.setHeaderText(null);
        dialog.setContentText("Metode pembayaran untuk sesi #" + baris.idSesi()
                + " (Rp " + baris.total() + "):");

        Optional<String> metode = dialog.showAndWait();
        metode.ifPresent(m -> {
            if (pembayaranModel.bayar(baris.idSesi(), m)) {
                muatData();
            } else {
                showAlert(Alert.AlertType.ERROR, "Gagal mencatat pembayaran.");
            }
        });
    }
}
