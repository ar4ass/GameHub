package gameHub.dao;

import gameHub.koneksi.Koneksi;

import gameHub.model.Customer;
import gameHub.model.GameStatus;
import gameHub.service.dto.BalanceRecord;
import gameHub.service.dto.GameRecord;
import gameHub.service.dto.NotificationRecord;
import gameHub.service.dto.TransactionRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * DAO untuk transaksi marketplace: keranjang, library, saldo E-Wallet, checkout,
 * struk, dan notifikasi. Semua operasi tulis memakai transaksi database agar konsisten.
 */
public class MarketplaceDao {
    private static final Pattern REKENING_BANK = Pattern.compile("\\d{8,16}");
    private final GameDao gameDao;
    private final UserDao userDao;

    /** Membuat DAO marketplace; GameDao dan UserDao dipakai bersama untuk membaca game dan saldo. */
    public MarketplaceDao(GameDao gameDao, UserDao userDao) {
        this.gameDao = gameDao;
        this.userDao = userDao;
    }

    /** Menambahkan game yang sudah terbit dan belum dimiliki ke keranjang pembeli. */
    public void tambahKeKeranjang(String userId, String gameId) throws SQLException {
        try (Connection connection = Koneksi.buka()) {
            try (PreparedStatement game = connection.prepareStatement("SELECT status,diturunkan FROM games WHERE id_game=?")) {
                game.setString(1, gameId);
                try (ResultSet result = game.executeQuery()) {
                    if (!result.next() || !GameStatus.APPROVED.name().equals(result.getString("status")) || result.getInt("diturunkan") != 0) {
                        throw new SQLException("Game belum tersedia di Store.");
                    }
                }
            }
            if (sudahDimiliki(connection, userId, gameId)) throw new SQLException("Game sudah ada di Library.");
            try (PreparedStatement statement = connection.prepareStatement("INSERT INTO keranjang(id_user,id_game) VALUES(?,?)")) {
                statement.setString(1, userId);
                statement.setString(2, gameId);
                statement.executeUpdate();
            } catch (SQLException exception) {
                if (exception.getMessage() != null && exception.getMessage().toLowerCase().contains("unique")) {
                    throw new SQLException("Game sudah ada di keranjang.");
                }
                throw exception;
            }
        }
    }

    /** Menghapus satu game dari keranjang. */
    public void hapusDariKeranjang(String userId, String gameId) throws SQLException {
        try (Connection connection = Koneksi.buka(); PreparedStatement statement = connection.prepareStatement("DELETE FROM keranjang WHERE id_user=? AND id_game=?")) {
            statement.setString(1, userId);
            statement.setString(2, gameId);
            statement.executeUpdate();
        }
    }

    /** Mengosongkan seluruh isi keranjang pembeli. */
    public void kosongkanKeranjang(String userId) throws SQLException {
        try (Connection connection = Koneksi.buka(); PreparedStatement statement = connection.prepareStatement("DELETE FROM keranjang WHERE id_user=?")) {
            statement.setString(1, userId);
            statement.executeUpdate();
        }
    }

