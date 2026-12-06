package gameHub.service;

import gameHub.dao.GameDao;
import gameHub.dao.MarketplaceDao;
import gameHub.dao.UserDao;
import gameHub.model.Admin;
import gameHub.model.Customer;
import gameHub.model.Developer;
import gameHub.model.Game;
import gameHub.model.GameStatus;
import gameHub.model.User;
import gameHub.service.dto.AccountRecord;
import gameHub.service.dto.AdminSummary;
import gameHub.service.dto.BalanceRecord;
import gameHub.service.dto.DeveloperSummary;
import gameHub.service.dto.GameRecord;
import gameHub.service.dto.NotificationRecord;
import gameHub.service.dto.TransactionRecord;

import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Lapisan layanan (service) GameHub.
 * Semua aturan bisnis utama berada di class ini: validasi, pemanggilan DAO,
 * dan pembuatan notifikasi. Controller JavaFX hanya memanggil method di sini.
 */
public class GameHubService {
    private final UserDao userDao = new UserDao();
    private final GameDao gameDao = new GameDao();
    private final MarketplaceDao marketplaceDao = new MarketplaceDao(gameDao, userDao);

    /** Memeriksa login memakai email atau username. */
    public UserDao.LoginResult masuk(String identifier, String password) throws SQLException {
        return userDao.autentikasi(identifier.trim(), password);
    }

    /** Mengambil daftar akun contoh yang ditampilkan pada halaman login. */
    public List<UserDao.LoginHint> ambilPetunjukLogin() throws SQLException {
        return userDao.daftarPetunjukLogin();
    }

    /** Memulihkan sesi login terakhir yang tersimpan di database. */
    public Optional<User> pulihkanSesi() throws SQLException {
        return userDao.pulihkanSesi();
    }

    /** Menyimpan atau menghapus sesi login (null berarti logout). */
    public void simpanSesi(User user) throws SQLException {
        if (user == null) userDao.hapusSesi();
        else userDao.simpanSesi(user.getIdUser());
    }

    /** Mendaftarkan akun baru sebagai pembeli atau developer beserta validasi inputnya. */
    public User daftar(String username, String email, String password, String role, String studio) throws SQLException {
        String cleanUsername = username == null ? "" : username.trim();
        String cleanEmail = email == null ? "" : email.trim();
        String cleanPassword = password == null ? "" : password;
        if (cleanUsername.length() < 3) throw new IllegalArgumentException("Username minimal 3 karakter.");
        if (!cleanEmail.contains("@")) throw new IllegalArgumentException("Masukkan alamat email yang valid.");
        if (cleanPassword.length() < 6) throw new IllegalArgumentException("Password minimal 6 karakter.");
        if (userDao.namaPenggunaSudahAda(cleanUsername)) throw new IllegalArgumentException("Username sudah digunakan.");
        if (userDao.emailSudahAda(cleanEmail)) throw new IllegalArgumentException("Email sudah digunakan.");

        User registered;
        if ("Developer".equals(role)) {
            String cleanStudio = studio == null ? "" : studio.trim();
            if (cleanStudio.isEmpty()) throw new IllegalArgumentException("Nama studio wajib diisi.");
            if (userDao.studioSudahAda(cleanStudio)) throw new IllegalArgumentException("Nama studio sudah digunakan.");
            registered = userDao.daftarkanDeveloper(cleanUsername, cleanEmail, cleanPassword, cleanStudio);
        } else {
            registered = userDao.daftarkanPembeli(cleanUsername, cleanEmail, cleanPassword);
        }
        marketplaceDao.buatNotifikasi(registered.getIdUser(), "Selamat datang di GameHub!");
        if (registered instanceof Developer developer) {
            for (AccountRecord account : userDao.daftarAkun()) {
                if (account.pengguna() instanceof Admin) {
                    marketplaceDao.buatNotifikasi(account.pengguna().getIdUser(), "Developer baru: "
                            + developer.getNamaPengguna() + " (" + developer.getNamaStudio() + ").");
                }
            }
        }
        return registered;
    }

    /** Mengambil game yang tampil di toko berdasarkan kata kunci dan genre. */
    public List<GameRecord> cariDiToko(String search, String genre) throws SQLException {
        return gameDao.cariGameTerbit(search, genre);
    }

    /** Mengambil semua game (dipakai halaman admin). */
    public List<GameRecord> ambilSemuaGame() throws SQLException {
        return gameDao.ambilSemua();
    }

    /** Mengambil game yang sedang menunggu review admin. */
    public List<GameRecord> ambilGameMenungguReview() throws SQLException {
        return gameDao.cariMenungguReview();
    }

    /** Mengambil semua game milik satu developer. */
    public List<GameRecord> ambilGameDeveloper(Developer developer) throws SQLException {
        return gameDao.cariBerdasarkanDeveloper(developer.getIdDeveloper());
    }

