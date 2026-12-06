package gameHub.dao;

import gameHub.koneksi.Koneksi;

import gameHub.model.Developer;
import gameHub.model.FreeGame;
import gameHub.model.Game;
import gameHub.model.GamePremium;
import gameHub.model.GameStatus;
import gameHub.service.dto.GameRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO untuk tabel games beserta statistik penjualannya.
 * Menangani pencarian game, penyimpanan (insert/update), review status,
 * takedown, dan penghapusan game.
 */
public class GameDao {
    private static final String[] PALETTE = {"#0EA5E9|#6D28D9", "#F59E0B|#B45309", "#16A34A|#065F46", "#EC4899|#7C3AED", "#F43F5E|#4C0519"};

    /** Mengambil seluruh game apa pun statusnya (dipakai halaman admin). */
    public List<GameRecord> ambilSemua() throws SQLException {
        return cariDenganQuery("1=1", null);
    }

    /**
     * Mengambil game yang tampil di toko: sudah APPROVED, belum diturunkan,
     * lalu disaring berdasarkan kata kunci judul dan genre.
     */
    public List<GameRecord> cariGameTerbit(String search, String genre) throws SQLException {
        List<GameRecord> all = ambilSemua();
        String q = search == null ? "" : search.trim().toLowerCase();
        return all.stream().filter(record -> record.game().getStatus() == GameStatus.APPROVED)
                .filter(record -> !record.disembunyikan())
                .filter(record -> genre == null || genre.equals("Semua") || record.game().getGenre().equalsIgnoreCase(genre))
                .filter(record -> q.isEmpty() || record.game().getNamaGame().toLowerCase().contains(q))
                .toList();
    }

    /** Mengambil semua game milik satu developer. */
    public List<GameRecord> cariBerdasarkanDeveloper(String developerId) throws SQLException {
        return cariDenganQuery("g.id_developer = ?", developerId);
    }

    /** Mengambil game yang masih menunggu review admin. */
    public List<GameRecord> cariMenungguReview() throws SQLException {
        return cariDenganQuery("g.status = 'PENDING'", null);
    }

    /** Mencari satu game berdasarkan ID-nya. */
    public Optional<GameRecord> cariBerdasarkanId(String gameId) throws SQLException {
        return cariDenganQuery("g.id_game = ?", gameId).stream().findFirst();
    }

