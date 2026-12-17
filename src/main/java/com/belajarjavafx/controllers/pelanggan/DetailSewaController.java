package com.belajarjavafx.controllers.pelanggan;

import com.belajarjavafx.models.Komputer;
import com.belajarjavafx.models.KomputerModel;
import com.belajarjavafx.models.SessionManager;
import com.belajarjavafx.models.SesiModel;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class DetailSewaController extends PelangganController {

    private int idPc;

    @FXML private Label namaPcLabel, statusLabel, spekLabel, tarifLabel, perkiraanLabel;
    @FXML private ComboBox<Integer> durasiBox;

    private KomputerModel komputerModel;
    private SesiModel sesiModel;
    private Komputer komputer;

    /** Dipanggil PelangganDashboard sebelum FXML dimuat. */
    public void setIdPc(int idPc) {
        this.idPc = idPc;
    }

    @FXML
    protected void initialize() {
        super.initialize();
        komputerModel = new KomputerModel(db);
        sesiModel = new SesiModel(db);

        komputer = komputerModel.findById(idPc);
        if (komputer == null) {
            showAlert(Alert.AlertType.ERROR, "Komputer tidak ditemukan.");
            buka("/fxml/pelanggan/PelangganDashboard.fxml");
            return;
        }

        namaPcLabel.setText(komputer.getNamaPc());
        statusLabel.setText(komputer.getStatus());
        // setAll mengubah scene graph; saat initialize dijalankan dari non-FX
        // thread (integration test), bungkus dengan runLater.
        if (javafx.application.Platform.isFxApplicationThread()) {
            statusLabel.getStyleClass().setAll("badge-" + komputer.getStatus());
        } else {
            javafx.application.Platform.runLater(() ->
                    statusLabel.getStyleClass().setAll("badge-" + komputer.getStatus()));
        }
        spekLabel.setText(komputer.getSpesifikasi());
        tarifLabel.setText("Rp " + komputer.getTarifPerJam().toBigInteger() + " / jam");

        durasiBox.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5, 6));
        // Tampilan sesuai wireframe: "1 Jam", "2 Jam", ...
        durasiBox.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(Integer jam) {
                return jam == null ? "" : jam + " Jam";
            }

            @Override
            public Integer fromString(String s) {
                return s == null || s.isBlank() ? null
                        : Integer.parseInt(s.replaceAll("\\D+", ""));
            }
        });
        durasiBox.setValue(1);
        durasiBox.setOnAction(e -> hitungPerkiraan());
        hitungPerkiraan();
    }

    private void hitungPerkiraan() {
        int jam = durasiBox.getValue() == null ? 1 : durasiBox.getValue();
        BigDecimal total = komputer.getTarifPerJam()
                .multiply(BigDecimal.valueOf(jam));
        perkiraanLabel.setText("Perkiraan total: Rp " + total.toBigInteger()
                + " (" + jam + " jam)");
    }

    @FXML
    private void handleSewa() {
        // Jangan buat sesi baru bila masih ada yang berjalan.
        if (sesiModel.sesiBerjalan(SessionManager.getCurrentUserId()) != null) {
            showAlert(Alert.AlertType.WARNING,
                    "Kamu masih punya sesi berjalan. Akhiri dulu lewat tombol Selesai.");
            return;
        }
        if (!"tersedia".equals(komputer.getStatus())) {
            showAlert(Alert.AlertType.WARNING, "Komputer ini sedang tidak tersedia.");
            return;
        }

        int jam = durasiBox.getValue() == null ? 1 : durasiBox.getValue();

        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
        konfirmasi.setTitle("Konfirmasi Sewa");
        konfirmasi.setHeaderText(null);
        konfirmasi.setContentText("Sewa " + komputer.getNamaPc() + " selama " + jam
                + " jam?\nPerkiraan total: Rp " + perkiraanLabel.getText().replaceAll("\\D+", ""));
        Optional<ButtonType> hasil = konfirmasi.showAndWait();
        if (hasil.isEmpty() || hasil.get() != ButtonType.OK) return;

        int idSesi = sesiModel.mulaiSewa(SessionManager.getCurrentUserId(), idPc, jam);
        if (idSesi > 0) {
            showAlert(Alert.AlertType.INFORMATION,
                    "Berhasil! Sesi #" + idSesi + " dimulai.\nSelesaikan lewat tombol Selesai di beranda.");
            buka("/fxml/pelanggan/Riwayat.fxml");
        } else {
            showAlert(Alert.AlertType.ERROR, "Gagal membuat sesi penyewaan.");
        }
    }
}