    /** Mengambil satu game berdasarkan ID. */
    public Optional<GameRecord> ambilGame(String gameId) throws SQLException {
        return gameDao.cariBerdasarkanId(gameId);
    }

    /** Membuat ID game berikutnya, mis. G014. */
    public String idGameBerikutnya() throws SQLException {
        return userDao.idBerikutnya("games", "id_game", "G");
    }

    /** Membuat ID transaksi berikutnya, mis. TX001. */
    public String idTransaksiBerikutnya() throws SQLException {
        return userDao.idBerikutnya("transaksi", "id_transaksi", "TX");
    }

    /** Menyimpan game baru/ubah game; game baru memicu notifikasi untuk admin. */
    public void simpanGame(Game game, boolean gameBaru) throws SQLException {
        gameDao.simpan(game);
        if (gameBaru) {
            for (AccountRecord account : userDao.daftarAkun()) {
                if (account.pengguna() instanceof Admin) {
                    marketplaceDao.buatNotifikasi(account.pengguna().getIdUser(),
                            game.getNamaGame() + " dari " + ((Developer) game.getDeveloper()).getNamaStudio() + " menunggu review.");
                }
            }
        }
    }

    /**
     * Meninjau game: hanya menerima APPROVED atau REJECTED,
     * lalu mengirim notifikasi hasil review ke developer.
     */
    public void tinjauGame(String gameId, GameStatus status, String reason) throws SQLException {
        if (status != GameStatus.APPROVED && status != GameStatus.REJECTED) {
            throw new SQLException("Status review hanya boleh APPROVED atau REJECTED.");
        }
        GameRecord record = gameDao.cariBerdasarkanId(gameId).orElseThrow(() -> new SQLException("Game tidak ditemukan."));
        gameDao.aturStatus(gameId, status, reason);
        Developer developer = record.game().getDeveloper();
        String message = status == GameStatus.APPROVED
                ? record.game().getNamaGame() + " disetujui dan diterbitkan di Store."
                : record.game().getNamaGame() + " ditolak: " + reason;
        marketplaceDao.buatNotifikasi(developer.getIdDeveloper(), message);
    }

    /** Mengirim ulang game yang ditolak agar masuk antrean review lagi. */
    public void kirimUlangGame(String gameId) throws SQLException {
        GameRecord record = gameDao.cariBerdasarkanId(gameId).orElseThrow(() -> new SQLException("Game tidak ditemukan."));
        if (record.game().getStatus() != GameStatus.REJECTED) throw new SQLException("Hanya game yang ditolak yang dapat dikirim ulang.");
        gameDao.aturStatus(gameId, GameStatus.PENDING, null);
        marketplaceDao.buatNotifikasi(record.game().getDeveloper().getIdDeveloper(),
                record.game().getNamaGame() + " dikirim ulang dan menunggu review Admin.");
        for (AccountRecord account : userDao.daftarAkun()) {
            if (account.pengguna() instanceof Admin) marketplaceDao.buatNotifikasi(account.pengguna().getIdUser(),
                    record.game().getNamaGame() + " dikirim ulang untuk review.");
        }
    }

    /** Menurunkan game dari Store atau menerbitkannya kembali. */
    public void aturPenurunanGame(String gameId, boolean hidden) throws SQLException {
        GameRecord record = gameDao.cariBerdasarkanId(gameId).orElseThrow(() -> new SQLException("Game tidak ditemukan."));
        gameDao.aturPenurunan(gameId, hidden);
        marketplaceDao.buatNotifikasi(record.game().getDeveloper().getIdDeveloper(), hidden
                ? record.game().getNamaGame() + " diturunkan sementara dari Store oleh Admin."
                : record.game().getNamaGame() + " diterbitkan kembali di Store.");
    }

    /** Menghapus game secara permanen dari database. */
    public void hapusGame(String gameId) throws SQLException {
        gameDao.hapus(gameId);
    }

    /** Menambahkan game ke keranjang pembeli. */
    public void tambahKeKeranjang(Customer customer, String gameId) throws SQLException {
        marketplaceDao.tambahKeKeranjang(customer.getIdCustomer(), gameId);
    }

    /** Menghapus game dari keranjang pembeli. */
    public void hapusDariKeranjang(Customer customer, String gameId) throws SQLException {
        marketplaceDao.hapusDariKeranjang(customer.getIdCustomer(), gameId);
    }

    /** Mengosongkan keranjang pembeli. */
    public void kosongkanKeranjang(Customer customer) throws SQLException {
        marketplaceDao.kosongkanKeranjang(customer.getIdCustomer());
    }

    /** Mengambil isi keranjang sekaligus menyegarkan objek Cart pada model. */
    public List<GameRecord> ambilKeranjang(Customer customer) throws SQLException {
        List<GameRecord> cart = marketplaceDao.ambilKeranjang(customer.getIdCustomer());
        customer.getKeranjang().muatDari(cart.stream().map(GameRecord::game).toList());
        return cart;
    }

