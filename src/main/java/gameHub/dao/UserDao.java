package gameHub.dao;

import gameHub.koneksi.Koneksi;

import gameHub.model.Admin;
import gameHub.model.Customer;
import gameHub.model.Developer;
import gameHub.model.User;
import gameHub.service.dto.AccountRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDao {
    /** Hasil percobaan login: akun yang cocok (null jika gagal) dan penanda akun disuspend. */
    public record LoginResult(User pengguna, boolean disuspend) {
    }

    /** Ringkasan akun untuk tombol "Lihat akun demo" pada halaman login. */
    public record LoginHint(String namaPengguna, String email, String kataSandi, String peran) {
    }

    /** Memeriksa kombinasi email/username dan kata sandi, lalu mengembalikan akun yang cocok. */
    public LoginResult autentikasi(String identifier, String password) throws SQLException {
        String column = identifier.contains("@") ? "email" : "username";
        String sql = "SELECT * FROM users WHERE " + column + " = ? COLLATE NOCASE AND password = ? AND profil_internal = 0";
        try (Connection connection = Koneksi.buka(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, identifier);
            statement.setString(2, password);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return new LoginResult(null, false);
                User user = petakanPengguna(result);
                return new LoginResult(result.getInt("aktif") == 1 ? user : null, result.getInt("aktif") == 0);
            }
        }
    }

    /** Mencari satu akun berdasarkan ID user (mis. U001). */
    public Optional<User> cariBerdasarkanId(String id) throws SQLException {
        try (Connection connection = Koneksi.buka(); PreparedStatement statement = connection.prepareStatement("SELECT * FROM users WHERE id_user = ?")) {
            statement.setString(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(petakanPengguna(result)) : Optional.empty();
            }
        }
    }

    /** Mengambil akun yang tersimpan di tabel app_session (login otomatis saat aplikasi dibuka). */
    public Optional<User> pulihkanSesi() throws SQLException {
        String userId = null;
        try (Connection connection = Koneksi.buka(); Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT id_user FROM app_session WHERE slot=1")) {
            if (result.next()) userId = result.getString(1);
        }
        if (userId == null) return Optional.empty();
        try (Connection connection = Koneksi.buka(); PreparedStatement statement = connection.prepareStatement("SELECT * FROM users WHERE id_user=? AND aktif=1 AND profil_internal=0")) {
            statement.setString(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) return Optional.of(petakanPengguna(result));
            }
        }
        hapusSesi();
        return Optional.empty();
    }

    /** Menyimpan ID user ke tabel app_session supaya sesi bisa dipulihkan saat aplikasi dibuka lagi. */
    public void simpanSesi(String userId) throws SQLException {
        try (Connection connection = Koneksi.buka(); PreparedStatement statement = connection.prepareStatement("INSERT INTO app_session(slot,id_user) VALUES(1,?) ON CONFLICT(slot) DO UPDATE SET id_user=excluded.id_user")) {
            statement.setString(1, userId);
            statement.executeUpdate();
        }
    }

    /** Menghapus sesi tersimpan (dipakai saat logout). */
    public void hapusSesi() throws SQLException {
        try (Connection connection = Koneksi.buka(); Statement statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM app_session WHERE slot=1");
        }
    }

    /** Mendaftarkan akun baru dengan peran CUSTOMER. */
    public User daftarkanPembeli(String username, String email, String password) throws SQLException {
        return sisipkanPengguna(username, email, password, "CUSTOMER", null);
    }

    /** Mendaftarkan akun baru dengan peran DEVELOPER beserta nama studionya. */
    public User daftarkanDeveloper(String username, String email, String password, String studio) throws SQLException {
        return sisipkanPengguna(username, email, password, "DEVELOPER", studio);
    }

    /** Menyisipkan akun baru ke tabel users lalu mengembalikan objek User hasil pembacaan ulang. */
    private User sisipkanPengguna(String username, String email, String password, String role, String studio) throws SQLException {
        String id = idBerikutnya("users", "id_user", "U");
        String sql = "INSERT INTO users (id_user, username, email, password, saldo, role, nama_studio) VALUES (?, ?, ?, ?, 0, ?, ?)";
        try (Connection connection = Koneksi.buka(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            statement.setString(2, username);
            statement.setString(3, email);
            statement.setString(4, password);
            statement.setString(5, role);
            statement.setString(6, studio);
            statement.executeUpdate();
        }
        return cariBerdasarkanId(id).orElseThrow(() -> new SQLException("Akun baru tidak ditemukan setelah disimpan."));
    }

    /** Cek apakah username sudah dipakai akun lain. */
    public boolean namaPenggunaSudahAda(String username) throws SQLException {
        return adaData("SELECT 1 FROM users WHERE username = ? COLLATE NOCASE", username);
    }

    /** Cek apakah email sudah dipakai akun lain (tidak membedakan huruf besar/kecil). */
    public boolean emailSudahAda(String email) throws SQLException {
        return adaData("SELECT 1 FROM users WHERE email = ? COLLATE NOCASE", email);
    }

    /** Cek apakah nama studio sudah dipakai developer lain. */
    public boolean studioSudahAda(String studio) throws SQLException {
        return adaData("SELECT 1 FROM users WHERE role='DEVELOPER' AND nama_studio = ? COLLATE NOCASE", studio);
    }

    private boolean adaData(String sql, String value) throws SQLException {
        try (Connection connection = Koneksi.buka(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, value);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    /** Mengambil semua akun (tanpa profil internal) beserta status aktifnya untuk halaman Admin. */
    public List<AccountRecord> daftarAkun() throws SQLException {
        List<AccountRecord> accounts = new ArrayList<>();
        try (Connection connection = Koneksi.buka();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM users WHERE profil_internal=0 ORDER BY role, username");
             ResultSet result = statement.executeQuery()) {
            while (result.next()) accounts.add(new AccountRecord(petakanPengguna(result, false), result.getInt("aktif") == 1));
        }
        return accounts;
    }

    /** Mengambil daftar akun yang bisa dipakai login (untuk tombol akun demo di halaman login). */
    public List<LoginHint> daftarPetunjukLogin() throws SQLException {
        List<LoginHint> hints = new ArrayList<>();
        String sql = "SELECT username, email, password, role FROM users WHERE profil_internal=0 AND aktif=1 "
                + "ORDER BY CASE role WHEN 'CUSTOMER' THEN 1 WHEN 'DEVELOPER' THEN 2 ELSE 3 END, username";
        try (Connection connection = Koneksi.buka();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                hints.add(new LoginHint(result.getString("username"), result.getString("email"),
                        result.getString("password"), result.getString("role")));
            }
        }
        return hints;
    }

    /** Menghitung jumlah akun pengguna (tanpa profil internal) untuk statistik dashboard Admin. */
    public int hitungAkunTerlihat() throws SQLException {
        try (Connection connection = Koneksi.buka(); Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM users WHERE profil_internal=0")) {
            result.next();
            return result.getInt(1);
        }
    }

    /** Mengaktifkan atau menonaktifkan (suspend) akun pembeli/developer. */
    public void setAktif(String userId, boolean active) throws SQLException {
        try (Connection connection = Koneksi.buka(); PreparedStatement statement = connection.prepareStatement("UPDATE users SET aktif=? WHERE id_user=? AND profil_internal=0 AND role <> 'ADMIN'")) {
            statement.setInt(1, active ? 1 : 0);
            statement.setString(2, userId);
            if (statement.executeUpdate() == 0) throw new SQLException("Akun tidak ditemukan atau tidak dapat dinonaktifkan.");
        }
    }

    /** Membaca saldo E-Wallet satu akun langsung dari database. */
    public double ambilSaldo(String userId) throws SQLException {
        try (Connection connection = Koneksi.buka(); PreparedStatement statement = connection.prepareStatement("SELECT saldo FROM users WHERE id_user=?")) {
            statement.setString(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) throw new SQLException("Akun tidak ditemukan.");
                return result.getDouble(1);
            }
        }
    }

    /** Memotong saldo hanya jika saldo mencukupi; dipakai saat checkout dalam transaksi database. */
    public boolean potongSaldoJikaCukup(Connection connection, String userId, double amount) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("UPDATE users SET saldo=saldo-? WHERE id_user=? AND saldo>=?")) {
            statement.setDouble(1, amount);
            statement.setString(2, userId);
            statement.setDouble(3, amount);
            return statement.executeUpdate() == 1;
        }
    }

    /** Menambah saldo pengguna di dalam transaksi database yang sudah dibuka pemanggil. */
    public void tambahSaldo(Connection connection, String userId, double amount) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("UPDATE users SET saldo=saldo+? WHERE id_user=?")) {
            statement.setDouble(1, amount);
            statement.setString(2, userId);
            if (statement.executeUpdate() == 0) throw new SQLException("Akun tidak ditemukan.");
        }
    }

    /** Membuat ID berurutan berikutnya, mis. U007 atau G005. */
    public String idBerikutnya(String table, String column, String prefix) throws SQLException {
        if (!List.of("users", "games", "transaksi").contains(table)) throw new IllegalArgumentException("Tabel ID tidak dikenal.");
        if (!List.of("id_user", "id_game", "id_transaksi").contains(column)) throw new IllegalArgumentException("Kolom ID tidak dikenal.");
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTR(" + column + ", ?) AS INTEGER)),0)+1 FROM " + table + " WHERE " + column + " LIKE ?";
        int number;
        try (Connection connection = Koneksi.buka(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, prefix.length() + 1);
            statement.setString(2, prefix + "%");
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                number = result.getInt(1);
            }
        }
        return prefix + String.format("%03d", number);
    }

    /** Mengubah baris tabel users menjadi objek User sesuai peran (Admin/Customer/Developer). */
    public static User petakanPengguna(ResultSet result) throws SQLException {
        return petakanPengguna(result, true);
    }

    private static User petakanPengguna(ResultSet result, boolean includeBalance) throws SQLException {
        String id = result.getString("id_user");
        String username = result.getString("username");
        String email = result.getString("email");
        String password = result.getString("password");
        String role = result.getString("role");
        User user = switch (role) {
            case "ADMIN" -> new Admin(id, username, email, password);
            case "CUSTOMER" -> new Customer(id, username, email, password);
            case "DEVELOPER" -> new Developer(id, username, email, password, result.getString("nama_studio"));
            default -> throw new SQLException("Peran akun tidak dikenal: " + role);
        };
        double balance = includeBalance ? result.getDouble("saldo") : 0;
        if (balance > 0) user.tambahSaldo(balance);
        return user;
    }
}
