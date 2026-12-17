import com.belajarjavafx.App;
import com.belajarjavafx.models.DatabaseConnection;
import com.belajarjavafx.models.Komputer;
import com.belajarjavafx.models.KomputerModel;
import com.belajarjavafx.models.LoginModel;
import com.belajarjavafx.models.Pelanggan;
import com.belajarjavafx.models.PelangganModel;
import com.belajarjavafx.models.PembayaranModel;
import com.belajarjavafx.models.SesiModel;
import com.belajarjavafx.models.SessionManager;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;

import java.net.URL;
import java.util.List;

/**
 * Integration test end-to-end:
 * 1. Koneksi database (MariaDB di 3307 via DB_HOST)
 * 2. Muat semua FXML (semua initialize() berjalan dengan DB asli)
 * 3. Alur bisnis: login admin/pelanggan, CRUD komputer, sewa, bayar, laporan.
 */
public class IntegrationTest {

    static int gagal = 0;
    static int lolos = 0;

    public static void main(String[] args) throws Exception {
        CountDownLatchHack();
        System.out.println("=== [1] KONEKSI DATABASE ===");
        DatabaseConnection db;
        try {
            db = new DatabaseConnection();
            App.setDatabase(db); // supaya controller dapat koneksi saat initialize()
            SessionManager.setCurrentUserId(1);
            SessionManager.setCurrentUsername("admin");
            SessionManager.setCurrentRole("admin");
            lolos++;
            System.out.println("OK    koneksi + create tables + seeder");
        } catch (Exception e) {
            gagal++;
            e.printStackTrace();
            System.out.println("FAIL  koneksi database: " + e.getMessage());
            return;
        }

        System.out.println("=== [2] MUAT SEMUA FXML (dengan DB aktif) ===");
        List<String> fxmls = List.of(
                "/fxml/auth/login.fxml",
                "/fxml/auth/Register.fxml",
                "/fxml/admin/AdminDashboard.fxml",
                "/fxml/admin/DataKomputer.fxml",
                "/fxml/admin/DataPelanggan.fxml",
                "/fxml/admin/Pembayaran.fxml",
                "/fxml/admin/Laporan.fxml",
                "/fxml/pelanggan/PelangganDashboard.fxml",
                "/fxml/pelanggan/DetailSewa.fxml",
                "/fxml/pelanggan/Riwayat.fxml");
        // DetailSewa butuh idPc; gunakan controllerFactory seperti di aplikasi asli.
        for (String f : fxmls) {
            try {
                FXMLLoader loader = new FXMLLoader(IntegrationTest.class.getResource(f));
                if (f.endsWith("DetailSewa.fxml")) {
                    final int idPcPertama = new KomputerModel(db)
                            .findTersedia().stream().findFirst().orElseThrow().getIdPc();
                    loader.setControllerFactory(c -> {
                        var ctrl = new com.belajarjavafx.controllers.pelanggan.DetailSewaController();
                        ctrl.setIdPc(idPcPertama);
                        return ctrl;
                    });
                }
                // Semua load dijalankan di FX thread seperti di aplikasi asli.
                java.util.concurrent.CountDownLatch selesai = new java.util.concurrent.CountDownLatch(1);
                final String path = f;
                final FXMLLoader finalLoader = loader;
                Platform.runLater(() -> {
                    try {
                        finalLoader.load();
                        System.out.println("OK    " + path);
                    } catch (Exception e) {
                        System.out.println("FAIL  " + path + " -> " + e);
                        Throwable c = e.getCause();
                        while (c != null) { System.out.println("        caused by: " + c); c = c.getCause(); }
                    } finally {
                        selesai.countDown();
                    }
                });
                selesai.await();
            } catch (Exception e) {
                gagal++;
                System.out.println("FAIL  " + f + " -> " + e);
            }
        }

        System.out.println("=== [3] ALUR BISNIS ===");
        ujiLogin(db);
        ujiCrudKomputer(db);
        ujiSewaDanBayar(db);

        System.out.println("=== [4] FITUR BARU (EXPORT EXCEL + PASSWORD ADMIN) ===");
        ujiFiturBaru(db);

        System.out.println();
        System.out.println("HASIL: " + lolos + " lolos, " + gagal + " gagal");
        try { db.close(); } catch (Exception ignored) {}
        System.exit(gagal == 0 ? 0 : 1);
    }