    /** Query dasar bersama: menggabungkan data game, developer, dan statistik penjualan. */
    private List<GameRecord> cariDenganQuery(String filter, String parameter) throws SQLException {
        String sql = """
                SELECT g.*, u.username AS dev_username, u.email AS dev_email, u.password AS dev_password,
                       u.nama_studio AS dev_studio, COALESCE(s.terjual,0) AS terjual,
                       COALESCE(s.omzet,0) AS omzet
                FROM games g JOIN users u ON u.id_user=g.id_developer
                LEFT JOIN statistik_game s ON s.id_game=g.id_game
                WHERE """ + " " + filter + " ORDER BY g.nama_game COLLATE NOCASE";
        List<GameRecord> games = new ArrayList<>();
        try (Connection connection = Koneksi.buka(); PreparedStatement statement = connection.prepareStatement(sql)) {
            if (parameter != null) statement.setString(1, parameter);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) games.add(petakanGame(result));
            }
        }
        return games;
    }

    /** Mengubah satu baris hasil query menjadi objek Game (FreeGame atau GamePremium). */
    private GameRecord petakanGame(ResultSet result) throws SQLException {
        String id = result.getString("id_game");
        String studio = result.getString("dev_studio");
        Developer developer = new Developer(result.getString("id_developer"),
                result.getString("dev_username"), result.getString("dev_email"),
                result.getString("dev_password"), studio);
        double basePrice = result.getDouble("harga");
        double discount = result.getDouble("diskon");
        String type = result.getString("tipe");
        Game game = type.equals("FREE")
                ? new FreeGame(id, result.getString("nama_game"), result.getString("genre"), developer, result.getString("deskripsi"))
                : new GamePremium(id, result.getString("nama_game"), result.getString("genre"), developer,
                        basePrice, result.getString("deskripsi"), discount);
        game.setStatus(GameStatus.valueOf(result.getString("status")));
        String[] colors = paletUntuk(id);
        String colorOne = result.getString("warna_1");
        String colorTwo = result.getString("warna_2");
        return new GameRecord(game, studio, basePrice, result.getInt("diturunkan") == 1,
                result.getInt("terjual"), result.getDouble("omzet"),
                result.getString("alasan_penolakan"), colorOne == null ? colors[0] : colorOne,
                colorTwo == null ? colors[1] : colorTwo);
    }

    /** Menyimpan game baru atau memperbarui game lama (upsert berdasarkan id_game). */
    public void simpan(Game game) throws SQLException {
        boolean free = game instanceof FreeGame;
        double discount = game instanceof GamePremium premium ? premium.getDiskon() : 0;
        double basePrice = free ? 0 : game.getHarga() / (1 - discount / 100.0);
        String sql = """
                INSERT INTO games (id_game,nama_game,genre,id_developer,tipe,harga,diskon,deskripsi,status,diturunkan,warna_1,warna_2)
                VALUES (?,?,?,?,?,?,?,?,?,0,?,?)
                ON CONFLICT(id_game) DO UPDATE SET nama_game=excluded.nama_game,genre=excluded.genre,
                id_developer=excluded.id_developer,tipe=excluded.tipe,harga=excluded.harga,diskon=excluded.diskon,
                deskripsi=excluded.deskripsi,status=excluded.status,alasan_penolakan=NULL
                """;
        String[] colors = paletUntuk(game.getIdGame());
        try (Connection connection = Koneksi.buka(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, game.getIdGame());
            statement.setString(2, game.getNamaGame());
            statement.setString(3, game.getGenre());
            statement.setString(4, game.getDeveloper().getIdDeveloper());
            statement.setString(5, free ? "FREE" : "PREMIUM");
            statement.setDouble(6, basePrice);
            statement.setDouble(7, discount);
            statement.setString(8, game.getDeskripsi());
            statement.setString(9, game.getStatus().name());
            statement.setString(10, colors[0]);
            statement.setString(11, colors[1]);
            statement.executeUpdate();
            try (PreparedStatement stats = connection.prepareStatement("INSERT OR IGNORE INTO statistik_game(id_game,terjual,omzet) VALUES(?,0,0)")) {
                stats.setString(1, game.getIdGame());
                stats.executeUpdate();
            }
        }
    }

    /** Mengubah status review game (APPROVED / REJECTED dan menyimpan alasan penolakan). */
    public void aturStatus(String gameId, GameStatus status, String reason) throws SQLException {
        try (Connection connection = Koneksi.buka(); PreparedStatement statement = connection.prepareStatement("UPDATE games SET status=?, alasan_penolakan=? WHERE id_game=?")) {
            statement.setString(1, status.name());
            statement.setString(2, status == GameStatus.REJECTED ? reason : null);
            statement.setString(3, gameId);
            if (statement.executeUpdate() == 0) throw new SQLException("Game tidak ditemukan.");
        }
    }

    /** Menurunkan atau menampilkan kembali game yang sudah terbit. */
    public void aturPenurunan(String gameId, boolean hidden) throws SQLException {
        try (Connection connection = Koneksi.buka(); PreparedStatement statement = connection.prepareStatement("UPDATE games SET diturunkan=? WHERE id_game=? AND status='APPROVED'")) {
            statement.setInt(1, hidden ? 1 : 0);
            statement.setString(2, gameId);
            if (statement.executeUpdate() == 0) throw new SQLException("Game yang dipilih tidak sedang terbit.");
        }
    }

    /** Menghapus satu game secara permanen. */
    public void hapus(String gameId) throws SQLException {
        try (Connection connection = Koneksi.buka(); PreparedStatement statement = connection.prepareStatement("DELETE FROM games WHERE id_game=?")) {
            statement.setString(1, gameId);
            if (statement.executeUpdate() == 0) throw new SQLException("Game tidak ditemukan.");
        }
    }

    /** Menghitung jumlah game dengan status tertentu (dipakai ringkasan admin). */
    public int hitungBerdasarkanStatus(GameStatus status) throws SQLException {
        try (Connection connection = Koneksi.buka(); PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM games WHERE status=? AND diturunkan=0")) {
            statement.setString(1, status.name());
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1);
            }
        }
    }

    /** Menentukan dua warna kartu game secara deterministik dari ID game. */
    public static String[] paletUntuk(String id) {
        String[] colors = PALETTE[Math.floorMod(id.hashCode(), PALETTE.length)].split("\\|");
        return colors;
    }
}
