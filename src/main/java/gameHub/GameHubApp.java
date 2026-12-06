package gameHub;

import javafx.application.Application;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import gameHub.dao.DatabaseInitializer;

import java.sql.SQLException;

/**
 * Titik masuk aplikasi JavaFX GameHub.
 * Menyiapkan database, memulihkan sesi, lalu membuka halaman login atau dashboard.
 */
public class GameHubApp extends Application {
    /** Menyiapkan database dan menampilkan halaman pertama saat aplikasi dijalankan. */
    @Override
    public void start(Stage stage) {
        try {
            DatabaseInitializer.inisialisasi();
            AppContext context = new AppContext(stage);
            if (context.getPenggunaAktif() == null) context.navigasi("login.fxml", "GameHub | Masuk");
            else context.navigasi("dashboard.fxml", "GameHub | " + context.getPenggunaAktif().getNamaPengguna());
            stage.show();
        } catch (SQLException exception) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database GameHub");
            alert.setHeaderText("Database tidak bisa disiapkan");
            alert.setContentText(exception.getMessage());
            alert.showAndWait();
            stage.close();
        }
    }
}