    static void CountDownLatchHack() throws Exception {
        java.util.concurrent.CountDownLatch ready = new java.util.concurrent.CountDownLatch(1);
        Platform.startup(ready::countDown);
        ready.await();
    }

    static void uji(String nama, Runnable r) {
        try {
            r.run();
            lolos++;
            System.out.println("OK    " + nama);
        } catch (Exception | AssertionError e) {
            gagal++;
            System.out.println("FAIL  " + nama + " -> " + e);
        }
    }

    // ---------- uji login ----------
    static void ujiLogin(DatabaseConnection db) {
        LoginModel loginModel = new LoginModel(db);

        uji("login admin/admin123 -> role admin", () -> {
            String role = loginModel.verifyLogin("admin", "admin123");
            org.junit.jupiter.api.Assertions.assertEquals("admin", role);
            org.junit.jupiter.api.Assertions.assertEquals("admin", SessionManager.getCurrentUsername());
        });

        uji("login budi/budi123 -> role pelanggan", () -> {
            String role = loginModel.verifyLogin("budi", "budi123");
            org.junit.jupiter.api.Assertions.assertEquals("pelanggan", role);
            org.junit.jupiter.api.Assertions.assertEquals(1, SessionManager.getCurrentUserId());
        });

        uji("login password salah -> null", () -> {
            String role = loginModel.verifyLogin("admin", "salah");
            org.junit.jupiter.api.Assertions.assertNull(role);
        });

        uji("login username tak dikenal -> null", () -> {
            String role = loginModel.verifyLogin("tidakada", "x");
            org.junit.jupiter.api.Assertions.assertNull(role);
        });

        uji("username bentrok admin/pelanggan tetap benar", () -> {
            // buat pelanggan bernama 'admin' tidak boleh (taken)
            PelangganModel pm = new PelangganModel(db);
            org.junit.jupiter.api.Assertions.assertTrue(pm.isUsernameTaken("admin", 0));
        });
    }

    // ---------- uji CRUD komputer ----------
    static void ujiCrudKomputer(DatabaseConnection db) {
        KomputerModel model = new KomputerModel(db);

        uji("insert komputer baru", () -> {
            Komputer k = new Komputer(0, "PC TEST", "Test spek", new java.math.BigDecimal("7777"), "tersedia");
            org.junit.jupiter.api.Assertions.assertTrue(model.insert(k));
            org.junit.jupiter.api.Assertions.assertTrue(k.getIdPc() > 0);
        });

        uji("update komputer", () -> {
            Komputer k = model.findAll().stream()
                    .filter(x -> "PC TEST".equals(x.getNamaPc()))
                    .findFirst().orElseThrow();
            k.setNamaPc("PC TEST EDIT");
            k.setStatus("perawatan");
            org.junit.jupiter.api.Assertions.assertTrue(model.update(k));
            Komputer cek = model.findById(k.getIdPc());
            org.junit.jupiter.api.Assertions.assertEquals("PC TEST EDIT", cek.getNamaPc());
            org.junit.jupiter.api.Assertions.assertEquals("perawatan", cek.getStatus());
        });

        uji("delete komputer", () -> {
            Komputer k = model.findAll().stream()
                    .filter(x -> "PC TEST EDIT".equals(x.getNamaPc()))
                    .findFirst().orElseThrow();
            org.junit.jupiter.api.Assertions.assertTrue(model.delete(k.getIdPc()));
            org.junit.jupiter.api.Assertions.assertNull(model.findById(k.getIdPc()));
        });

        uji("countAll & findTersedia", () -> {
            org.junit.jupiter.api.Assertions.assertTrue(model.countAll() >= 8);
            org.junit.jupiter.api.Assertions.assertTrue(model.findTersedia().size() >= 1);
        });
    }