    /** Mengambil isi Library sekaligus menyegarkan objek Library pada model. */
    public List<GameRecord> ambilKoleksi(Customer customer) throws SQLException {
        List<GameRecord> library = marketplaceDao.ambilKoleksi(customer.getIdCustomer());
        customer.getKoleksi().muatDari(library.stream().map(GameRecord::game).toList());
        return library;
    }

    /** Mengklaim game gratis tanpa biaya. */
    public void klaimGameGratis(Customer customer, String gameId) throws SQLException {
        marketplaceDao.klaimGameGratis(customer.getIdCustomer(), gameId);
    }

    /** Memproses checkout keranjang menjadi transaksi. */
    public TransactionRecord prosesCheckout(Customer customer, String method, String bankAccount) throws SQLException {
        return marketplaceDao.prosesCheckout(customer, method, bankAccount);
    }

    /** Menambah saldo pembeli (top up). */
    public void tambahSaldo(Customer customer, double amount) throws SQLException {
        marketplaceDao.tambahSaldo(customer, amount);
    }

    /** Mengambil riwayat saldo pembeli. */
    public List<BalanceRecord> ambilRiwayatSaldo(Customer customer) throws SQLException {
        return marketplaceDao.ambilRiwayatSaldo(customer.getIdCustomer());
    }

    /** Mengambil transaksi milik satu pembeli. */
    public List<TransactionRecord> ambilTransaksiPembeli(Customer customer) throws SQLException {
        return marketplaceDao.ambilTransaksi(customer.getIdCustomer());
    }

    /** Mengambil seluruh transaksi (halaman admin). */
    public List<TransactionRecord> ambilSemuaTransaksi() throws SQLException {
        return marketplaceDao.ambilTransaksi(null);
    }

    /** Mengambil satu struk transaksi. */
    public Optional<TransactionRecord> ambilStruk(String transactionId) throws SQLException {
        return marketplaceDao.ambilSatuTransaksi(transactionId);
    }

    /** Mengambil struk lengkap sebagai objek Transaction + Payment. */
    public ReceiptAssembler.Receipt ambilDetailStruk(String transactionId, Customer buyer) throws SQLException {
        TransactionRecord record = marketplaceDao.ambilSatuTransaksi(transactionId)
                .orElseThrow(() -> new SQLException("Transaksi tidak ditemukan."));
        return ReceiptAssembler.susun(record, buyer);
    }

    /** Mengambil notifikasi milik pengguna. */
    public List<NotificationRecord> ambilNotifikasi(User user) throws SQLException {
        return marketplaceDao.ambilNotifikasi(user.getIdUser());
    }

    /** Menandai semua notifikasi pengguna sudah dibaca. */
    public void tandaiNotifikasiDibaca(User user) throws SQLException {
        marketplaceDao.tandaiNotifikasiDibaca(user.getIdUser());
    }

    /** Ringkasan dashboard developer: jumlah game, penjualan, dan pendapatan (70%). */
    public DeveloperSummary ringkasanDeveloper(Developer developer) throws SQLException {
        List<GameRecord> games = gameDao.cariBerdasarkanDeveloper(developer.getIdDeveloper());
        return new DeveloperSummary(games.size(), games.stream().mapToInt(GameRecord::terjual).sum(),
                games.stream().mapToDouble(GameRecord::pendapatan).sum() * 0.70);
    }

    /** Mengambil game terlaris berdasarkan pendapatan. */
    public List<GameRecord> gameTerlaris(int limit) throws SQLException {
        return gameDao.ambilSemua().stream().sorted(Comparator.comparingDouble(GameRecord::pendapatan).reversed())
                .limit(limit).toList();
    }

    /** Ringkasan dashboard admin: akun, game, transaksi, dan pendapatan platform. */
    public AdminSummary ringkasanAdmin() throws SQLException {
        return new AdminSummary(userDao.hitungAkunTerlihat(), gameDao.hitungBerdasarkanStatus(GameStatus.APPROVED),
                gameDao.hitungBerdasarkanStatus(GameStatus.PENDING), marketplaceDao.hitungTransaksi(), marketplaceDao.pendapatanPlatform());
    }

    /** Mengambil daftar semua akun untuk halaman admin. */
    public List<AccountRecord> ambilDaftarAkun() throws SQLException {
        return userDao.daftarAkun();
    }

    /** Mengaktifkan atau menyuspend akun, lalu memberi tahu pemiliknya lewat notifikasi. */
    public void aturAkunAktif(String userId, boolean active) throws SQLException {
        userDao.setAktif(userId, active);
        marketplaceDao.buatNotifikasi(userId, active
                ? "Akun Anda diaktifkan kembali oleh Admin. Semua fitur GameHub dapat digunakan lagi."
                : "Akun Anda disuspend oleh Admin. Anda tidak dapat masuk sampai Admin mengaktifkannya kembali.");
    }
}
