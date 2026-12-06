package gameHub.koneksi;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class Koneksi {
    private static final Path DATABASE_PATH = Paths.get(
            System.getProperty("gamehub.database", "database.db")).toAbsolutePath();

    private Koneksi() {
    }

    /**
     * Membuka koneksi SQLite baru ke file database aplikasi.
     * Path dapat diubah lewat -Dgamehub.database, default database.db di folder kerja.
     */
    public static Connection buka() throws SQLException {
        try {
            Path parent = DATABASE_PATH.getParent();
            if (parent != null) Files.createDirectories(parent);
        } catch (Exception exception) {
            throw new SQLException("Folder database tidak bisa dibuat.", exception);
        }

        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + DATABASE_PATH);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            statement.execute("PRAGMA busy_timeout = 5000");
        }
        return connection;
    }

    /** Mengembalikan lokasi file database yang sedang dipakai. */
    public static Path ambilLokasiDatabase() {
        return DATABASE_PATH;
    }
}
