package com.belajarjavafx.controllers.pelanggan;

import com.belajarjavafx.models.Komputer;
import com.belajarjavafx.models.KomputerModel;
import com.belajarjavafx.models.PelangganModel;
import com.belajarjavafx.models.SessionManager;
import com.belajarjavafx.models.SesiModel;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Optional;

public class PelangganDashboardController extends PelangganController {

    @FXML private Label sapaanLabel;
    @FXML private FlowPane gridKomputer;
    @FXML private HBox sessionBox;

    private KomputerModel komputerModel;
    private SesiModel sesiModel;

    @FXML
    protected void initialize() {
        super.initialize();
        komputerModel = new KomputerModel(db);
        sesiModel = new SesiModel(db);

        sapaanLabel.setText("Halo, " + SessionManager.getCurrentUsername() + "!");

        tampilkanSesiBerjalan();
        muatKomputer();
    }

    private void tampilkanSesiBerjalan() {
        Integer idSesi = sesiModel.sesiBerjalan(SessionManager.getCurrentUserId());
        if (idSesi != null) {
            sessionBox.setVisible(true);
            sessionBox.setManaged(true);
        }
    }

    private void muatKomputer() {
        gridKomputer.getChildren().clear();
        List<Komputer> daftar = komputerModel.findTersedia();
        for (Komputer k : daftar) {
            gridKomputer.getChildren().add(buatKartu(k));
        }
        if (daftar.isEmpty()) {
            gridKomputer.getChildren().add(
                    new Label("Belum ada komputer tersedia. Coba lagi nanti."));
        }
    }

    /** Kartu satu komputer; klik -> buka halaman detail sewa. */
    private VBox buatKartu(Komputer k) {
        VBox kartu = new VBox(8);
        kartu.getStyleClass().add("pc-card");
        kartu.setPadding(new Insets(16, 16, 16, 16));
        kartu.setPrefWidth(260);

        Label nama = new Label(k.getNamaPc());
        nama.getStyleClass().add("pc-name");

        Label spek = new Label(k.getSpesifikasi());
        spek.getStyleClass().add("pc-spec");
        spek.setWrapText(true);

        Label tarif = new Label("Rp " + k.getTarifPerJam().toBigInteger() + " / jam");
        tarif.getStyleClass().add("pc-price");

        Button sewa = new Button("Sewa Sekarang");
        sewa.getStyleClass().add("primary-button");
        sewa.setMaxWidth(Double.MAX_VALUE);
        sewa.setOnAction(e -> bukaSewa(k));

        kartu.getChildren().addAll(nama, spek, tarif, sewa);
        return kartu;
    }

    private void bukaSewa(Komputer k) {
        try {
            javafx.fxml.FXMLLoader loader =
                    new javafx.fxml.FXMLLoader(com.belajarjavafx.App.class.getResource(
                            "/fxml/pelanggan/DetailSewa.fxml"));
            // Kirim id komputer ke controller tujuan.
            loader.setControllerFactory(c -> {
                DetailSewaController ctrl = new DetailSewaController();
                ctrl.setIdPc(k.getIdPc());
                return ctrl;
            });

            javafx.scene.Scene scene = new javafx.scene.Scene(loader.load(), 960, 640);
            java.net.URL css = com.belajarjavafx.App.class.getResource("/css/app.css");
            if (css != null) scene.getStylesheets().add(css.toExternalForm());

            var stage = (javafx.stage.Stage) rootPane.getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Gagal membuka detail sewa: " + e.getMessage());
        }
    }

    @FXML
    private void handleSelesai() {
        Integer idSesi = sesiModel.sesiBerjalan(SessionManager.getCurrentUserId());
        if (idSesi == null) return;

        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
        konfirmasi.setTitle("Selesai Bermain");
        konfirmasi.setHeaderText(null);
        konfirmasi.setContentText("Akhiri sesi #" + idSesi + " dan tandai komputer tersedia kembali?");
        Optional<ButtonType> hasil = konfirmasi.showAndWait();
        if (hasil.isPresent() && hasil.get() == ButtonType.OK) {
            if (sesiModel.akhiriSesi(idSesi)) {
                showAlert(Alert.AlertType.INFORMATION,
                        "Sesi diselesaikan. Silakan lakukan pembayaran di kasir.");
                buka("/fxml/pelanggan/Riwayat.fxml");
            } else {
                showAlert(Alert.AlertType.ERROR, "Gagal mengakhiri sesi.");
            }
        }
    }
}