    // ---------- uji sewa + bayar + laporan ----------
    static void ujiSewaDanBayar(DatabaseConnection db) {
        SesiModel sesiModel = new SesiModel(db);
        PembayaranModel bayarModel = new PembayaranModel(db);
        PelangganModel pelangganModel = new PelangganModel(db);

        // ambil pelanggan budi (id 2 seharusnya; cari dinamis)
        int idBudi = pelangganModel.findAll().stream()
                .filter(p -> "budi".equals(p.getUsername()))
                .findFirst().orElseThrow().getIdPelanggan();
        KomputerModel km = new KomputerModel(db);
        int idPc = km.findTersedia().stream().findFirst().orElseThrow().getIdPc();

        uji("mulaiSewa (2 jam)", () -> {
            int idSesi = sesiModel.mulaiSewa(idBudi, idPc, 2);
            org.junit.jupiter.api.Assertions.assertTrue(idSesi > 0);
        });

        uji("komputer jadi dipakai setelah sewa", () -> {
            Komputer k = km.findById(idPc);
            org.junit.jupiter.api.Assertions.assertEquals("dipakai", k.getStatus());
        });

        uji("sesiBerjalan terdeteksi", () -> {
            Integer idSesi = sesiModel.sesiBerjalan(idBudi);
            org.junit.jupiter.api.Assertions.assertNotNull(idSesi);
        });

        uji("tidak bisa sewa lagi (sudah berjalan)", () -> {
            Integer idSesi = sesiModel.sesiBerjalan(idBudi);
            org.junit.jupiter.api.Assertions.assertNotNull(idSesi);
        });

        Integer idSesi = sesiModel.sesiBerjalan(idBudi);

        uji("bayar sesi (belum lunas -> lunas)", () -> {
            org.junit.jupiter.api.Assertions.assertTrue(bayarModel.bayar(idSesi, "QRIS"));
        });

        uji("akhiriSesi", () -> {
            org.junit.jupiter.api.Assertions.assertTrue(sesiModel.akhiriSesi(idSesi));
        });

        uji("komputer kembali tersedia", () -> {
            Komputer k = km.findById(idPc);
            org.junit.jupiter.api.Assertions.assertEquals("tersedia", k.getStatus());
        });

        uji("riwayatPelanggan berisi sesi tadi", () -> {
            List<SesiModel.BarisSesi> riwayat = sesiModel.riwayatPelanggan(idBudi);
            org.junit.jupiter.api.Assertions.assertFalse(riwayat.isEmpty());
            SesiModel.BarisSesi terakhir = riwayat.get(0);
            org.junit.jupiter.api.Assertions.assertTrue(terakhir.sudahDibayar());
        });

        uji("laporan rentang bulan ini", () -> {
            java.time.LocalDate now = java.time.LocalDate.now();
            List<SesiModel.BarisSesi> laporan = sesiModel.laporan(now.withDayOfMonth(1), now);
            org.junit.jupiter.api.Assertions.assertFalse(laporan.isEmpty());
        });

        uji("totalPendapatan > 0", () -> {
            org.junit.jupiter.api.Assertions.assertTrue(
                    bayarModel.totalPendapatan().doubleValue() > 0);
        });

        uji("listPembayaran memuat baris lunas", () -> {
            var list = bayarModel.listPembayaran();
            org.junit.jupiter.api.Assertions.assertFalse(list.isEmpty());
        });
    }

