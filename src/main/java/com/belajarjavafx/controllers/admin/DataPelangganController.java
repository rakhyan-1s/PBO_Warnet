package com.belajarjavafx.controllers.admin;

import com.belajarjavafx.models.Pelanggan;
import com.belajarjavafx.models.PelangganModel;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.util.Callback;

import java.util.Optional;

public class DataPelangganController extends AdminController {

    @FXML private TableView<Pelanggan> tabelPelanggan;
    @FXML private TableColumn<Pelanggan, Number> kolId;
    @FXML private TableColumn<Pelanggan, String> kolNama, kolUsername, kolNoHp;
    @FXML private TableColumn<Pelanggan, Void> kolAksi;

    private PelangganModel pelangganModel;

    @FXML
    protected void initialize() {
        super.initialize();
        pelangganModel = new PelangganModel(db);
        siapkanKolom();
        muatData();
    }

    private void siapkanKolom() {
        kolId.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("idPelanggan"));
        kolNama.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("nama"));
        kolUsername.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("username"));
        kolNoHp.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("noHp"));
        kolAksi.setCellFactory(buatKolomAksi());
    }

    private Callback<TableColumn<Pelanggan, Void>, javafx.scene.control.TableCell<Pelanggan, Void>>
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
        tabelPelanggan.setItems(FXCollections.observableArrayList(pelangganModel.findAll()));
    }

    @FXML
    private void handleTambah() {
        tampilkanForm(null);
    }

    private void handleEdit(Pelanggan p) {
        if (p == null) return;
        tampilkanForm(p);
    }

    private void handleHapus(Pelanggan p) {
        if (p == null) return;

        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
        konfirmasi.setTitle("Hapus Pelanggan");
        konfirmasi.setHeaderText(null);
        konfirmasi.setContentText("Yakin menghapus pelanggan " + p.getNama() + "?");
        Optional<ButtonType> hasil = konfirmasi.showAndWait();
        if (hasil.isPresent() && hasil.get() == ButtonType.OK) {
            if (pelangganModel.delete(p.getIdPelanggan())) {
                muatData();
            } else {
                showAlert(Alert.AlertType.ERROR, "Gagal menghapus (pelanggan mungkin punya riwayat sesi).");
            }
        }
    }

    /**
     * Form tambah/edit pelanggan.
     * Mode tambah: admin menentukan password awal (+ konfirmasi & show/hide).
     * Mode edit: password tidak diubah (tetap yang lama).
     */
    private void tampilkanForm(Pelanggan p) {
        boolean edit = p != null;

        Dialog<Pelanggan> dialog = new Dialog<>();
        dialog.setTitle(edit ? "Edit Pelanggan" : "Tambah Pelanggan");
        dialog.setHeaderText(null);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(20, 20, 10, 20));

        TextField namaField = new TextField();
        namaField.setPromptText("Nama lengkap");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Username untuk login");
        TextField noHpField = new TextField();
        noHpField.setPromptText("08xxxxxxxxxx");

        // Pasangan field password: versi tersembunyi (•••) dan versi terlihat.
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password awal pelanggan (min. 6 karakter)");
        TextField passwordVisible = new TextField();
        passwordVisible.setPromptText(passwordField.getPromptText());
        passwordVisible.setVisible(false);
        passwordVisible.setManaged(false);

        PasswordField konfirmasiField = new PasswordField();
        konfirmasiField.setPromptText("Ulangi password yang sama");
        TextField konfirmasiVisible = new TextField();
        konfirmasiVisible.setPromptText(konfirmasiField.getPromptText());
        konfirmasiVisible.setVisible(false);
        konfirmasiVisible.setManaged(false);

        CheckBox tampilkanCheck = new CheckBox("Tampilkan password");
        tampilkanCheck.setOnAction(e -> {
            boolean lihat = tampilkanCheck.isSelected();
            if (lihat) {
                // Pindahkan teks ke field terlihat agar tidak hilang.
                passwordVisible.setText(passwordField.getText());
                konfirmasiVisible.setText(konfirmasiField.getText());
            } else {
                // Pindahkan kembali ke field tersembunyi.
                passwordField.setText(passwordVisible.getText());
                konfirmasiField.setText(konfirmasiVisible.getText());
            }

            passwordField.setVisible(!lihat);
            passwordField.setManaged(!lihat);
            passwordVisible.setVisible(lihat);
            passwordVisible.setManaged(lihat);

            konfirmasiField.setVisible(!lihat);
            konfirmasiField.setManaged(!lihat);
            konfirmasiVisible.setVisible(lihat);
            konfirmasiVisible.setManaged(lihat);
        });

        if (edit) {
            namaField.setText(p.getNama());
            usernameField.setText(p.getUsername());
            noHpField.setText(p.getNoHp() == null ? "" : p.getNoHp());
        }

        grid.add(new Label("Nama:"), 0, 0);
        grid.add(namaField, 1, 0);
        grid.add(new Label("Username:"), 0, 1);
        grid.add(usernameField, 1, 1);
        grid.add(new Label("No. HP:"), 0, 2);
        grid.add(noHpField, 1, 2);

        if (!edit) {
            grid.add(new Label("Password:"), 0, 3);
            grid.add(passwordField, 1, 3);
            grid.add(passwordVisible, 1, 3);
            grid.add(new Label("Konfirmasi:"), 0, 4);
            grid.add(konfirmasiField, 1, 4);
            grid.add(konfirmasiVisible, 1, 4);
            grid.add(tampilkanCheck, 1, 5);
        }

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // Ambil password dari field yang sedang tampil (sembunyi/terlihat).
        // Dipanggil hanya pada mode tambah.
        final java.util.function.Supplier<String> passwordAktif = () ->
                tampilkanCheck.isSelected() ? passwordVisible.getText() : passwordField.getText();
        final java.util.function.Supplier<String> konfirmasiAktif = () ->
                tampilkanCheck.isSelected() ? konfirmasiVisible.getText() : konfirmasiField.getText();

        if (!edit) {
            // Validasi saat OK ditekan; kalau salah, dialog tetap terbuka
            // agar input tidak hilang.
            Button okBtn = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
            okBtn.addEventFilter(ActionEvent.ACTION, ev -> {
                String pesan = validasiPassword(passwordAktif.get(), konfirmasiAktif.get());
                if (pesan != null) {
                    ev.consume();
                    showAlert(Alert.AlertType.WARNING, pesan);
                }
            });
        }

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                String nama = namaField.getText().trim();
                String username = usernameField.getText().trim();
                String noHp = noHpField.getText().trim();
                if (nama.isEmpty() || username.isEmpty()) return null;
                return new Pelanggan(edit ? p.getIdPelanggan() : 0, username, nama, noHp);
            }
            return null;
        });

        Optional<Pelanggan> hasil = dialog.showAndWait();
        hasil.ifPresent(data -> {
            // Cek bentrok username (kecuali dirinya sendiri)
            if (pelangganModel.isUsernameTaken(data.getUsername(), data.getIdPelanggan())) {
                showAlert(Alert.AlertType.WARNING, "Username sudah dipakai akun lain.");
                return;
            }
            boolean sukses = edit
                    ? pelangganModel.update(data)
                    : pelangganModel.insert(data, passwordAktif.get());
            if (sukses) {
                if (!edit) {
                    showAlert(Alert.AlertType.INFORMATION,
                            "Pelanggan berhasil ditambahkan.\n"
                            + "Username: " + data.getUsername() + "\n"
                            + "Password awal: " + passwordAktif.get());
                }
                muatData();
            } else {
                showAlert(Alert.AlertType.ERROR, "Gagal menyimpan data pelanggan.");
            }
        });
    }

    /**
     * Validasi password awal dari admin. Mengembalikan pesan kesalahan,
     * atau null jika valid. Aturan sama dengan halaman register: minimal
     * 6 karakter, dan konfirmasi harus sama.
     */
    private String validasiPassword(String password, String konfirmasi) {
        if (password == null || password.isEmpty()) {
            return "Password wajib diisi.";
        }
        if (password.length() < 6) {
            return "Password minimal 6 karakter.";
        }
        if (!password.equals(konfirmasi)) {
            return "Password dan konfirmasi password tidak sama.";
        }
        return null;
    }
}
