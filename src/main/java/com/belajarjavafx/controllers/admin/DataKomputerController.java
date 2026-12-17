package com.belajarjavafx.controllers.admin;

import com.belajarjavafx.models.Komputer;
import com.belajarjavafx.models.KomputerModel;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.util.Callback;

import java.math.BigDecimal;
import java.util.Optional;

public class DataKomputerController extends AdminController {

    @FXML private TableView<Komputer> tabelKomputer;
    @FXML private TableColumn<Komputer, Number> kolId;
    @FXML private TableColumn<Komputer, String> kolNama, kolSpek, kolStatus;
    @FXML private TableColumn<Komputer, BigDecimal> kolTarif;
    @FXML private TableColumn<Komputer, Void> kolAksi;

    private KomputerModel komputerModel;

    @FXML
    protected void initialize() {
        super.initialize();
        komputerModel = new KomputerModel(db);
        siapkanKolom();
        muatData();
    }

    private void siapkanKolom() {
        kolId.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("idPc"));
        kolNama.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("namaPc"));
        kolSpek.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("spesifikasi"));
        kolTarif.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("tarifPerJam"));
        kolTarif.setCellFactory(col -> new javafx.scene.control.TableCell<>() {
            @Override
            protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "-" : "Rp " + item.toBigInteger());
            }
        });
        kolStatus.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("status"));
        kolStatus.setCellFactory(col -> new javafx.scene.control.TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("badge-tersedia", "badge-dipakai", "badge-perawatan");
                if (empty || item == null) {
                    setText("-");
                } else {
                    setText(item);
                    getStyleClass().add("badge-" + item);
                }
            }
        });
        kolAksi.setCellFactory(buatKolomAksi());
    }

    /** Cell berisi dua tombol kecil: Edit dan Hapus. */
    private Callback<javafx.scene.control.TableColumn<Komputer, Void>, javafx.scene.control.TableCell<Komputer, Void>>
    buatKolomAksi() {
        return col -> new javafx.scene.control.TableCell<>() {
            private final Button editBtn = new Button("Edit");
            private final Button hapusBtn = new Button("Hapus");
            {
                editBtn.getStyleClass().add("mini-button");
                hapusBtn.getStyleClass().add("mini-button, danger-button");
                editBtn.setOnAction(e -> handleEdit(getTableRow().getItem()));
                hapusBtn.setOnAction(e -> handleHapus(getTableRow().getItem()));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    var box = new javafx.scene.layout.HBox(6, editBtn, hapusBtn);
                    setGraphic(box);
                }
            }
        };
    }

    private void muatData() {
        tabelKomputer.setItems(FXCollections.observableArrayList(komputerModel.findAll()));
    }

    @FXML
    private void handleTambah() {
        tampilkanForm(null);
    }

    private void handleEdit(Komputer k) {
        if (k == null) return;
        tampilkanForm(k);
    }

    private void handleHapus(Komputer k) {
        if (k == null) return;

        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
        konfirmasi.setTitle("Hapus Komputer");
        konfirmasi.setHeaderText(null);
        konfirmasi.setContentText("Yakin menghapus " + k.getNamaPc() + "?");
        Optional<ButtonType> hasil = konfirmasi.showAndWait();
        if (hasil.isPresent() && hasil.get() == ButtonType.OK) {
            if (komputerModel.delete(k.getIdPc())) {
                muatData();
            } else {
                showAlert(Alert.AlertType.ERROR, "Gagal menghapus (komputer mungkin sedang dipakai pada sesi).");
            }
        }
    }

    /** Form tambah/edit dalam satu Dialog. */
    private void tampilkanForm(Komputer k) {
        boolean edit = k != null;

        Dialog<Komputer> dialog = new Dialog<>();
        dialog.setTitle(edit ? "Edit Komputer" : "Tambah Komputer");
        dialog.setHeaderText(null);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(20, 20, 10, 20));

        TextField namaField = new TextField();
        namaField.setPromptText("Contoh: PC 09");
        TextField spekField = new TextField();
        spekField.setPromptText("Contoh: Intel i5 | RTX 3050 | RAM 16GB");
        TextField tarifField = new TextField();
        tarifField.setPromptText("Contoh: 5000");
        ComboBox<String> statusBox = new ComboBox<>(FXCollections.observableArrayList("tersedia", "dipakai", "perawatan"));

        if (edit) {
            namaField.setText(k.getNamaPc());
            spekField.setText(k.getSpesifikasi());
            tarifField.setText(k.getTarifPerJam().toBigInteger().toString());
            statusBox.setValue(k.getStatus());
        } else {
            statusBox.setValue("tersedia");
        }

        grid.add(new Label("Nama PC:"), 0, 0);
        grid.add(namaField, 1, 0);
        grid.add(new Label("Spesifikasi:"), 0, 1);
        grid.add(spekField, 1, 1);
        grid.add(new Label("Tarif per Jam (Rp):"), 0, 2);
        grid.add(tarifField, 1, 2);
        grid.add(new Label("Status:"), 0, 3);
        grid.add(statusBox, 1, 3);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    String nama = namaField.getText().trim();
                    String spek = spekField.getText().trim();
                    BigDecimal tarif = new BigDecimal(tarifField.getText().trim());
                    String status = statusBox.getValue();
                    if (nama.isEmpty() || spek.isEmpty()) return null;
                    return new Komputer(edit ? k.getIdPc() : 0, nama, spek, tarif, status);
                } catch (NumberFormatException e) {
                    return null;
                }
            }
            return null;
        });

        Optional<Komputer> hasil = dialog.showAndWait();
        hasil.ifPresent(data -> {
            boolean sukses = edit ? komputerModel.update(data) : komputerModel.insert(data);
            if (sukses) {
                muatData();
            } else {
                showAlert(Alert.AlertType.ERROR, "Gagal menyimpan data komputer.");
            }
        });
    }
}