    /** Mengambil daftar game yang ada di keranjang pembeli (urut waktu ditambahkan). */
    public List<GameRecord> ambilKeranjang(String userId) throws SQLException {
        List<GameRecord> games = new ArrayList<>();
        try (Connection connection = Koneksi.buka(); PreparedStatement statement = connection.prepareStatement("SELECT id_game FROM keranjang WHERE id_user=? ORDER BY ditambahkan")) {
            statement.setString(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) gameDao.cariBerdasarkanId(result.getString(1)).ifPresent(games::add);
            }
        }
        return games;
    }

    /** Mengambil daftar game yang sudah dimiliki pembeli (isi Library). */
    public List<GameRecord> ambilKoleksi(String userId) throws SQLException {
        List<GameRecord> games = new ArrayList<>();
        try (Connection connection = Koneksi.buka(); PreparedStatement statement = connection.prepareStatement("SELECT id_game FROM library WHERE id_user=? ORDER BY tanggal_dapat DESC")) {
            statement.setString(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) gameDao.cariBerdasarkanId(result.getString(1)).ifPresent(games::add);
            }
        }
        return games;
    }

    /** Mengklaim game gratis: menambah ke Library, menaikkan statistik, dan mengirim notifikasi. */
    public void klaimGameGratis(String userId, String gameId) throws SQLException {
        try (Connection connection = Koneksi.buka()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement statement = connection.prepareStatement("SELECT tipe,status,diturunkan FROM games WHERE id_game=?")) {
                    statement.setString(1, gameId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next() || !"FREE".equals(result.getString("tipe"))
                                || !"APPROVED".equals(result.getString("status")) || result.getInt("diturunkan") != 0) {
                            throw new SQLException("Game gratis ini belum tersedia.");
                        }
                    }
                }
                if (sudahDimiliki(connection, userId, gameId)) throw new SQLException("Game sudah dimiliki.");
                try (PreparedStatement statement = connection.prepareStatement("INSERT INTO library(id_user,id_game) VALUES(?,?)")) {
                    statement.setString(1, userId);
                    statement.setString(2, gameId);
                    statement.executeUpdate();
                }
                try (PreparedStatement statement = connection.prepareStatement("UPDATE statistik_game SET terjual=terjual+1 WHERE id_game=?")) {
                    statement.setString(1, gameId);
                    statement.executeUpdate();
                }
                beriTahuPengguna(connection, userId, "Game gratis masuk ke Library.");
                beriTahuDeveloper(connection, gameId, "Game gratis ditambahkan ke Library.");
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    /** Menambah saldo pembeli beserta catatan riwayat saldonya (satu transaksi database). */
    public void tambahSaldo(Customer customer, double amount) throws SQLException {
        if (amount < 10_000 || amount > 10_000_000) throw new IllegalArgumentException("Top up harus antara Rp10.000 dan Rp10.000.000.");
        try (Connection connection = Koneksi.buka()) {
            connection.setAutoCommit(false);
            try {
                userDao.tambahSaldo(connection, customer.getIdCustomer(), amount);
                sisipkanRiwayatSaldo(connection, customer.getIdCustomer(), "Top up saldo", amount);
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            }
        }
        customer.tambahSaldo(amount);
    }

    /** Mengambil riwayat keluar-masuk saldo pembeli (top up dan pembelian). */
    public List<BalanceRecord> ambilRiwayatSaldo(String userId) throws SQLException {
        List<BalanceRecord> history = new ArrayList<>();
        try (Connection connection = Koneksi.buka(); PreparedStatement statement = connection.prepareStatement("SELECT tanggal,keterangan,jumlah FROM riwayat_saldo WHERE id_user=? ORDER BY id_riwayat DESC")) {
            statement.setString(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) history.add(new BalanceRecord(result.getString(1), result.getString(2), result.getDouble(3)));
            }
        }
        return history;
    }

    /**
     * Memproses checkout: memotong saldo (E-Wallet), mencatat transaksi + pembayaran,
     * memindahkan game ke Library, mencatat pendapatan developer, lalu mengembalikan struk.
     */
    public TransactionRecord prosesCheckout(Customer customer, String method, String bankAccount) throws SQLException {
        if (!method.equals("E-Wallet") && !method.equals("Transfer Bank")) throw new IllegalArgumentException("Metode pembayaran tidak dikenal.");
        if (method.equals("Transfer Bank") && (bankAccount == null || !REKENING_BANK.matcher(bankAccount.trim()).matches())) {
            throw new IllegalArgumentException("Nomor rekening harus 8 sampai 16 digit.");
        }

        String transactionId = userDao.idBerikutnya("transaksi", "id_transaksi", "TX");
        try (Connection connection = Koneksi.buka()) {
            connection.setAutoCommit(false);
            try {
                List<BarisCheckout> lines = bacaBarisCheckout(connection, customer.getIdCustomer());
                if (lines.isEmpty()) throw new SQLException("Keranjang kosong.");
                double total = lines.stream().mapToDouble(BarisCheckout::harga).sum();
                if (method.equals("E-Wallet") && !userDao.potongSaldoJikaCukup(connection, customer.getIdCustomer(), total)) {
                    throw new SaldoTidakCukupException();
                }

                try (PreparedStatement statement = connection.prepareStatement("INSERT INTO transaksi(id_transaksi,id_user,total,status) VALUES(?,?,?,'SUKSES')")) {
                    statement.setString(1, transactionId);
                    statement.setString(2, customer.getIdCustomer());
                    statement.setDouble(3, total);
                    statement.executeUpdate();
                }
                try (PreparedStatement payment = connection.prepareStatement("INSERT INTO pembayaran(id_pembayaran,id_transaksi,metode,status) VALUES(?,?,?,'Berhasil')")) {
                    payment.setString(1, "PAY-" + transactionId);
                    payment.setString(2, transactionId);
                    payment.setString(3, method);
                    payment.executeUpdate();
                }
                for (BarisCheckout line : lines) {
                    long detailId;
                    try (PreparedStatement detail = connection.prepareStatement("INSERT INTO detail_transaksi(id_transaksi,id_game,harga_beli,nama_game_snapshot) VALUES(?,?,?,?)")) {
                        detail.setString(1, transactionId);
                        detail.setString(2, line.idGame());
                        detail.setDouble(3, line.harga());
                        detail.setString(4, line.namaGame());
                        detail.executeUpdate();
                        try (Statement keyStatement = connection.createStatement(); ResultSet keys = keyStatement.executeQuery("SELECT last_insert_rowid()")) {
                            if (!keys.next()) throw new SQLException("ID detail transaksi tidak terbentuk.");
                            detailId = keys.getLong(1);
                        }
                    }
                    try (PreparedStatement library = connection.prepareStatement("INSERT INTO library(id_user,id_game) VALUES(?,?)")) {
                        library.setString(1, customer.getIdCustomer());
                        library.setString(2, line.idGame());
                        library.executeUpdate();
                    }
                    try (PreparedStatement payout = connection.prepareStatement("INSERT INTO pendapatan_developer(id_developer,id_detail,jumlah) VALUES(?,?,?)")) {
                        payout.setString(1, line.idDeveloper());
                        payout.setLong(2, detailId);
                        payout.setDouble(3, line.harga() * 0.70);
                        payout.executeUpdate();
                    }
                    try (PreparedStatement stats = connection.prepareStatement("UPDATE statistik_game SET terjual=terjual+1,omzet=omzet+? WHERE id_game=?")) {
                        stats.setDouble(1, line.harga());
                        stats.setString(2, line.idGame());
                        stats.executeUpdate();
                    }
                    beriTahuDeveloper(connection, line.idGame(), "Game terjual kepada " + customer.getNamaPengguna() + ". Pendapatan developer: " + formatRupiah(line.harga() * 0.70));
                }
                if (method.equals("E-Wallet")) sisipkanRiwayatSaldo(connection, customer.getIdCustomer(), "Pembelian " + transactionId, -total);
                beriTahuPengguna(connection, customer.getIdCustomer(), "Pembayaran " + transactionId + " berhasil.");
                try (PreparedStatement clear = connection.prepareStatement("DELETE FROM keranjang WHERE id_user=?")) {
                    clear.setString(1, customer.getIdCustomer());
                    clear.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            }
        }

        if (method.equals("E-Wallet")) {
            double paid = cariTotalTransaksi(transactionId);
            if (paid > 0) customer.kurangiSaldo(paid);
        }
        return ambilSatuTransaksi(transactionId).orElseThrow(() -> new SQLException("Struk transaksi tidak ditemukan setelah checkout."));
    }

    /** Mengambil total nominal satu transaksi. */
    private double cariTotalTransaksi(String transactionId) throws SQLException {
        try (Connection connection = Koneksi.buka(); PreparedStatement statement = connection.prepareStatement("SELECT total FROM transaksi WHERE id_transaksi=?")) {
            statement.setString(1, transactionId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) throw new SQLException("Transaksi tidak ditemukan.");
                return result.getDouble(1);
            }
        }
    }

    /** Membaca baris game di keranjang menjadi objek BarisCheckout beserta harga finalnya. */
    private List<BarisCheckout> bacaBarisCheckout(Connection connection, String customerId) throws SQLException {
        List<BarisCheckout> lines = new ArrayList<>();
        String sql = "SELECT g.id_game,g.id_developer,g.nama_game,g.harga,g.diskon,g.tipe,g.status,g.diturunkan FROM keranjang k JOIN games g ON g.id_game=k.id_game WHERE k.id_user=? ORDER BY k.ditambahkan";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, customerId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    if (!"APPROVED".equals(result.getString("status")) || result.getInt("diturunkan") != 0) {
                        throw new SQLException("Ada game di keranjang yang sudah tidak tersedia.");
                    }
                    if (sudahDimiliki(connection, customerId, result.getString("id_game"))) throw new SQLException("Keranjang berisi game yang sudah dimiliki.");
                    double harga = result.getString("tipe").equals("FREE") ? 0 : Math.round(result.getDouble("harga") * (100 - result.getDouble("diskon")) / 100.0);
                    lines.add(new BarisCheckout(result.getString("id_game"), result.getString("id_developer"),
                            result.getString("nama_game"), harga));
                }
            }
        }
        return lines;
    }

    /** Mengecek apakah game sudah ada di Library pembeli (mencegah pembelian ganda). */
    private boolean sudahDimiliki(Connection connection, String userId, String gameId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT 1 FROM library WHERE id_user=? AND id_game=?")) {
            statement.setString(1, userId);
            statement.setString(2, gameId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    /** Mencatat keberhasilan top up di tabel riwayat_saldo. */
    private void sisipkanRiwayatSaldo(Connection connection, String userId, String description, double amount) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("INSERT INTO riwayat_saldo(id_user,keterangan,jumlah) VALUES(?,?,?)")) {
            statement.setString(1, userId);
            statement.setString(2, description);
            statement.setDouble(3, amount);
            statement.executeUpdate();
        }
    }

    /** Membuat satu notifikasi untuk pengguna tertentu. */
    public void buatNotifikasi(String userId, String message) throws SQLException {
        try (Connection connection = Koneksi.buka()) {
            beriTahuPengguna(connection, userId, message);
        }
    }

    /** Mengirim notifikasi ke semua developer pemilik studio tertentu. */
    public void beriTahuSemuaDeveloper(String studio, String message) throws SQLException {
        String sql = "INSERT INTO notifikasi(id_user,pesan) SELECT id_user,? FROM users WHERE nama_studio=? COLLATE NOCASE";
        try (Connection connection = Koneksi.buka(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, message);
            statement.setString(2, studio);
            statement.executeUpdate();
        }
    }

    /** Mengirim notifikasi ke developer pemilik game tertentu (dalam transaksi database pemanggil). */
    private void beriTahuDeveloper(Connection connection, String gameId, String message) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("INSERT INTO notifikasi(id_user,pesan) SELECT id_developer,? FROM games WHERE id_game=?")) {
            statement.setString(1, message);
            statement.setString(2, gameId);
            statement.executeUpdate();
        }
    }

    /** Menyisipkan satu notifikasi untuk pengguna tertentu (dalam transaksi database pemanggil). */
    private void beriTahuPengguna(Connection connection, String userId, String message) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("INSERT INTO notifikasi(id_user,pesan) VALUES(?,?)")) {
            statement.setString(1, userId);
            statement.setString(2, message);
            statement.executeUpdate();
        }
    }

    /** Mengambil 50 notifikasi terbaru milik pengguna. */
    public List<NotificationRecord> ambilNotifikasi(String userId) throws SQLException {
        List<NotificationRecord> notifications = new ArrayList<>();
        try (Connection connection = Koneksi.buka(); PreparedStatement statement = connection.prepareStatement("SELECT id_notifikasi,tanggal,pesan,dibaca FROM notifikasi WHERE id_user=? ORDER BY id_notifikasi DESC LIMIT 50")) {
            statement.setString(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) notifications.add(new NotificationRecord(result.getLong(1), result.getString(2), result.getString(3), result.getInt(4) == 1));
            }
        }
        return notifications;
    }

    /** Menandai semua notifikasi pengguna sudah dibaca. */
    public void tandaiNotifikasiDibaca(String userId) throws SQLException {
        try (Connection connection = Koneksi.buka(); PreparedStatement statement = connection.prepareStatement("UPDATE notifikasi SET dibaca=1 WHERE id_user=?")) {
            statement.setString(1, userId);
            statement.executeUpdate();
        }
    }

    /** Mengambil daftar transaksi; jika userId null berarti seluruh transaksi (halaman admin). */
    public List<TransactionRecord> ambilTransaksi(String userId) throws SQLException {
        List<TransactionRecord> transactions = new ArrayList<>();
        String sql = """
                SELECT t.id_transaksi,t.tanggal,u.username AS buyer,t.total,t.status,COALESCE(p.metode,'E-Wallet') AS metode
                FROM transaksi t JOIN users u ON u.id_user=t.id_user LEFT JOIN pembayaran p ON p.id_transaksi=t.id_transaksi
                """ + (userId == null ? "" : "WHERE t.id_user=? ") + "ORDER BY t.rowid DESC";
        try (Connection connection = Koneksi.buka(); PreparedStatement statement = connection.prepareStatement(sql)) {
            if (userId != null) statement.setString(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) transactions.add(bacaTransaksi(connection, result));
            }
        }
        return transactions;
    }

    /** Mengambil satu transaksi beserta rincian itemnya. */
    public java.util.Optional<TransactionRecord> ambilSatuTransaksi(String transactionId) throws SQLException {
        String sql = "SELECT t.id_transaksi,t.tanggal,u.username AS buyer,t.total,t.status,COALESCE(p.metode,'E-Wallet') AS metode FROM transaksi t JOIN users u ON u.id_user=t.id_user LEFT JOIN pembayaran p ON p.id_transaksi=t.id_transaksi WHERE t.id_transaksi=?";
        try (Connection connection = Koneksi.buka(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, transactionId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? java.util.Optional.of(bacaTransaksi(connection, result)) : java.util.Optional.empty();
            }
        }
    }

    /** Menyusun satu TransactionRecord dari hasil query transaksi + item detailnya. */
    private TransactionRecord bacaTransaksi(Connection connection, ResultSet result) throws SQLException {
        String id = result.getString("id_transaksi");
        List<TransactionRecord.Item> items = new ArrayList<>();
        String sql = "SELECT COALESCE(d.nama_game_snapshot,g.nama_game),d.harga_beli FROM detail_transaksi d JOIN games g ON g.id_game=d.id_game WHERE d.id_transaksi=?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            try (ResultSet lines = statement.executeQuery()) {
                while (lines.next()) items.add(new TransactionRecord.Item(lines.getString(1), lines.getDouble(2)));
            }
        }
        String status = "SUKSES".equals(result.getString("status")) ? "Berhasil" : "Dibatalkan";
        return new TransactionRecord(id, result.getString("tanggal"), result.getString("buyer"),
                result.getString("metode"), result.getDouble("total"), status, List.copyOf(items));
    }

    /** Menghitung jumlah transaksi berstatus SUKSES. */
    public int hitungTransaksi() throws SQLException {
        try (Connection connection = Koneksi.buka(); Statement statement = connection.createStatement(); ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM transaksi WHERE status='SUKSES'")) {
            result.next();
            return result.getInt(1);
        }
    }

    /** Menghitung pendapatan platform (30% dari total omzet game). */
    public double pendapatanPlatform() throws SQLException {
        try (Connection connection = Koneksi.buka(); Statement statement = connection.createStatement(); ResultSet result = statement.executeQuery("SELECT COALESCE(SUM(omzet),0)*0.30 FROM statistik_game")) {
            result.next();
            return result.getDouble(1);
        }
    }

    /** Memformat angka menjadi teks rupiah, contoh Rp1.250.000. */
    private String formatRupiah(double amount) {
        return "Rp" + String.format("%,.0f", amount).replace(',', '.');
    }

    /** Satu baris keranjang yang siap diproses saat checkout: ID game, developer, nama, dan harga final. */
    private record BarisCheckout(String idGame, String idDeveloper, String namaGame, double harga) {
    }

    /** Exception khusus ketika saldo E-Wallet pembeli tidak mencukupi saat checkout. */
    public static class SaldoTidakCukupException extends SQLException {
        public SaldoTidakCukupException() {
            super("Saldo tidak cukup. Top up dulu di menu Saldo.");
        }
    }
}
