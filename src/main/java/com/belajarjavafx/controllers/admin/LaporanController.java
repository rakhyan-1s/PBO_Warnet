package com.belajarjavafx.controllers.admin;

import com.belajarjavafx.models.PembayaranModel;
import com.belajarjavafx.models.SesiModel;
import com.belajarjavafx.util.ExcelExporter;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class LaporanController extends AdminController {

    private static final DateTimeFormatter FORMAT_WAKTU =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    @FXML private javafx.scene.control.DatePicker dariPicker, sampaiPicker;
    @FXML private Label labelTotal;
    @FXML private TableView<SesiModel.BarisSesi> tabelLaporan;
    @FXML private TableColumn<SesiModel.BarisSesi, String> kolNama, kolPc, kolMulai,
            kolDurasi, kolStatus, kolTotal, kolBayar;
    @FXML private TableColumn<SesiModel.BarisSesi, Number> kolId;

    private SesiModel sesiModel;
    private PembayaranModel pembayaranModel;

    @FXML
    protected void initialize() {
        super.initialize();
        sesiModel = new SesiModel(db);
        pembayaranModel = new PembayaranModel(db);

        // Default: bulan berjalan
        LocalDate sekarang = LocalDate.now();
        dariPicker.setValue(sekarang.withDayOfMonth(1));
        sampaiPicker.setValue(sekarang);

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
        kolStatus.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("status"));
        kolTotal.setCellValueFactory(v -> new SimpleStringProperty("Rp " + v.getValue().total()));
        kolBayar.setCellValueFactory(v -> new SimpleStringProperty(
                v.getValue().sudahDibayar() ? "Lunas" : "Belum"));
    }

    private void muatData() {
        LocalDate dari = dariPicker.getValue();
        LocalDate sampai = sampaiPicker.getValue();

        if (dari == null || sampai == null) {
            showAlert(Alert.AlertType.WARNING, "Pilih tanggal awal dan akhir dulu.");
            return;
        }
        if (dari.isAfter(sampai)) {
            showAlert(Alert.AlertType.WARNING, "Tanggal awal tidak boleh lewat dari tanggal akhir.");
            return;
        }

        List<SesiModel.BarisSesi> data = sesiModel.laporan(dari, sampai);
        tabelLaporan.setItems(FXCollections.observableArrayList(data));
        labelTotal.setText("Rp " + pembayaranModel.totalPendapatan(dari, sampai).toBigInteger());
    }

    @FXML
    private void handleCari() {
        muatData();
    }

    /** Ekspor laporan sesuai filter ke file Excel (.xlsx). */
    @FXML
    private void handleExport() {
        LocalDate dari = dariPicker.getValue();
        LocalDate sampai = sampaiPicker.getValue();

        if (dari == null || sampai == null) {
            showAlert(Alert.AlertType.WARNING, "Pilih tanggal awal dan akhir dulu.");
            return;
        }
        if (dari.isAfter(sampai)) {
            showAlert(Alert.AlertType.WARNING, "Tanggal awal tidak boleh lewat dari tanggal akhir.");
            return;
        }

        // Data diambil ulang dari database MySQL sesuai filter yang dipilih.
        List<SesiModel.BarisSesi> data = sesiModel.laporan(dari, sampai);
        BigDecimal total = pembayaranModel.totalPendapatan(dari, sampai);

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Simpan Laporan Excel");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("File Excel (*.xlsx)", "*.xlsx"));
        chooser.setInitialFileName("Laporan_Penyewaan_"
                + dari.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"))
                + "_sd_" + sampai.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"))
                + ".xlsx");

        File tujuan = chooser.showSaveDialog(tabelLaporan.getScene().getWindow());
        if (tujuan == null) return; // pengguna membatalkan dialog

        try {
            ExcelExporter.tulis(tujuan, data, dari, sampai, total);
            showAlert(Alert.AlertType.INFORMATION,
                    "Laporan berhasil diekspor (" + data.size() + " transaksi).\n"
                    + "Tersimpan di: " + tujuan.getAbsolutePath());
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Gagal menyimpan file Excel: " + e.getMessage());
        }
    }
}