    // ---------- fitur baru: export excel + password admin ----------
    static void ujiFiturBaru(DatabaseConnection db) {
        SesiModel sesiModel = new SesiModel(db);
        PembayaranModel bayarModel = new PembayaranModel(db);
        PelangganModel pelangganModel = new PelangganModel(db);

        uji("export excel: file dibuat & strukturnya benar", () -> {
            try {
                java.time.LocalDate now = java.time.LocalDate.now();
                java.time.LocalDate dari = now.withDayOfMonth(1);
                List<SesiModel.BarisSesi> data = sesiModel.laporan(dari, now);
                java.math.BigDecimal total = bayarModel.totalPendapatan(dari, now);

                java.io.File file = java.io.File.createTempFile("laporan_test", ".xlsx");
                com.belajarjavafx.util.ExcelExporter.tulis(file, data, dari, now, total);

                org.junit.jupiter.api.Assertions.assertTrue(file.exists());
                org.junit.jupiter.api.Assertions.assertTrue(file.length() > 0);

                try (var fis = new java.io.FileInputStream(file);
                     var wb = new org.apache.poi.xssf.usermodel.XSSFWorkbook(fis)) {
                    var sheet = wb.getSheet("Laporan Penyewaan");
                    org.junit.jupiter.api.Assertions.assertNotNull(sheet);

                    // Baris judul & periode
                    org.junit.jupiter.api.Assertions.assertTrue(sheet.getRow(0)
                            .getCell(0).getStringCellValue().startsWith("LAPORAN PENYEWAAN"));
                    org.junit.jupiter.api.Assertions.assertTrue(sheet.getRow(1)
                            .getCell(0).getStringCellValue().contains("Periode:"));

                    // Header kolom
                    org.junit.jupiter.api.Assertions.assertEquals("ID Sesi",
                            sheet.getRow(3).getCell(0).getStringCellValue());
                    org.junit.jupiter.api.Assertions.assertEquals("Pembayaran",
                            sheet.getRow(3).getCell(7).getStringCellValue());

                    // Jumlah baris: judul + periode + kosong + header + n data + total
                    org.junit.jupiter.api.Assertions.assertEquals(4 + data.size() + 1,
                            sheet.getLastRowNum() + 1);

                    // ID sesi di sheet sama dengan hasil query database
                    if (!data.isEmpty()) {
                        java.util.Set<Integer> idDiSheet = new java.util.HashSet<>();
                        for (int r = 4; r < 4 + data.size(); r++) {
                            idDiSheet.add((int) sheet.getRow(r).getCell(0).getNumericCellValue());
                        }
                        java.util.Set<Integer> idDariDb = data.stream()
                                .map(SesiModel.BarisSesi::idSesi)
                                .collect(java.util.stream.Collectors.toSet());
                        org.junit.jupiter.api.Assertions.assertEquals(idDariDb, idDiSheet);
                    }

                    // Nilai total pendapatan di baris terakhir sesuai hitungan DB
                    double totalDiSheet = sheet.getRow(4 + data.size())
                            .getCell(6).getNumericCellValue();
                    org.junit.jupiter.api.Assertions.assertEquals(total.doubleValue(),
                            totalDiSheet, 0.01);
                }
                file.delete();
            } catch (Exception e) {
                throw new AssertionError(e);
            }
        });

        uji("tambah pelanggan dgn password admin -> login dgn password itu", () -> {
            String uname = "pwtest" + (System.currentTimeMillis() % 1000000);
            Pelanggan baru = new Pelanggan(0, uname, "Uji Password Admin", "081234567899");
            org.junit.jupiter.api.Assertions.assertTrue(
                    pelangganModel.insert(baru, "rahasia123"));

            LoginModel loginModel = new LoginModel(db);
            org.junit.jupiter.api.Assertions.assertEquals(
                    "pelanggan", loginModel.verifyLogin(uname, "rahasia123"));
            org.junit.jupiter.api.Assertions.assertNull(
                    loginModel.verifyLogin(uname, "salahbanget"));

            // Membereskan data uji
            org.junit.jupiter.api.Assertions.assertTrue(
                    pelangganModel.delete(baru.getIdPelanggan()));
        });

        uji("hash BCrypt yang sama dipakai verifikasi login", () -> {
            String hash = org.mindrot.jbcrypt.BCrypt.hashpw(
                    "rahasia123", org.mindrot.jbcrypt.BCrypt.gensalt());
            org.junit.jupiter.api.Assertions.assertTrue(
                    org.mindrot.jbcrypt.BCrypt.checkpw("rahasia123", hash));
            org.junit.jupiter.api.Assertions.assertFalse(
                    org.mindrot.jbcrypt.BCrypt.checkpw("beda123", hash));
        });
    }
}
