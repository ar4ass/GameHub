<p align="center">
  <img src="docs/gamehub-logo.png" alt="Logo GameHub" width="240">
</p>

<h1 align="center">GameHub — Aplikasi Toko Game Desktop (JavaFX + SQLite)</h1>

<p align="center"><em>Buy, Play, Enjoy — beli, mainkan, nikmati.</em></p>

GameHub adalah aplikasi **desktop** bertema toko game digital. Pengguna dapat mendaftar, melihat katalog game, membeli game premium (diskon, keranjang, pembayaran simulasi), mengklaim game gratis, dan mencetak struk pembelian dalam bentuk PDF. Developer dapat mengunggah game untuk ditinjau Admin, sedangkan Admin mengelola review game, katalog, akun, dan memantau transaksi.

Aplikasi berjalan **offline** di komputer pengguna: tidak ada server, tidak ada pembayaran uang sungguhan, dan seluruh data disimpan pada satu file database SQLite (`database.db`).

Dokumen ini menjelaskan gambaran sistem, arsitektur, alur kerja (dalam bentuk **gambar diagram** yang langsung tampil), skema database, aturan bisnis, serta cara menjalankan dan membangun aplikasi.

## Daftar Isi

1. [Gambaran Umum](#1-gambaran-umum)
2. [Fitur per Peran](#2-fitur-per-peran)
3. [Teknologi yang Digunakan](#3-teknologi-yang-digunakan)
4. [Arsitektur Sistem](#4-arsitektur-sistem)
5. [Alur Kerja Sistem (Flowchart)](#5-alur-kerja-sistem-flowchart)
6. [Skema Database](#6-skema-database)
7. [Aturan Bisnis Penting](#7-aturan-bisnis-penting)
8. [Struktur Folder Proyek](#8-struktur-folder-proyek)
9. [Akun Demo](#9-akun-demo)
10. [Cara Menjalankan](#10-cara-menjalankan)
11. [Tentang Diagram](#11-tentang-diagram)
12. [Skenario Uji untuk Demonstrasi](#12-skenario-uji-untuk-demonstrasi)
13. [Batasan dan Pengembangan Selanjutnya](#13-batasan-dan-pengembangan-selanjutnya)

---

## 1. Gambaran Umum

| Aspek | Keterangan |
| --- | --- |
| Jenis aplikasi | Desktop GUI (JavaFX + FXML + CSS) |
| Basis data | SQLite, satu file `database.db` (tanpa server) |
| Arsitektur | Berlapis (*layered architecture*): View → Controller → Service → DAO → Database |
| Peran pengguna | Pembeli (*Customer*), Developer, Admin |
| Pembayaran | Simulasi E-Wallet dan Transfer Bank (tidak ada transaksi uang nyata) |
| Laporan | Struk PDF dibuat dengan JasperReports dari template `struk.jrxml` |
| Build | Maven (menghasilkan satu JAR yang dapat dijalankan di luar IDE) |

Tujuan sistem: menerapkan konsep pemrograman berorientasi objek, pemisahan tanggung jawab antar-layer, akses database relasional (JDBC + SQLite), validasi aturan bisnis, serta pembuatan laporan PDF dalam satu aplikasi nyata.

---

## 2. Fitur per Peran

### Pembeli (Customer)

- Registrasi akun baru, login memakai **email atau username**.
- Melihat katalog game yang sudah disetujui Admin, dengan **pencarian** dan **filter genre** (Action, RPG, Sports, Racing, Indie).
- Melihat detail game: studio, tipe (gratis/premium), diskon, harga final, deskripsi.
- **Klaim game gratis** langsung masuk Library.
- **Keranjang**: tambah, hapus satu item, kosongkan.
- **Checkout** dengan metode E-Wallet atau Transfer Bank, lalu melihat **struk** dan **mencetak struk PDF**.
- **Saldo (top up)** dan riwayat keluar-masuk saldo.
- **Library** berisi game yang sudah dimiliki (mencegah pembelian ganda).
- **Notifikasi** (ikon lonceng menampilkan jumlah notifikasi yang belum dibaca).
- Profil akun dan logout.

### Developer

- Dashboard penjualan: jumlah game, total terjual, dan pendapatan (70% dari penjualan).
- Menambah game baru (harga 0 = game gratis; diskon 0–90%) → masuk antrean review Admin.
- Mengedit game miliknya sendiri.
- Melihat status game: `PENDING`, `APPROVED`, `REJECTED` (beserta alasan penolakan).
- **Kirim ulang** game yang ditolak agar masuk antrean review kembali.
- Menghapus game yang belum terbit / ditolak.

### Admin

- Dashboard ringkasan: total akun, game terbit, antrean review, jumlah transaksi, dan pendapatan platform (30%).
- Daftar **game terlaris** (top 5 berdasarkan pendapatan).
- **Review** game baru: `SETUJUI` (terbit di Store) atau `TOLAK` dengan alasan.
- **Katalog**: takedown (sembunyikan) dan terbitkan kembali game, serta menghapus game.
- **Kelola akun**: suspend / aktifkan akun Pembeli dan Developer.
- **Semua transaksi**: melihat dan membuka struk transaksi mana pun.

---

## 3. Teknologi yang Digunakan

| Teknologi | Versi | Digunakan untuk |
| --- | --- | --- |
| Java (JDK) | 25 | Bahasa pemrograman utama (`maven.compiler.release=25`) |
| JavaFX | 27.0.1 | Antarmuka desktop (`controls`, `fxml`, `graphics`) |
| FXML + CSS | — | Definisi tampilan dan tema (`gamehub.css`) |
| SQLite (sqlite-jdbc) | 3.54.1.0 | Database lokal berbasis file |
| JasperReports | 6.21.3 | Pembuatan struk PDF (`struk.jrxml`) |
| OpenPDF | 1.3.32 | Mesin PDF yang dipakai JasperReports |
| Maven | — | Manajemen dependensi, build, dan pembuatan JAR |
| maven-shade-plugin | 3.6.2 | Menggabungkan semua library menjadi satu `GameHub.jar` |

---

## 4. Arsitektur Sistem

Aplikasi memakai arsitektur berlapis. Setiap lapisan hanya memanggil lapisan di bawahnya, sehingga perubahan pada satu bagian tidak merusak bagian lain.

| Lapisan | Paket | Tanggung jawab |
| --- | --- | --- |
| View | `src/main/resources/gameHub/view` | Tampilan FXML + CSS + logo (tanpa logika bisnis) |
| Controller | `gameHub.controller` | Menerima aksi pengguna, memanggil Service, menampilkan hasil/error |
| Service | `gameHub.service` (+ `service.dto`) | Aturan bisnis, validasi, orkestrasi DAO, pembuatan notifikasi |
| DAO | `gameHub.dao` | Query SQL dan pemetaan hasil database ke objek |
| Model | `gameHub.model` | Entitas domain (User, Game, Cart, Library, Transaction, Payment, …) |
| Laporan | `gameHub.report` | Pembuatan struk PDF dengan JasperReports |
| Koneksi | `gameHub.koneksi` | Membuka koneksi SQLite (`Koneksi.buka()`) |

Objek **DTO** (`GameRecord`, `TransactionRecord`, `NotificationRecord`, `BalanceRecord`, `AccountRecord`, `AdminSummary`, `DeveloperSummary`) adalah `record` siap-tampil: hasil penggabungan beberapa tabel yang hanya dibaca oleh Controller, sehingga skema database tidak bocor ke lapisan UI.

![Arsitektur berlapis GameHub](docs/diagram/arsitektur.png)

*Gambar 1 — Arsitektur berlapis: View → Controller → Service → DAO → SQLite, dengan Report sebagai jalur cetak struk.*

Contoh pemanggilan nyata saat pembeli menekan tombol **BAYAR**:

```text
DashboardController.prosesPembayaran()
    -> GameHubService.prosesCheckout()
        -> MarketplaceDao.prosesCheckout()
            -> Koneksi.buka()  ->  SQLite
        <- TransactionRecord (DTO struk)
    <- TransactionRecord
-> tampilkanStruk()
```

Struktur paket pada kode sumber:

```text
gameHub/
├─ Main.java                 # titik masuk: Application.launch(GameHubApp.class)
├─ GameHubApp.java           # start(): inisialisasi database + halaman pertama
├─ AppContext.java           # Stage, service, pengguna aktif, navigasi, dialog
├─ controller/               # AuthController, RegisterController, DashboardController
├─ service/
│  ├─ GameHubService.java    # SEMUA aturan bisnis
│  ├─ ReceiptAssembler.java  # menyusun struk menjadi objek Transaction + Payment
│  └─ dto/                   # record siap-tampil untuk controller
├─ dao/                      # UserDao, GameDao, MarketplaceDao,
│                            # DatabaseInitializer, DemoSeedData
├─ model/                    # User, Admin, Customer, Developer, Game,
│                            # GamePremium, FreeGame, Cart, CartItem, Library,
│                            # Transaction, TransactionItem, Payment, status (enum)
├─ report/ReceiptReportService.java
└─ koneksi/Koneksi.java
```

---

## 5. Alur Kerja Sistem (Flowchart)

Semua flowchart di bagian ini langsung tampil sebagai gambar, sehingga tidak perlu memasang aplikasi tambahan atau menyalin kode apa pun untuk melihatnya.

### 5.1 Alur utama: menjalankan aplikasi sampai masuk dashboard

![Alur utama aplikasi](docs/diagram/alur-utama.png)

*Gambar 2 — Alur utama: aplikasi dijalankan, sesi diperiksa, login/registrasi, lalu dashboard sesuai peran.*

Catatan: sesi disimpan di tabel `app_session` (satu baris, `slot = 1`), sehingga menutup lalu membuka kembali aplikasi langsung masuk ke dashboard. Logout menghapus baris sesi.

### 5.2 Alur pembelian game premium (keranjang → checkout → struk)

![Alur pembelian game premium](docs/diagram/alur-pembelian.png)

*Gambar 3 — Alur pembelian: detail game, klaim gratis atau keranjang, checkout, lalu struk.*

Seluruh proses checkout dijalankan dalam **satu transaksi database** (`autoCommit = false`). Jika satu langkah gagal (misalnya saldo berubah atau game sudah dimiliki), semua perubahan dibatalkan (`rollback`) sehingga data transaksi, saldo, dan library tidak pernah setengah jadi.

### 5.3 Alur pemanggilan layer saat checkout (sequence)

![Sequence pemanggilan layer saat checkout](docs/diagram/sequence-checkout.png)

*Gambar 4 — Urutan pesan antar-layer saat pembeli menekan tombol BAYAR.*

### 5.4 Alur review game (Developer → Admin)

![Alur review game](docs/diagram/alur-review.png)

*Gambar 5 — Alur review: Developer mengirim game, Admin menyetujui/menolak, dan kirim ulang bila ditolak.*

`GameHubService.tinjauGame()` hanya menerima dua status keputusan, yaitu `APPROVED` atau `REJECTED`; status lain ditolak dengan `SQLException`.

### 5.5 Alur suspend / aktivasi akun (Admin)

![Alur suspend dan aktivasi akun](docs/diagram/alur-suspend.png)

*Gambar 6 — Alur suspend/aktivasi akun oleh Admin dan pengaruhnya saat pemilik akun login.*

Akun Admin tidak dapat disuspend (`users.aktif` hanya diubah untuk role selain `ADMIN`).

### 5.6 Alur pembuatan struk PDF (JasperReports)

1. Pembeli membuka halaman **STRUK** lalu menekan **CETAK STRUK**.
2. Controller mengambil data transaksi dari Service (`ambilDetailStruk` → `ReceiptAssembler`).
3. `ReceiptReportService.cetakStruk(idTransaksi)` mengisi template `src/main/resources/gameHub/report/struk.jrxml` memakai **koneksi JDBC** langsung ke SQLite (parameter `idTransaksi`).
4. JasperReports mengekspor hasilnya menjadi PDF di folder `~/GameHub/struk/struk-<idTransaksi>.pdf`.
5. File dibuka otomatis dengan aplikasi PDF bawaan sistem; jika gagal, aplikasi menampilkan pesan berisi lokasi file.

Template dikompilasi satu kali lalu disimpan di cache (`templateTerkompilasi`), sehingga cetak berikutnya lebih cepat.

---

## 6. Skema Database

Database dibuat otomatis oleh `DatabaseInitializer` saat aplikasi pertama kali dijalankan: tabel dibuat bila belum ada, kolom baru ditambahkan ke database lama tanpa menghapus data, lalu data demo diisi hanya jika tabel `users` dan `games` masih kosong.

![ERD GameHub](docs/diagram/erd.png)

*Gambar 7 — Entity Relationship Diagram: 12 tabel, kunci utama (PK), kunci asing (FK), dan relasi antar-tabel.*

| Tabel | Isi |
| --- | --- |
| `users` | Semua akun (Admin, Pembeli, Developer). `saldo` khusus pembeli; `nama_studio` wajib untuk Developer; `aktif` untuk suspend; `profil_internal = 1` menandai studio contoh yang tidak boleh login |
| `games` | Data game: tipe `FREE`/`PREMIUM`, harga dasar, diskon 0–100, status `PENDING`/`APPROVED`/`REJECTED`, `diturunkan` (takedown), alasan penolakan, dan dua warna untuk kartu game |
| `keranjang` | Game yang dipilih pembeli sebelum checkout (kunci gabungan `id_user` + `id_game`) |
| `library` | Game yang sudah dimiliki pembeli (mencegah pembelian ganda) |
| `transaksi` | Header transaksi: pembeli, tanggal, total, status `SUKSES`/`BATAL` |
| `detail_transaksi` | Rincian item: harga saat dibeli dan **snapshot nama game** (riwayat tetap benar walau nama game diubah) |
| `pembayaran` | Metode `E-Wallet` / `Transfer Bank` dan status `Berhasil` |
| `pendapatan_developer` | Bagian developer (70%) per item terjual, status `BELUM_DIBAYAR`/`DIBAYAR` |
| `statistik_game` | Total terjual dan omzet per game (dasar laporan admin & developer) |
| `riwayat_saldo` | Catatan top up (+) dan pembelian (−) |
| `notifikasi` | Pesan untuk pengguna beserta status `dibaca` |
| `app_session` | Satu baris (`slot = 1`) untuk menyimpan sesi login terakhir |

Integritas data dijaga langsung oleh database: `PRIMARY KEY`, `UNIQUE`, `FOREIGN KEY ... ON DELETE CASCADE/RESTRICT`, serta `CHECK` untuk `role`, `tipe`, `status`, `saldo >= 0`, `diskon BETWEEN 0 AND 100`, dan aturan "game gratis harus berharga 0 dan tanpa diskon". Koneksi juga mengaktifkan `PRAGMA foreign_keys = ON` dan `busy_timeout = 5000`.

---

## 7. Aturan Bisnis Penting

| Aturan | Implementasi |
| --- | --- |
| Login memakai email **atau** username | `UserDao.autentikasi()` memilih kolom berdasarkan input (`COLLATE NOCASE`), hanya untuk akun `profil_internal = 0` |
| Akun disuspend tidak boleh masuk | `autentikasi()` mengembalikan `LoginResult(pengguna=null, disuspend=true)` → pesan khusus di halaman login |
| Registrasi | Username ≥ 3 karakter, email mengandung `@`, password ≥ 6 karakter, username/email/studio unik |
| Harga & diskon game | Harga tidak boleh negatif; diskon 0–90%; harga 0 → objek `FreeGame`, selain itu `GamePremium` |
| Harga final | `hargaDasar × (1 − diskon/100)`, dibulatkan saat checkout |
| Game baru wajib review | Status awal `PENDING`; Admin hanya boleh `APPROVED`/`REJECTED`; game `REJECTED` dapat dikirim ulang |
| Hanya game terbit yang dijual | Store menampilkan `status = APPROVED` dan `diturunkan = 0`; checkout menolak game yang sudah tidak tersedia |
| Tidak boleh beli game yang sama dua kali | Dicek pada `library` sebelum menambah ke keranjang/checkout |
| Pembagian hasil | Developer 70%, platform 30% (dihitung dari `statistik_game.omzet`) |
| Metode pembayaran | `E-Wallet` (saldo harus cukup, saldo dipotong, dicatat di `riwayat_saldo`) atau `Transfer Bank` (nomor rekening 8–16 digit) |
| Top up saldo | Nominal Rp10.000 – Rp10.000.000, dicatat di `riwayat_saldo` |
| Suspend akun | Hanya untuk Pembeli/Developer; setiap perubahan mengirim notifikasi |
| Notifikasi otomatis | Registrasi, game baru/menunggu review, hasil review, kirim ulang, takedown/terbitkan, penjualan, checkout, suspend/aktivasi |

---

## 8. Struktur Folder Proyek

```text
GameHub/
├─ pom.xml                        # dependensi & konfigurasi build Maven
├─ README.md
├─ docs/
│  ├─ gamehub-logo.png            # logo aplikasi untuk README
│  └─ diagram/                    # gambar diagram (.png) + sumber PlantUML (.puml)
├─ GameHub.html                   # desain awal (referensi tampilan), tidak dipakai aplikasi
├─ database.db                    # dibuat otomatis saat dijalankan (tidak ikut Git)
└─ src/main/
   ├─ java/gameHub/               # kode program (lihat bagian 4)
   └─ resources/gameHub/
      ├─ view/
      │  ├─ login.fxml
      │  ├─ register.fxml
      │  ├─ dashboard.fxml
      │  ├─ gamehub.css           # tema warna, kartu, tombol
      │  └─ gamehub-logo.png
      └─ report/struk.jrxml       # template struk JasperReports
```

---

## 9. Akun Demo

Data demo hanya dimasukkan **sekali**, yaitu ketika database masih kosong.

| Peran | Email | Username | Password |
| --- | --- | --- | --- |
| Admin | `admin@gamehub.local` | `admin` | `admin123` |
| Pembeli | `gamer@gamehub.local` | `gamer` | `123456` |
| Developer (Tiny Owl) | `tinyowl@gamehub.local` | `tinyowl` | `123456` |
| Developer (Pixel Forge) | `pixelforge@gamehub.local` | `pixelforge` | `123456` |

Login dapat memakai email maupun username. Selain akun di atas, data demo berisi 13 game (1 di antaranya masih menunggu review Admin), statistik penjualan, dan beberapa notifikasi awal.

---

## 10. Cara Menjalankan

### Prasyarat

- **JDK 25** (aplikasi dikompilasi dengan `release 25`).
- Maven (IntelliJ IDEA dan NetBeans sudah menyediakan Maven bawaan).

### Menjalankan dari IDE

1. Buka folder proyek dari `pom.xml` (IntelliJ IDEA: *Open* → pilih `pom.xml`; NetBeans: *Open Project*).
2. Jalankan salah satu:
   - Maven goal `javafx:run`, atau
   - kelas `gameHub.Main`.

Jalankan dari folder akar proyek agar file `database.db` yang dipakai adalah yang ada di proyek.

### Menjalankan dari terminal

```bash
mvn javafx:run
```

### Menjalankan tanpa IDE (Windows)

Repositori ini menyertakan `GameHub.jar` (hasil build terakhir) dan `GameHub.bat`.

1. Pasang **JDK 25** atau lebih baru (`java -version` harus berhasil).
2. Klik dua kali `GameHub.bat` â€” atau jalankan dari terminal di folder proyek.

Launcher otomatis berpindah ke folder aplikasi, memakai `database.db` di folder yang sama,
dan menambahkan `--enable-native-access=ALL-UNNAMED` agar tidak muncul peringatan di JDK baru.
Berkas `GameHub.bat` juga bisa di-pin ke taskbar agar terasa seperti aplikasi desktop.

Menjalankan manual di terminal:

```bash
java -jar GameHub.jar
```

Catatan: JAR ini memuat pustaka native **Windows**, jadi hanya berjalan di Windows.
Jika `database.db` belum ada, aplikasi membuatnya otomatis beserta data demo.

### Membuat JAR yang bisa dijalankan di luar IDE

Maven tidak perlu dipasang â€” gunakan Maven Wrapper yang sudah disertakan:

```bash
# Windows
mvnw.cmd clean package
# macOS / Linux
./mvnw clean package
```

Hasil build otomatis disalin menjadi `GameHub.jar` di akar proyek (plugin `maven-antrun-plugin`
pada `pom.xml`), sehingga berkas yang dibagikan/di-commit selalu sama dengan build terakhir.

### Membuat JAR versi target/ (cara lama, tetap berlaku)

```bash
mvn clean package
java -jar target/GameHub.jar
```

`mvn package` menghasilkan satu JAR (~39 MB) yang sudah berisi JavaFX, driver SQLite, dan JasperReports (`target/GameHub.jar`), sehingga dapat dijalankan di komputer lain tanpa IDE:

```bash
java -jar GameHub.jar
```

Ketentuan saat memindahkan JAR:

- Komputer tujuan harus memiliki **Java 25** atau lebih baru.
- Letakkan `database.db` di folder yang sama dengan JAR agar data lama terpakai; jika tidak ada, aplikasi membuat database baru beserta data demo.
- Lokasi database dapat diubah dengan `java -Dgamehub.database=C:/path/database.db -jar GameHub.jar`.
- Struk PDF disimpan di `%USERPROFILE%\GameHub\struk`.

---

## 11. Tentang Diagram

Seluruh diagram pada README ini sudah berupa **gambar** yang langsung tampil saat dokumen dibuka, sehingga pembaca tidak perlu memasang alat tambahan atau menyalin kode PlantUML. Berkas gambarnya tersimpan di folder `docs/diagram/`: `arsitektur.png`, `alur-utama.png`, `alur-pembelian.png`, `sequence-checkout.png`, `alur-review.png`, `alur-suspend.png`, dan `erd.png`.

Sebagai pelengkap, berkas sumber PlantUML (`docs/diagram/*.puml`) tetap disertakan agar diagram mudah diperbarui bila sistem berubah. Bersifat opsional — tidak diperlukan untuk membaca README.

---

## 12. Skenario Uji untuk Demonstrasi

1. Jalankan aplikasi → halaman Login.
2. Masuk sebagai `gamer` → dashboard Store.
3. Cari "Pixel" atau pilih genre *Indie* → buka detail game premium → **TAMBAH KE KERANJANG**.
4. Buka **KERANJANG** → **CHECKOUT** → pilih *E-Wallet* → **BAYAR** (saldo awal Rp150.000).
5. Di halaman **STRUK**, tekan **CETAK STRUK** → PDF terbuka dari folder `~/GameHub/struk`.
6. Buka **LIBRARY** → game hasil pembelian tampil; coba beli lagi → sistem menolak ("sudah dimiliki").
7. Klaim game gratis (mis. *Block Party*) → langsung masuk Library.
8. Buka **SALDO** → top up Rp50.000 → riwayat saldo bertambah.
9. Logout, masuk sebagai `tinyowl` (Developer) → **TAMBAH GAME** → simpan; status game `PENDING`.
10. Logout, masuk sebagai `admin` → **REVIEW** → tolak game dengan alasan, lalu setujui game lain.
11. Masuk kembali sebagai `tinyowl` → lihat alasan penolakan → **KIRIM ULANG**.
12. Sebagai `admin`, buka **AKUN** → suspend `gamer` → coba login sebagai `gamer` (ditolak dengan pesan suspend) → aktifkan kembali.

---

## 13. Batasan dan Pengembangan Selanjutnya

Batasan saat ini (sesuai ruang lingkup tugas):

- Pembayaran hanya simulasi; tidak ada integrasi payment gateway.
- Password disimpan sebagai teks biasa (belum *hash*/salt) — untuk produksi perlu `BCrypt`/`PBKDF2`.
- Sesi login disimpan satu slot (`app_session`), jadi satu komputer hanya menyimpan satu sesi.
- Gambar sampul game diganti gradasi dua warna (`warna_1`, `warna_2`) agar tidak perlu unggah berkas.
- Aplikasi berjalan lokal (single user per waktu), tanpa sinkronisasi server.

Pengembangan yang dapat dilakukan: enkripsi password, unggah gambar sampul, laporan penjualan per periode, ekspor data ke CSV/Excel, serta migrasi ke basis data server (MySQL/PostgreSQL) bila ingin multi-pengguna.
