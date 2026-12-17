# VOID NET — Sistem Informasi Warnet

Aplikasi desktop **JavaFX** untuk manajemen warnet: login multi-role (admin & pelanggan),
CRUD komputer, CRUD pelanggan, penyewaan, pembayaran, dan laporan dengan ekspor Excel.
Dibangun dengan Java 25, JavaFX 25, MySQL/MariaDB, HikariCP, BCrypt, dan Apache POI.

## Fitur

| Role | Halaman | Keterangan |
| --- | --- | --- |
| Umum | Login, Register | Password di-hash BCrypt; toggle lihat password |
| Admin | Dashboard | Kartu statistik (total komputer, pelanggan, sesi, pendapatan) + aktivitas terbaru |
| Admin | Data Komputer | Tambah/Edit/Hapus komputer (nama, spesifikasi, tarif/jam, status) |
| Admin | Data Pelanggan | Tambah/Edit/Hapus pelanggan; saat tambah, admin menentukan password awal (min. 6 karakter, ada konfirmasi & toggle tampilkan) |
| Admin | Pembayaran | Daftar sesi + tombol Bayar (Tunai/QRIS/E-Wallet) |
| Admin | Laporan | Filter tanggal awal-akhir, total pendapatan, **Export Excel (.xlsx)** via Apache POI |
| Pelanggan | Beranda | Grid kartu komputer tersedia |
| Pelanggan | Detail Penyewaan | Spesifikasi + pilih durasi (1-6 jam) + perkiraan biaya |
| Pelanggan | Riwayat | Riwayat semua penyewaan + status bayar |
| Semua | Navigasi | Full screen & ukuran jendela tetap saat berpindah halaman (Stage + Scene yang sama, isi ditukar via `setRoot`) |

> **Export Excel**: tombol "Export Excel" di halaman Laporan menyimpan file `.xlsx`
> berisi judul laporan, periode filter, tabel bergaya (header ungu, border, baris zebra),
> format tanggal & angka, dan baris total pendapatan — semuanya dari data database,
> dengan dialog pilih lokasi simpan.

## Prasyarat

- **JDK 25** (disarankan; minimal harus sama dengan `maven.compiler.release`)
- **Maven 3.8+**
- **MySQL 8** atau **MariaDB 10.x** yang berjalan di `localhost:3306`
  - user `root`, password kosong (default), atau atur lewat env var di bawah

## Setup Database

Database **tidak perlu dibuat manual**. Saat aplikasi start, otomatis:

1. `CREATE DATABASE IF NOT EXISTS sistem_informasi_warnet`
2. Membuat tabel: `admin`, `pelanggan`, `komputer`, `sesi`, `pembayaran` (bila belum ada)
3. Menambah kolom baru pada database lama (bila upgrade dari versi sebelumnya)
4. Mengisi data awal bila tabel kosong (seeder)

### Akun demo (hasil seeder)

| Username | Password | Role |
| --- | --- | --- |
| `admin` | `admin123` | Admin |
| `budi` | `budi123` | Pelanggan |

### Kredensial kustom (opsional)

Kalau MySQL kamu tidak pakai `root` tanpa password, set environment variable
sebelum menjalankan aplikasi:

```bash
export DB_HOST="jdbc:mysql://localhost:3306"   # default
export DB_USER="root"                          # default
export DB_PASSWORD=""                          # default
```

## Menjalankan Aplikasi

```bash
mvn javafx:run
```

Atau build lalu jalankan class utama:

```bash
mvn clean package
java --module-path <path-ke-javafx-lib> --add-modules javafx.controls,javafx.fxml \
     -cp target/classes com.belajarjavafx.App
```

## Struktur Proyek

```
src/main/java/com/belajarjavafx/
├── App.java                       # entry point + koneksi DB global
├── controllers/
│   ├── auth/                       # Login, Register
│   ├── admin/                      # Dashboard, Komputer, Pelanggan, Pembayaran, Laporan (admin)
│   └── pelanggan/                  # Beranda, Detail Sewa, Riwayat (pelanggan)
└── models/                         # koneksi DB, CRUD, POJO, SessionManager
src/main/resources/
├── css/stylelog.css                # tema login/register
├── css/app.css                     # tema aplikasi (gelap + ungu, konsisten dengan login)
└── fxml/auth|admin|pelanggan/      # 10 layar
```

## Skema Database

```
admin     (id_admin, username, password[bcrypt], nama_admin)
pelanggan (id_pelanggan, username, password[bcrypt], nama, no_hp)
komputer  (id_pc, nama_pc, spesifikasi, tarif_per_jam, status[tersedia|dipakai|perawatan])
sesi      (id_sesi, id_pelanggan→pelanggan, id_admin→admin, id_pc→komputer,
            waktu_mulai, waktu_selesai, durasi, status_sesi, total)
pembayaran(id_pembayaran, id_sesi→sesi, jumlah, metode_pembayaran, tanggal_pembayaran)
```

## Testing

Integration test end-to-end (membutuhkan DB aktif):

```bash
# contoh: arkan ke DB di port 3307
DB_HOST="jdbc:mysql://127.0.0.1:3307" mvn test-compile
java -cp target/classes:target/test-classes:$(mvn dependency:build-classpath -q -Dmdep.outputFile=/dev/stdout) \
     IntegrationTest
```

Menguji: koneksi DB, seeder, semua FXML termuat, login benar/salah, CRUD komputer,
alur sewa (mulai → komputer `dipakai` → bayar → selesai → komputer `tersedia`), riwayat, laporan,
export Excel (file dibuat, header/jumlah baris/total sesuai data DB),
tambah pelanggan dengan password dari admin (login berhasil dengan password tersebut).
