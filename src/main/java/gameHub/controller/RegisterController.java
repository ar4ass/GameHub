package gameHub.controller;

import gameHub.AppContext;
import gameHub.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.SQLException;

/**
 * Controller halaman pendaftaran akun.
 * Kolom nama studio hanya muncul ketika peran yang dipilih adalah Developer.
 */
public class RegisterController {
    private final AppContext context;

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private ComboBox<String> roleChoice;
    @FXML private TextField studioField;
    @FXML private Label studioLabel;
    @FXML private Label messageLabel;

    public RegisterController(AppContext context) {
        this.context = context;
    }

    /** Mengisi pilihan peran dan memasang listener untuk menampilkan kolom studio. */
    @FXML
    private void initialize() {
        roleChoice.getItems().setAll("Customer", "Developer");
        roleChoice.getSelectionModel().selectFirst();
        roleChoice.valueProperty().addListener((observable, oldRole, newRole) -> perbaruiVisibilitasStudio());
        perbaruiVisibilitasStudio();
    }

    /** Tombol Daftar: memvalidasi input lalu menyimpan akun baru ke database. */
    @FXML
    private void daftar() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        String role = roleChoice.getValue();

        if (username.isEmpty() || email.isEmpty() || password.isBlank()) {
            messageLabel.setText("Semua kolom wajib diisi.");
            return;
        }
        if (!password.equals(confirmPassword)) {
            messageLabel.setText("Konfirmasi password tidak cocok.");
            return;
        }
        if (!email.contains("@")) {
            messageLabel.setText("Masukkan alamat email yang valid.");
            return;
        }

        try {
            User user = context.getLayananGameHub().daftar(username, email, password, role,
                    "Developer".equals(role) ? studioField.getText().trim() : null);
            context.setPenggunaAktif(user);
            context.navigasi("dashboard.fxml", "GameHub | " + user.getNamaPengguna());
        } catch (IllegalArgumentException exception) {
            messageLabel.setText(exception.getMessage());
        } catch (SQLException exception) {
            messageLabel.setText("Akun tidak bisa disimpan: " + exception.getMessage());
        }
    }

    /** Kembali ke halaman login tanpa menyimpan data. */
    @FXML
    private void kembaliKeLogin() {
        context.navigasi("login.fxml", "GameHub | Masuk");
    }

    /** Menampilkan atau menyembunyikan kolom nama studio sesuai peran terpilih. */
    private void perbaruiVisibilitasStudio() {
        boolean developer = "Developer".equals(roleChoice.getValue());
        studioField.setVisible(developer);
        studioField.setManaged(developer);
        studioLabel.setVisible(developer);
        studioLabel.setManaged(developer);
    }
}
