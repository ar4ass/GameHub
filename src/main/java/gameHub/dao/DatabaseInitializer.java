package gameHub.dao;

import gameHub.koneksi.Koneksi;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Penyiap skema database SQLite GameHub.
 * Membuat tabel bila belum ada, menambah kolom baru pada database lama,
 * dan mengisi data demo saat database masih kosong.
 */
public final class DatabaseInitializer {
    private DatabaseInitializer() {
    }

    /**
     * Menyiapkan database saat aplikasi dijalankan: membuat tabel yang belum ada,
     * menambah kolom baru pada database lama, lalu mengisi data demo jika masih kosong.
     */
    public static void inisialisasi() throws SQLException {
        try (Connection connection = Koneksi.buka(); Statement statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS users (
                        id_user TEXT PRIMARY KEY,
                        username TEXT NOT NULL UNIQUE,
                        email TEXT NOT NULL UNIQUE CHECK (email LIKE '%@%'),
                        password TEXT NOT NULL,
                        saldo REAL NOT NULL DEFAULT 0 CHECK (saldo >= 0),
                        role TEXT NOT NULL CHECK (role IN ('ADMIN','CUSTOMER','DEVELOPER')),
                        nama_studio TEXT,
                        created_at TEXT NOT NULL DEFAULT (datetime('now','localtime')),
                        CHECK ((role = 'DEVELOPER' AND nama_studio IS NOT NULL AND trim(nama_studio) <> '')
                            OR (role <> 'DEVELOPER' AND nama_studio IS NULL))
                    )
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS games (
                        id_game TEXT PRIMARY KEY,
                        nama_game TEXT NOT NULL CHECK (trim(nama_game) <> ''),
                        genre TEXT NOT NULL,
                        id_developer TEXT NOT NULL,
                        tipe TEXT NOT NULL CHECK (tipe IN ('FREE','PREMIUM')),
                        harga REAL NOT NULL DEFAULT 0 CHECK (harga >= 0),
                        diskon REAL NOT NULL DEFAULT 0 CHECK (diskon BETWEEN 0 AND 100),
                        deskripsi TEXT,
                        status TEXT NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING','APPROVED','REJECTED')),
                        created_at TEXT NOT NULL DEFAULT (datetime('now','localtime')),
                        FOREIGN KEY (id_developer) REFERENCES users(id_user) ON UPDATE CASCADE ON DELETE RESTRICT,
                        CHECK (tipe = 'PREMIUM' OR (harga = 0 AND diskon = 0))
                    )
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS library (
                        id_user TEXT NOT NULL,
                        id_game TEXT NOT NULL,
                        tanggal_dapat TEXT NOT NULL DEFAULT (datetime('now','localtime')),
                        PRIMARY KEY (id_user, id_game),
                        FOREIGN KEY (id_user) REFERENCES users(id_user) ON UPDATE CASCADE ON DELETE CASCADE,
                        FOREIGN KEY (id_game) REFERENCES games(id_game) ON UPDATE CASCADE ON DELETE CASCADE
                    )
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS keranjang (
                        id_user TEXT NOT NULL,
                        id_game TEXT NOT NULL,
                        ditambahkan TEXT NOT NULL DEFAULT (datetime('now','localtime')),
                        PRIMARY KEY (id_user, id_game),
                        FOREIGN KEY (id_user) REFERENCES users(id_user) ON UPDATE CASCADE ON DELETE CASCADE,
                        FOREIGN KEY (id_game) REFERENCES games(id_game) ON UPDATE CASCADE ON DELETE CASCADE
                    )
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS transaksi (
                        id_transaksi TEXT PRIMARY KEY,
                        id_user TEXT NOT NULL,
                        tanggal TEXT NOT NULL DEFAULT (datetime('now','localtime')),
                        total REAL NOT NULL CHECK (total >= 0),
                        status TEXT NOT NULL DEFAULT 'SUKSES' CHECK (status IN ('SUKSES','BATAL')),
                        FOREIGN KEY (id_user) REFERENCES users(id_user) ON UPDATE CASCADE ON DELETE RESTRICT
                    )
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS detail_transaksi (
                        id_detail INTEGER PRIMARY KEY AUTOINCREMENT,
                        id_transaksi TEXT NOT NULL,
                        id_game TEXT NOT NULL,
                        harga_beli REAL NOT NULL CHECK (harga_beli >= 0),
                        FOREIGN KEY (id_transaksi) REFERENCES transaksi(id_transaksi) ON UPDATE CASCADE ON DELETE CASCADE,
                        FOREIGN KEY (id_game) REFERENCES games(id_game) ON UPDATE CASCADE ON DELETE RESTRICT,
                        UNIQUE (id_transaksi, id_game)
                    )
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS pendapatan_developer (
                        id_pendapatan INTEGER PRIMARY KEY AUTOINCREMENT,
                        id_developer TEXT NOT NULL,
                        id_detail INTEGER NOT NULL UNIQUE,
                        jumlah REAL NOT NULL CHECK (jumlah >= 0),
                        status TEXT NOT NULL DEFAULT 'BELUM_DIBAYAR' CHECK (status IN ('BELUM_DIBAYAR','DIBAYAR')),
                        tanggal_bayar TEXT,
                        FOREIGN KEY (id_developer) REFERENCES users(id_user) ON UPDATE CASCADE ON DELETE RESTRICT,
                        FOREIGN KEY (id_detail) REFERENCES detail_transaksi(id_detail) ON DELETE CASCADE
                    )
                    """);

            tambahKolomJikaBelumAda(connection, "users", "aktif", "INTEGER NOT NULL DEFAULT 1 CHECK (aktif IN (0,1))");
            tambahKolomJikaBelumAda(connection, "users", "profil_internal", "INTEGER NOT NULL DEFAULT 0 CHECK (profil_internal IN (0,1))");
            tambahKolomJikaBelumAda(connection, "games", "diturunkan", "INTEGER NOT NULL DEFAULT 0 CHECK (diturunkan IN (0,1))");
            tambahKolomJikaBelumAda(connection, "games", "alasan_penolakan", "TEXT");
            tambahKolomJikaBelumAda(connection, "games", "warna_1", "TEXT");
            tambahKolomJikaBelumAda(connection, "games", "warna_2", "TEXT");
            tambahKolomJikaBelumAda(connection, "detail_transaksi", "nama_game_snapshot", "TEXT");

            statement.execute("CREATE TABLE IF NOT EXISTS statistik_game (id_game TEXT PRIMARY KEY, terjual INTEGER NOT NULL DEFAULT 0, omzet REAL NOT NULL DEFAULT 0, FOREIGN KEY (id_game) REFERENCES games(id_game) ON DELETE CASCADE)");
            statement.execute("CREATE TABLE IF NOT EXISTS pembayaran (id_pembayaran TEXT PRIMARY KEY, id_transaksi TEXT NOT NULL UNIQUE, metode TEXT NOT NULL CHECK (metode IN ('E-Wallet','Transfer Bank')), status TEXT NOT NULL DEFAULT 'Berhasil', FOREIGN KEY (id_transaksi) REFERENCES transaksi(id_transaksi) ON DELETE CASCADE)");
            statement.execute("CREATE TABLE IF NOT EXISTS riwayat_saldo (id_riwayat INTEGER PRIMARY KEY AUTOINCREMENT, id_user TEXT NOT NULL, tanggal TEXT NOT NULL DEFAULT (datetime('now','localtime')), keterangan TEXT NOT NULL, jumlah REAL NOT NULL, FOREIGN KEY (id_user) REFERENCES users(id_user) ON UPDATE CASCADE ON DELETE CASCADE)");
            statement.execute("CREATE TABLE IF NOT EXISTS notifikasi (id_notifikasi INTEGER PRIMARY KEY AUTOINCREMENT, id_user TEXT NOT NULL, tanggal TEXT NOT NULL DEFAULT (datetime('now','localtime')), pesan TEXT NOT NULL, dibaca INTEGER NOT NULL DEFAULT 0 CHECK (dibaca IN (0,1)), FOREIGN KEY (id_user) REFERENCES users(id_user) ON UPDATE CASCADE ON DELETE CASCADE)");
            statement.execute("CREATE TABLE IF NOT EXISTS app_session (slot INTEGER PRIMARY KEY CHECK (slot=1), id_user TEXT NOT NULL, FOREIGN KEY (id_user) REFERENCES users(id_user) ON UPDATE CASCADE ON DELETE CASCADE)");
            statement.execute("CREATE INDEX IF NOT EXISTS idx_games_status ON games(status)");
            statement.execute("CREATE INDEX IF NOT EXISTS idx_transactions_user ON transaksi(id_user, tanggal)");

            statement.execute("INSERT OR IGNORE INTO statistik_game (id_game, terjual, omzet) SELECT g.id_game, (SELECT COUNT(*) FROM detail_transaksi d JOIN transaksi t ON t.id_transaksi=d.id_transaksi WHERE d.id_game=g.id_game AND t.status='SUKSES'), COALESCE((SELECT SUM(d.harga_beli) FROM detail_transaksi d JOIN transaksi t ON t.id_transaksi=d.id_transaksi WHERE d.id_game=g.id_game AND t.status='SUKSES'),0) FROM games g");
            isiDataAwalJikaKosong(connection);
        }
    }

    /** Menambah kolom baru pada tabel lama tanpa mengubah data yang sudah ada. */
    private static void tambahKolomJikaBelumAda(Connection connection, String table, String column, String definition) throws SQLException {
        boolean found = false;
        try (Statement statement = connection.createStatement(); ResultSet result = statement.executeQuery("PRAGMA table_info(" + table + ")")) {
            while (result.next()) {
                if (column.equalsIgnoreCase(result.getString("name"))) found = true;
            }
        }
        if (!found) {
            try (Statement statement = connection.createStatement()) {
                statement.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
            }
        }
    }

    /** Mengisi data demo hanya jika tabel users dan games sama-sama masih kosong. */
    private static void isiDataAwalJikaKosong(Connection connection) throws SQLException {
        int users;
        int games;
        try (Statement statement = connection.createStatement(); ResultSet result = statement.executeQuery("SELECT (SELECT COUNT(*) FROM users), (SELECT COUNT(*) FROM games)")) {
            result.next();
            users = result.getInt(1);
            games = result.getInt(2);
        }
        if (users == 0 && games == 0) {
            connection.setAutoCommit(false);
            try {
                DemoSeedData.sisipkan(connection);
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }
}
