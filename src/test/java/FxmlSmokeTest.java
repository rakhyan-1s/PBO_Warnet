import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import java.net.URL;
import java.util.List;
import java.util.concurrent.CountDownLatch;

/**
 * Smoke test: memuat semua FXML dengan FXMLLoader.
 * Kalau fx:id / onAction / controller salah, load() melempar exception.
 * JavaFX toolkit di-initialize lewat JFXPanel + Platform.startup.
 */
public class FxmlSmokeTest {

    public static void main(String[] args) throws Exception {
        // Inisialisasi JavaFX toolkit (headless tapi cukup untuk FXML).
        CountDownLatch ready = new CountDownLatch(1);
        Platform.startup(() -> ready.countDown());
        ready.await();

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

        final int[] gagal = {0};
        for (String f : fxmls) {
            try {
                URL url = FxmlSmokeTest.class.getResource(f);
                if (url == null) {
                    System.out.println("MISS  " + f + " (tidak ada di classpath)");
                    gagal[0]++;
                    continue;
                }
                FXMLLoader loader = new FXMLLoader(url);
                loader.load();
                System.out.println("OK    " + f);
            } catch (Exception e) {
                gagal[0]++;
                System.out.println("FAIL  " + f + " -> " + e);
                Throwable cause = e.getCause();
                while (cause != null) {
                    System.out.println("        caused by: " + cause);
                    cause = cause.getCause();
                }
            }
        }
        System.out.println(gagal[0] == 0 ? "SEMUA FXML OK" : ("ADA " + gagal[0] + " FXML GAGAL"));
        Platform.exit();
        System.exit(gagal[0] == 0 ? 0 : 1);
    }
}
