package gameHub;

import gameHub.controller.AuthController;
import gameHub.controller.DashboardController;
import gameHub.controller.RegisterController;
import gameHub.model.User;
import gameHub.service.GameHubService;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Konteks aplikasi: menyimpan Stage utama, layanan GameHub, dan pengguna yang
 * sedang login. Class ini juga menjadi tempat perpindahan halaman (navigasi)
 * serta penampil dialog peringatan.
 */
public class AppContext {
    private static final double LEBAR_JENDELA = 1100;
    private static final double TINGGI_JENDELA = 760;

    private final Stage stage;
    private final Scene scene;
    private final GameHubService gameHubService = new GameHubService();
    private User penggunaAktif;

    /**
     * Menyiapkan Stage dan Scene utama. Scene dibuat sekali di sini agar ukuran
     * jendela (termasuk status maximize) tidak di-reset saat berpindah halaman.
     */
    public AppContext(Stage stage) throws SQLException {
        this.stage = stage;
        this.penggunaAktif = gameHubService.pulihkanSesi().orElse(null);

        this.scene = new Scene(new StackPane(), LEBAR_JENDELA, TINGGI_JENDELA);
        var stylesheet = getClass().getResource("/gameHub/view/gamehub.css");
        if (stylesheet != null) {
            scene.getStylesheets().add(stylesheet.toExternalForm());
        }
        stage.setScene(scene);
        stage.setTitle("GameHub");
        stage.setMinWidth(850);
        stage.setMinHeight(600);
    }

    /** Mengambil layanan GameHub yang dipakai semua controller. */
    public GameHubService getLayananGameHub() {
        return gameHubService;
    }

    /** Mengambil pengguna yang sedang login (null jika belum login). */
    public User getPenggunaAktif() {
        return penggunaAktif;
    }

    /** Mengganti pengguna aktif sekaligus menyimpan/menghapus sesi di database. */
    public void setPenggunaAktif(User pengguna) {
        try {
            gameHubService.simpanSesi(pengguna);
            this.penggunaAktif = pengguna;
        } catch (SQLException exception) {
            tampilkanPeringatan(Alert.AlertType.ERROR, "Sesi GameHub", "Sesi tidak bisa disimpan: " + exception.getMessage());
        }
    }

    /**
     * Membuka halaman FXML lain dengan mengganti isi Scene, bukan membuat Scene baru.
     * Dengan cara ini ukuran, posisi, dan status maximize jendela tetap dipertahankan.
     */
    public void navigasi(String fxml, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gameHub/view/" + fxml));
            loader.setControllerFactory(this::buatController);
            Parent root = loader.load();
            scene.setRoot(root);
            stage.setTitle(title);
        } catch (IOException exception) {
            tampilkanPeringatan(Alert.AlertType.ERROR, "Tidak bisa membuka halaman", exception.getMessage());
        }
    }

    /** Membuat controller yang sesuai untuk setiap halaman FXML. */
    private Object buatController(Class<?> controllerType) {
        if (controllerType == AuthController.class) return new AuthController(this);
        if (controllerType == RegisterController.class) return new RegisterController(this);
        if (controllerType == DashboardController.class) return new DashboardController(this);
        throw new IllegalArgumentException("Controller tidak dikenal: " + controllerType.getName());
    }

    /** Menampilkan dialog peringatan/informasi di atas Stage utama. */
    public void tampilkanPeringatan(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.initOwner(stage);
        alert.showAndWait();
    }
}
