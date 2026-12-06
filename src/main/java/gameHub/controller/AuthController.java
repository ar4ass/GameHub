package gameHub.controller;

import gameHub.AppContext;
import gameHub.model.User;
import gameHub.dao.UserDao;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.util.List;

/**
 * Controller halaman login.
 * Menerima email/username + kata sandi, memvalidasi lewat GameHubService.masuk(),
 * lalu membuka halaman dashboard bila berhasil.
 */
public class AuthController {
    private final AppContext context;

    @FXML private TextField identifierField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    public AuthController(AppContext context) {
        this.context = context;
    }

    /** Tombol Masuk: memeriksa akun lalu menyimpan sesi dan pindah ke dashboard. */
    @FXML
    private void masuk() {
        String identifier = identifierField.getText().trim();
        String password = passwordField.getText();
        if (identifier.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Email/username dan password harus diisi.");
            return;
        }

        try {
            UserDao.LoginResult result = context.getLayananGameHub().masuk(identifier, password);
            User user = result.pengguna();
            if (user == null) {
                messageLabel.setText(result.disuspend()
                        ? "Akun ini sedang disuspend oleh Admin."
                        : "Email/username atau password tidak cocok.");
                return;
            }
            context.setPenggunaAktif(user);
            context.navigasi("dashboard.fxml", "GameHub | " + user.getNamaPengguna());
        } catch (SQLException exception) {
            messageLabel.setText("Database gagal dibaca: " + exception.getMessage());
        }
    }

    /** Membuka halaman pendaftaran akun baru. */
    @FXML
    private void bukaPendaftaran() {
        context.navigasi("register.fxml", "GameHub | Buat Akun");
    }

    /** Menampilkan daftar akun demo yang tersimpan di database. */
    @FXML
    private void tampilkanAkunDemo() {
        try {
            List<UserDao.LoginHint> hints = context.getLayananGameHub().ambilPetunjukLogin();
            if (hints.isEmpty()) {
                context.tampilkanPeringatan(Alert.AlertType.INFORMATION, "Akun GameHub",
                        "Belum ada akun di database. Silakan buat akun baru terlebih dahulu.");
                return;
            }
            StringBuilder text = new StringBuilder("Masuk memakai email dan password berikut:\n\n");
            for (UserDao.LoginHint hint : hints) {
                text.append(namaPeran(hint.peran())).append(": ").append(hint.email())
                        .append("\n    password: ").append(hint.kataSandi())
                        .append("  (username: ").append(hint.namaPengguna()).append(")\n");
            }
            context.tampilkanPeringatan(Alert.AlertType.INFORMATION, "Akun yang tersimpan di database", text.toString());
        } catch (SQLException exception) {
            messageLabel.setText("Daftar akun gagal dibaca: " + exception.getMessage());
        }
    }

    /** Menerjemahkan kode peran database menjadi label yang ramah pengguna. */
    private String namaPeran(String role) {
        return switch (role) {
            case "CUSTOMER" -> "Pemain";
            case "DEVELOPER" -> "Developer";
            case "ADMIN" -> "Admin";
            default -> role;
        };
    }
}
