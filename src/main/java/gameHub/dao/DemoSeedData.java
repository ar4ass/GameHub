package gameHub.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Data contoh (seed) yang diisikan saat database masih kosong.
 * Berisi akun demo (pembeli, developer, admin), 13 game, statistik penjualan, dan notifikasi.
 */
final class DemoSeedData {
    private static final String[][] GAMES = {
        {"G01", "Neon Drift", "Racing", "Pixel Forge", "249000", "20", "#0EA5E9", "#6D28D9", "Balapan malam hari di kota neon dengan drift ala arcade dan multiplayer hingga 8 pemain.", "530"},
        {"G02", "Shadow Realm", "RPG", "Mythwood Studio", "399000", "30", "#4C1D95", "#0F172A", "Jelajahi dunia gelap penuh rahasia dan tentukan akhir kisahmu sendiri.", "344"},
        {"G03", "Arena Legends", "Action", "Ironcore", "299000", "0", "#DC2626", "#7C2D12", "Pertarungan arena cepat 5 lawan 5 dengan puluhan karakter.", "287"},
        {"G04", "Goal Rush 26", "Sports", "Kickoff Labs", "449000", "15", "#16A34A", "#065F46", "Sepak bola musim terbaru dengan liga lengkap dan online ranked.", "198"},
        {"G05", "Pixel Quest", "Indie", "Tiny Owl", "89000", "10", "#F59E0B", "#B45309", "Petualangan pixel art yang hangat dengan teka-teki cerdas.", "412"},
        {"G06", "Turbo Circuit", "Racing", "Redline Games", "199000", "25", "#F97316", "#9A3412", "Sirkuit profesional, tuning mobil, dan time attack mingguan.", "156"},
        {"G07", "Dragon's Oath", "RPG", "Mythwood Studio", "499000", "50", "#1D63E8", "#6D28D9", "Epik fantasi dunia terbuka: bangun ikatan dengan naga dan taklukkan benua.", "610"},
        {"G08", "Cyber Strike", "Action", "Voltage", "349000", "0", "#06B6D4", "#1E3A8A", "Aksi tembak futuristik dengan parkour dan kampanye co-op.", "221"},
        {"G09", "Star Harbor", "Indie", "Tiny Owl", "129000", "20", "#8B5CF6", "#1E1B4B", "Kelola pelabuhan antariksa kecil dan temukan rahasia galaksi.", "268"},
        {"G10", "Block Party", "Indie", "Open Door", "0", "0", "#EC4899", "#7C3AED", "Game puzzle santai yang seru dimainkan bersama teman. Gratis selamanya.", "950"},
        {"G11", "Sky Racers Lite", "Racing", "Redline Games", "0", "0", "#38BDF8", "#0369A1", "Versi ringan balapan udara dengan 5 trek gratis.", "720"},
        {"G12", "Mini Arena", "Action", "Ironcore", "0", "0", "#F43F5E", "#4C0519", "Duel singkat 1 lawan 1 untuk pemanasan.", "480"},
        {"G13", "Moon Garden", "Indie", "Tiny Owl", "99000", "0", "#16A34A", "#065F46", "Kebun bulan yang tenang: tanam, rawat, dan temukan kejutan tiap malam.", "0"}
    };

    private DemoSeedData() {
    }

    /** Mengisi data demo (akun, game, statistik, dan notifikasi) pada database kosong. */
    static void sisipkan(Connection connection) throws SQLException {
        try (PreparedStatement user = connection.prepareStatement("INSERT INTO users (id_user, username, email, password, saldo, role, nama_studio, profil_internal) VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
            sisipkanPengguna(user, "U001", "gamer", "gamer@gamehub.local", "123456", 150_000, "CUSTOMER", null, false);
            sisipkanPengguna(user, "U002", "tinyowl", "tinyowl@gamehub.local", "123456", 0, "DEVELOPER", "Tiny Owl", false);
            sisipkanPengguna(user, "U003", "pixelforge", "pixelforge@gamehub.local", "123456", 0, "DEVELOPER", "Pixel Forge", false);
            sisipkanPengguna(user, "U004", "admin", "admin@gamehub.local", "admin123", 0, "ADMIN", null, false);

            String[] studios = {"Mythwood Studio", "Ironcore", "Kickoff Labs", "Redline Games", "Voltage", "Open Door"};
            int nextId = 5;
            for (String studio : studios) {
                String suffix = String.valueOf(nextId);
                String username = "studio" + suffix;
                sisipkanPengguna(user, "U" + String.format("%03d", nextId), username, username + "@gamehub.local", "internal-profile", 0,
                        "DEVELOPER", studio, true);
                nextId++;
            }
        }

        try (PreparedStatement game = connection.prepareStatement("INSERT INTO games (id_game, nama_game, genre, id_developer, tipe, harga, diskon, deskripsi, status, warna_1, warna_2) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            for (String[] row : GAMES) {
                boolean free = Double.parseDouble(row[4]) == 0;
                game.setString(1, row[0]);
                game.setString(2, row[1]);
                game.setString(3, row[2]);
                game.setString(4, idStudio(row[3]));
                game.setString(5, free ? "FREE" : "PREMIUM");
                game.setDouble(6, Double.parseDouble(row[4]));
                game.setDouble(7, free ? 0 : Double.parseDouble(row[5]));
                game.setString(8, row[8]);
                game.setString(9, row[0].equals("G13") ? "PENDING" : "APPROVED");
                game.setString(10, row[6]);
                game.setString(11, row[7]);
                game.executeUpdate();

                int sold = Integer.parseInt(row[9]);
                double hargaFinal = Double.parseDouble(row[4]) * (1 - Double.parseDouble(row[5]) / 100.0);
                try (PreparedStatement stats = connection.prepareStatement("INSERT INTO statistik_game (id_game, terjual, omzet) VALUES (?, ?, ?)")) {
                    stats.setString(1, row[0]);
                    stats.setInt(2, sold);
                    stats.setDouble(3, sold * hargaFinal);
                    stats.executeUpdate();
                }
            }
        }
        try (PreparedStatement notice = connection.prepareStatement("INSERT INTO notifikasi (id_user, pesan) VALUES (?, ?)")) {
            notice.setString(1, "U001"); notice.setString(2, "Selamat datang di GameHub!"); notice.executeUpdate();
            notice.setString(1, "U004"); notice.setString(2, "Moon Garden dari Tiny Owl menunggu review."); notice.executeUpdate();
        }
    }

    /** Menyisipkan satu akun demo ke tabel users; internal=true berarti profil studio tanpa akses login. */
    private static void sisipkanPengguna(PreparedStatement statement, String id, String username, String email,
                                   String password, double balance, String role, String studio, boolean internal)
            throws SQLException {
        statement.setString(1, id);
        statement.setString(2, username);
        statement.setString(3, email);
        statement.setString(4, password);
        statement.setDouble(5, balance);
        statement.setString(6, role);
        statement.setString(7, studio);
        statement.setInt(8, internal ? 1 : 0);
        statement.executeUpdate();
    }

    /** Memetakan nama studio demo menjadi ID developer yang sesuai. */
    private static String idStudio(String studio) {
        return switch (studio) {
            case "Tiny Owl" -> "U002";
            case "Pixel Forge" -> "U003";
            case "Mythwood Studio" -> "U005";
            case "Ironcore" -> "U006";
            case "Kickoff Labs" -> "U007";
            case "Redline Games" -> "U008";
            case "Voltage" -> "U009";
            case "Open Door" -> "U010";
            default -> throw new IllegalArgumentException("Studio seed tidak dikenal: " + studio);
        };
    }
}
