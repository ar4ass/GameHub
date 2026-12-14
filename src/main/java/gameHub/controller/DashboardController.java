package gameHub.controller;

import gameHub.AppContext;
import gameHub.dao.MarketplaceDao;
import gameHub.model.Admin;
import gameHub.model.Customer;
import gameHub.model.Developer;
import gameHub.model.FreeGame;
import gameHub.model.Game;
import gameHub.model.GamePremium;
import gameHub.model.GameStatus;
import gameHub.model.Payment;
import gameHub.model.Transaction;
import gameHub.model.TransactionItem;
import gameHub.model.User;
import gameHub.report.ReceiptReportService;
import gameHub.service.GameHubService;
import gameHub.service.ReceiptAssembler;
import gameHub.service.dto.AccountRecord;
import gameHub.service.dto.AdminSummary;
import gameHub.service.dto.BalanceRecord;
import gameHub.service.dto.DeveloperSummary;
import gameHub.service.dto.GameRecord;
import gameHub.service.dto.NotificationRecord;
import gameHub.service.dto.TransactionRecord;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.util.StringConverter;
import javafx.fxml.FXML;

import java.awt.Desktop;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Controller utama aplikasi setelah login.
 * Menyusun seluruh halaman dashboard (Store, Keranjang, Pembayaran, Struk, Library,
 * Saldo, Profil, halaman Developer, dan halaman Admin) langsung dari kode Java,
 * serta menangani aksi pengguna seperti beli, top up, review, dan cetak struk.
 */
public class DashboardController {
    private static final List<String> GENRES = List.of("Semua", "Action", "RPG", "Sports", "Racing", "Indie");
    private static final List<String> REJECTION_REASONS = List.of(
            "Konten tidak sesuai kebijakan", "Deskripsi kurang lengkap", "Harga tidak wajar");

    private final AppContext context;
    private final GameHubService service;
    private final ReceiptReportService reportService = new ReceiptReportService();
    private String page;
    private String searchText = "";
    private String selectedGenre = "Semua";
    private String selectedGameId;
    private String selectedReceiptId;
    private String editingGameId;
    private String previousPage = "store";

    @FXML private Label welcomeLabel;
    @FXML private Label balanceLabel;
    @FXML private Button cartButton;
    @FXML private Button notificationButton;
    @FXML private Button profileButton;
    @FXML private Button logoutButton;
    @FXML private HBox navBar;
    @FXML private VBox contentRoot;

    public DashboardController(AppContext context) {
        this.context = context;
        this.service = context.getLayananGameHub();
    }

    /** Menyiapkan halaman awal sesuai peran pengguna setelah dashboard dimuat. */
    @FXML
    private void initialize() {
        User user = context.getPenggunaAktif();
        if (user == null) {
            context.navigasi("login.fxml", "GameHub | Masuk");
            return;
        }
        welcomeLabel.setText(user.getNamaPengguna() + "  |  " + user.getEmail() + "  |  " + namaPeran(user));
        boolean customer = user instanceof Customer;
        cartButton.setVisible(customer);
        cartButton.setManaged(customer);
        balanceLabel.setVisible(customer);
        balanceLabel.setManaged(customer);

        if (user instanceof Customer) page = "store";
        else if (user instanceof Developer) page = "dev-dashboard";
        else page = "admin-dashboard";
        bangunNavigasi();
        segarkanHeader();
        tampilkanHalaman();
    }

    /** Menyusun tombol navigasi di bagian atas sesuai peran pengguna. */
    private void bangunNavigasi() {
        navBar.getChildren().clear();
        User user = context.getPenggunaAktif();
        if (user instanceof Customer) {
            tambahNavigasi("STORE", "store");
            tambahNavigasi("LIBRARY", "library");
            tambahNavigasi("SALDO", "balance");
        } else if (user instanceof Developer) {
            tambahNavigasi("DASHBOARD", "dev-dashboard");
            tambahNavigasi("TAMBAH GAME", "game-form");
        } else if (user instanceof Admin) {
            tambahNavigasi("DASHBOARD", "admin-dashboard");
            tambahNavigasi("REVIEW", "review");
            tambahNavigasi("KATALOG", "admin-games");
            tambahNavigasi("AKUN", "accounts");
            tambahNavigasi("TRANSAKSI", "transactions");
        }
    }

    /** Menambahkan satu tombol navigasi ke bilah atas dan menandainya aktif bila sedang dibuka. */
    private void tambahNavigasi(String label, String target) {
        Button button = new Button(label);
        button.getStyleClass().add("nav-button");
        if (target.equals(page)) button.getStyleClass().add("selected");
        button.setOnAction(event -> bukaHalaman(target));
        navBar.getChildren().add(button);
    }

    /** Berpindah halaman: menyimpan halaman tujuan, memperbarui navigasi, lalu merender ulang isi. */
    private void bukaHalaman(String target) {
        page = target;
        bangunNavigasi();
        tampilkanHalaman();
    }

    /** Merender ulang isi halaman sesuai nilai page dan menangani error database. */
    private void tampilkanHalaman() {
        contentRoot.getChildren().clear();
        contentRoot.setSpacing(16);
        contentRoot.setPadding(new Insets(24, 26, 34, 26));
        try {
            switch (page) {
                case "store" -> tampilkanToko();
                case "detail" -> tampilkanDetail();
                case "cart" -> tampilkanKeranjang();
                case "checkout" -> tampilkanPembayaran();
                case "receipt" -> tampilkanStruk();
                case "library" -> tampilkanKoleksi();
                case "balance" -> tampilkanSaldo();
                case "profile" -> tampilkanProfil();
                case "dev-dashboard" -> tampilkanDashboardDeveloper();
                case "game-form" -> tampilkanFormGame();
                case "admin-dashboard" -> tampilkanDashboardAdmin();
                case "review" -> tampilkanReview();
                case "admin-games" -> tampilkanKatalogAdmin();
                case "accounts" -> tampilkanAkun();
                case "transactions" -> tampilkanTransaksi();
                case "notifications" -> tampilkanDaftarNotifikasi();
                default -> tampilkanToko();
            }
        } catch (SQLException exception) {
            contentRoot.getChildren().setAll(judul("Database error", exception.getMessage()));
        }
        segarkanHeader();
    }

    /** Menampilkan katalog game terbit lengkap dengan kotak pencarian dan filter genre. */
    private void tampilkanToko() throws SQLException {
        contentRoot.getChildren().add(judul("STORE", "Cari game dan temukan permainan berikutnya."));
        TextField search = new TextField(searchText);
        search.setPromptText("Cari game...");
        search.setOnAction(event -> { searchText = search.getText().trim(); tampilkanHalaman(); });
        Button searchButton = tombol("CARI", "secondary-button", () -> { searchText = search.getText().trim(); tampilkanHalaman(); });
        HBox searchRow = new HBox(10, search, searchButton);
        HBox.setHgrow(search, Priority.ALWAYS);
        contentRoot.getChildren().add(searchRow);

        HBox genres = new HBox(8);
        for (String genre : GENRES) {
            Button chip = tombol(genre, genre.equals(selectedGenre) ? "chip selected" : "chip", () -> {
                selectedGenre = genre;
                tampilkanHalaman();
            });
            genres.getChildren().add(chip);
        }
        contentRoot.getChildren().add(genres);

        List<GameRecord> games = service.cariDiToko(searchText, selectedGenre);
        if (games.isEmpty()) {
            contentRoot.getChildren().add(kartuKosong("Game tidak ditemukan."));
            return;
        }
        FlowPane grid = new FlowPane(14, 14);
        grid.setPrefWrapLength(850);
        for (GameRecord game : games) grid.getChildren().add(kartuGame(game));
        contentRoot.getChildren().add(grid);
    }

    /** Membuat satu kartu game (gambar, judul, genre, harga, tombol DETAIL) untuk grid Store. */
    private Node kartuGame(GameRecord record) {
        Game game = record.game();
        VBox card = new VBox(9);
        card.getStyleClass().add("game-card");
        card.setPrefWidth(238);
        card.getChildren().add(gambarGame(record, 124));
        card.getChildren().add(teks(game.getNamaGame(), "card-title"));
        card.getChildren().add(teks(game.getGenre() + "  ·  " + record.studio(), "muted"));
        card.getChildren().add(teks(teksHarga(record), game instanceof FreeGame ? "price-free" : "price"));
        card.getChildren().add(tombol("DETAIL GAME", "secondary-button", () -> {
            selectedGameId = game.getIdGame();
            bukaHalaman("detail");
        }));
        return card;
    }

    /** Menampilkan detail satu game beserta tombol beli/klaim yang sesuai status kepemilikan. */
    private void tampilkanDetail() throws SQLException {
        GameRecord record = service.ambilGame(selectedGameId).orElse(null);
        if (record == null || record.game().getStatus() != GameStatus.APPROVED || record.disembunyikan()) {
            contentRoot.getChildren().addAll(judul("DETAIL GAME", "Game ini tidak tersedia di Store."),
                    tombol("KEMBALI KE STORE", "primary-button", () -> bukaHalaman("store")));
            return;
        }
        Game game = record.game();
        contentRoot.getChildren().add(judul("DETAIL GAME", "Informasi lengkap sebelum membeli."));
        HBox hero = new HBox(24, gambarGame(record, 280));
        GridPane details = new GridPane();
        details.setHgap(12);
        details.setVgap(10);
        tambahDetail(details, 0, "Nama Game", game.getNamaGame());
        tambahDetail(details, 1, "Genre", game.getGenre());
        tambahDetail(details, 2, "Developer", record.studio());
        tambahDetail(details, 3, "Tipe", game instanceof FreeGame ? "Gratis" : "Premium");
        tambahDetail(details, 4, "Diskon", teksDiskon(game));
        tambahDetail(details, 5, "Harga", teksHarga(record));
        HBox.setHgrow(details, Priority.ALWAYS);
        hero.getChildren().add(details);
        contentRoot.getChildren().add(hero);
        contentRoot.getChildren().add(kartu(teks(game.getDeskripsi(), "body-text")));

        Customer customer = (Customer) context.getPenggunaAktif();
        boolean owned = service.ambilKoleksi(customer).stream().anyMatch(item -> item.game().getIdGame().equals(game.getIdGame()));
        boolean inCart = service.ambilKeranjang(customer).stream().anyMatch(item -> item.game().getIdGame().equals(game.getIdGame()));
        HBox actions = new HBox(10);
        if (owned) {
            Button ownedButton = tombol("SUDAH DIMILIKI", "secondary-button", () -> { });
            ownedButton.setDisable(true);
            actions.getChildren().add(ownedButton);
        } else if (game instanceof FreeGame) {
            actions.getChildren().add(tombol("AMBIL GRATIS", "primary-button", () -> ambilGameGratis(game)));
        } else {
            Button cartAction = tombol(inCart ? "SUDAH DI KERANJANG" : "TAMBAH KE KERANJANG", "primary-button", () -> tambahKeKeranjang(game));
            cartAction.setDisable(inCart);
            actions.getChildren().add(cartAction);
        }
        actions.getChildren().add(tombol("KEMBALI", "secondary-button", () -> bukaHalaman("store")));
        contentRoot.getChildren().add(actions);
    }

    /** Menampilkan isi keranjang pembeli beserta total harga dan tombol aksi. */
    private void tampilkanKeranjang() throws SQLException {
        Customer customer = (Customer) context.getPenggunaAktif();
        List<GameRecord> games = service.ambilKeranjang(customer);
        contentRoot.getChildren().add(judul("KERANJANG", "Periksa game pilihanmu sebelum checkout."));
        if (games.isEmpty()) {
            contentRoot.getChildren().add(kartuKosong("Keranjangmu masih kosong."));
            contentRoot.getChildren().add(tombol("KE STORE", "primary-button", () -> bukaHalaman("store")));
            return;
        }
        double total = customer.getKeranjang().hitungTotal();
        for (GameRecord game : games) {
            HBox row = barisKartu(game.game().getNamaGame(), game.game().getGenre() + " · " + game.studio(), teksHarga(game),
                    tombol("HAPUS", "danger-button", () -> hapusDariKeranjang(game.game().getIdGame())));
            contentRoot.getChildren().add(row);
        }
        VBox summary = kartu(teks("TOTAL", "muted"), teks(formatRupiah(total), "large-price"),
                new HBox(10, tombol("CHECKOUT", "primary-button", () -> bukaHalaman("checkout")),
                        tombol("LANJUT BELANJA", "secondary-button", () -> bukaHalaman("store")),
                        tombol("KOSONGKAN", "danger-button", () -> kosongkanKeranjang())));
        contentRoot.getChildren().add(summary);
    }

    /** Menampilkan form pembayaran E-Wallet/Transfer Bank beserta ringkasan pesanan. */
    private void tampilkanPembayaran() throws SQLException {
        Customer customer = (Customer) context.getPenggunaAktif();
        List<GameRecord> games = service.ambilKeranjang(customer);
        contentRoot.getChildren().add(judul("PEMBAYARAN", "Pilih metode pembayaran dan cek ringkasan pesanan."));
        if (games.isEmpty()) {
            contentRoot.getChildren().add(kartuKosong("Belum ada pesanan."));
            contentRoot.getChildren().add(tombol("KE STORE", "primary-button", () -> bukaHalaman("store")));
            return;
        }
        double total = customer.getKeranjang().hitungTotal();
        ComboBox<String> paymentMethod = new ComboBox<>(FXCollections.observableArrayList("E-Wallet", "Transfer Bank"));
        paymentMethod.getSelectionModel().selectFirst();
        TextField bankField = new TextField();
        bankField.setPromptText("8 sampai 16 digit nomor rekening");
        bankField.setDisable(true);
        paymentMethod.valueProperty().addListener((observable, oldValue, newValue) -> bankField.setDisable(!"Transfer Bank".equals(newValue)));
        VBox payForm = kartu(teks("METODE PEMBAYARAN", "field-label"), paymentMethod,
                barisDetail("ID Transaksi", service.idTransaksiBerikutnya()),
                barisDetail("Tanggal", java.time.LocalDate.now().format(
                        java.time.format.DateTimeFormatter.ofPattern("d MMMM yyyy", java.util.Locale.forLanguageTag("id-ID")))),
                teks("Saldo E-Wallet: " + formatRupiah(customer.getSaldo()), "muted"),
                teks("Nomor Rekening", "field-label"), bankField,
                teks("Transfer bank disimulasikan; tidak ada pembayaran sungguhan.", "muted"));
        VBox summary = kartu(teks("RINGKASAN PESANAN", "section-title"));
        for (GameRecord item : games) summary.getChildren().add(new HBox(10,
                teks(item.game().getNamaGame(), "body-text"), pengisi(), teks(teksHarga(item), "price")));
        summary.getChildren().add(new Separator());
        summary.getChildren().add(teks("Total  " + formatRupiah(total), "large-price"));
        contentRoot.getChildren().addAll(payForm, summary,
                new HBox(10, tombol("BAYAR", "primary-button", () -> prosesPembayaran(paymentMethod.getValue(), bankField.getText())),
                        tombol("BATAL", "secondary-button", () -> bukaHalaman("cart"))));
    }

    /** Menampilkan struk pembelian dari database dan tombol cetak PDF JasperReports. */
    private void tampilkanStruk() throws SQLException {
        TransactionRecord receipt = service.ambilStruk(selectedReceiptId).orElse(null);
        if (receipt == null) {
            contentRoot.getChildren().add(judul("STRUK PEMBELIAN", "Transaksi tidak ditemukan."));
            return;
        }
        Customer buyer = context.getPenggunaAktif() instanceof Customer customer ? customer : null;
        ReceiptAssembler.Receipt detail = service.ambilDetailStruk(receipt.id(), buyer);
        Transaction transaction = detail.transaksi();
        Payment payment = detail.pembayaran();
        contentRoot.getChildren().add(judul("STRUK PEMBELIAN", "Terima kasih sudah bermain bersama GameHub."));
        contentRoot.getChildren().add(tampilanLogo(110));
        contentRoot.getChildren().add(kartu(barisDetail("ID Transaksi", transaction.getIdTransaksi()),
                barisDetail("Tanggal", transaction.getTanggalTransaksi().format(ReceiptAssembler.FORMAT_TANGGAL_DATABASE)),
                barisDetail("Pembeli", receipt.pembeli()), barisDetail("Metode Bayar", payment.getMetode()),
                barisDetail("Status", transaction.getStatus().teksStatus())));
        contentRoot.getChildren().add(teks("ITEM PEMBELIAN", "section-title"));
        for (TransactionItem item : transaction.getDaftarItem()) contentRoot.getChildren().add(barisKartu(item.getNamaGame(), "", formatRupiah(item.getHarga()), null));
        contentRoot.getChildren().add(kartu(teks("TOTAL  " + formatRupiah(transaction.getTotalHarga()), "large-price")));
        HBox actions = new HBox(10);
        actions.getChildren().add(tombol("CETAK STRUK", "secondary-button", this::cetakStruk));
        if (context.getPenggunaAktif() instanceof Customer) actions.getChildren().add(tombol("KE LIBRARY", "primary-button", () -> bukaHalaman("library")));
        actions.getChildren().add(tombol("KEMBALI", "secondary-button", () -> bukaHalaman(previousPage)));
        contentRoot.getChildren().add(actions);
    }

    /** Menampilkan library pembeli berisi game yang sudah dimiliki. */
    private void tampilkanKoleksi() throws SQLException {
        Customer customer = (Customer) context.getPenggunaAktif();
        List<GameRecord> games = service.ambilKoleksi(customer);
        contentRoot.getChildren().add(judul("LIBRARY", "Koleksi game yang kamu miliki."));
        if (games.isEmpty()) {
            contentRoot.getChildren().add(kartuKosong("Library masih kosong."));
            contentRoot.getChildren().add(tombol("KE STORE", "primary-button", () -> bukaHalaman("store")));
            return;
        }
        FlowPane grid = new FlowPane(14, 14);
        for (GameRecord record : games) {
            VBox item = new VBox(8, gambarGame(record, 110), teks(record.game().getNamaGame(), "card-title"),
                    teks(record.game().getGenre() + " · " + record.studio(), "muted"),
                    tombol("MAIN", "primary-button", () -> context.tampilkanPeringatan(Alert.AlertType.INFORMATION,
                            "Library", "Menjalankan " + record.game().getNamaGame() + "...")));
            item.getStyleClass().add("game-card");
            item.setPrefWidth(235);
            grid.getChildren().add(item);
        }
        contentRoot.getChildren().add(grid);
    }

    /** Menampilkan saldo E-Wallet, form top up, dan riwayat saldo/transaksi pembeli. */
    private void tampilkanSaldo() throws SQLException {
        Customer customer = (Customer) context.getPenggunaAktif();
        contentRoot.getChildren().add(judul("SALDO", "Kelola E-Wallet dan lihat riwayat transaksi."));
        contentRoot.getChildren().add(kartu(teks("Saldo E-Wallet", "muted"), teks(formatRupiah(customer.getSaldo()), "large-price")));
        TextField amount = new TextField();
        amount.setPromptText("Jumlah top up, mis. 100000");
        HBox form = new HBox(10, amount, tombol("TOP UP", "primary-button", () -> lakukanTopUp(amount.getText())));
        HBox.setHgrow(amount, Priority.ALWAYS);
        contentRoot.getChildren().add(form);
        HBox chips = new HBox(8);
        for (int value : List.of(50_000, 100_000, 250_000, 500_000)) {
            chips.getChildren().add(tombol(formatRupiah(value), "chip", () -> { amount.setText(String.valueOf(value)); }));
        }
        contentRoot.getChildren().add(chips);
        contentRoot.getChildren().add(teks("RIWAYAT SALDO", "section-title"));
        for (BalanceRecord record : service.ambilRiwayatSaldo(customer)) {
            contentRoot.getChildren().add(barisKartu(record.tanggal(), record.keterangan(), formatRupiahBertanda(record.jumlah()), null));
        }
        contentRoot.getChildren().add(teks("RIWAYAT TRANSAKSI", "section-title"));
        for (TransactionRecord transaction : service.ambilTransaksiPembeli(customer)) {
            contentRoot.getChildren().add(barisKartu(transaction.id(), transaction.tanggal() + " · " + transaction.metode(),
                    formatRupiah(transaction.total()), tombol("STRUK", "secondary-button", () -> bukaStruk(transaction.id(), "balance"))));
        }
    }

    /** Menampilkan informasi akun yang sedang login; isi detail menyesuaikan peran pengguna. */
    private void tampilkanProfil() throws SQLException {
        User user = context.getPenggunaAktif();
        contentRoot.getChildren().add(judul("PROFIL", "Informasi akun GameHub."));
        VBox details = kartu(barisDetail("ID User", user.getIdUser()), barisDetail("Username", user.getNamaPengguna()),
                barisDetail("Email", user.getEmail()), barisDetail("Peran", namaPeran(user)));
        if (user instanceof Customer customer) {
            details.getChildren().add(barisDetail("Saldo", formatRupiah(customer.getSaldo())));
            try {
                service.ambilKoleksi(customer);
                details.getChildren().add(barisDetail("Game di Library", String.valueOf(customer.getKoleksi().getJumlahGame())));
            } catch (SQLException exception) {
                details.getChildren().add(barisDetail("Library", "Gagal dibaca"));
            }
        }
        if (user instanceof Developer developer) {
            DeveloperSummary summary = service.ringkasanDeveloper(developer);
            details.getChildren().addAll(barisDetail("Studio", developer.getNamaStudio()),
                    barisDetail("Game Saya", String.valueOf(summary.jumlahGame())),
                    barisDetail("Total Terjual", String.valueOf(summary.jumlahPenjualan())),
                    barisDetail("Pendapatan (70%)", formatRupiah(summary.pendapatan())));
        }
        if (user instanceof Admin) {
            AdminSummary summary = service.ringkasanAdmin();
            details.getChildren().addAll(barisDetail("Total Akun", String.valueOf(summary.jumlahAkun())),
                    barisDetail("Game Terbit", String.valueOf(summary.gameTerbit())),
                    barisDetail("Antrean Review", String.valueOf(summary.gameDalamReview())));
        }
        contentRoot.getChildren().add(details);
        HBox actions = new HBox(10);
        if (user instanceof Customer) {
            actions.getChildren().add(tombol("LIHAT SALDO", "primary-button", () -> bukaHalaman("balance")));
        }
        actions.getChildren().add(tombol("KELUAR", "danger-button", this::keluar));
        contentRoot.getChildren().add(actions);
    }

    /** Menampilkan ringkasan penjualan developer dan daftar game miliknya. */
    private void tampilkanDashboardDeveloper() throws SQLException {
        Developer developer = (Developer) context.getPenggunaAktif();
        DeveloperSummary summary = service.ringkasanDeveloper(developer);
        contentRoot.getChildren().add(judul("DASHBOARD DEVELOPER", developer.getNamaStudio()));
        FlowPane stats = new FlowPane(12, 12);
        stats.getChildren().addAll(kartuStatistik(String.valueOf(summary.jumlahGame()), "Game saya"),
                kartuStatistik(String.valueOf(summary.jumlahPenjualan()), "Total terjual"),
                kartuStatistik(formatRupiah(summary.pendapatan()), "Pendapatan (70%)"));
        contentRoot.getChildren().add(stats);
        contentRoot.getChildren().add(new HBox(10, teks("GAME SAYA", "section-title"), pengisi(),
                tombol("TAMBAH GAME", "primary-button", () -> { editingGameId = null; bukaHalaman("game-form"); })));
        for (GameRecord record : service.ambilGameDeveloper(developer)) {
            Game game = record.game();
            VBox info = new VBox(5, teks(game.getNamaGame() + " · " + game.getGenre(), "card-title"),
                    lencanaStatus(record), teks(teksHarga(record) + " · Terjual " + record.terjual(), "muted"),
                    teks("Pendapatan: " + formatRupiah(record.pendapatan() * 0.70), "muted"));
            if (record.alasanPenolakan() != null && !record.alasanPenolakan().isBlank()) {
                info.getChildren().add(teks("Alasan: " + record.alasanPenolakan(), "warning-text"));
            }
            HBox actions = new HBox(8, tombol("EDIT", "secondary-button", () -> mulaiEdit(record)));
            if (game.getStatus() == GameStatus.REJECTED) actions.getChildren().add(tombol("KIRIM ULANG", "secondary-button", () -> kirimUlang(record)));
            if (game.getStatus() != GameStatus.APPROVED || record.disembunyikan()) actions.getChildren().add(tombol("HAPUS", "danger-button", () -> hapusGame(record)));
            contentRoot.getChildren().add(kartu(new HBox(14, gambarGame(record, 88), info, pengisi(), actions)));
        }
    }

    /** Menampilkan form tambah/edit game untuk Developer, termasuk validasi input. */
    private void tampilkanFormGame() throws SQLException {
        Developer developer = (Developer) context.getPenggunaAktif();
        GameRecord existing = editingGameId == null ? null : service.ambilGame(editingGameId).orElse(null);
        if (existing != null && !existing.game().getDeveloper().getIdDeveloper().equals(developer.getIdDeveloper())) {
            contentRoot.getChildren().add(judul("GAME", "Game ini bukan milik akun Developer yang sedang masuk."));
            return;
        }
        boolean editing = existing != null;
        contentRoot.getChildren().add(judul(editing ? "EDIT GAME" : "TAMBAH GAME",
                editing ? "Perubahan game tersimpan ke database." : "Game baru menunggu review Admin."));
        TextField name = new TextField(editing ? existing.game().getNamaGame() : "");
        name.setPromptText("Nama game");
        ComboBox<String> genre = new ComboBox<>(FXCollections.observableArrayList(GENRES.subList(1, GENRES.size())));
        genre.setEditable(true);
        genre.setValue(editing ? existing.game().getGenre() : "Indie");
        TextField price = new TextField(editing ? teksHargaDasar(existing) : "");
        price.setPromptText("Harga dalam Rupiah; isi 0 untuk game gratis");
        TextField discount = new TextField(editing ? nilaiDiskon(existing.game()) : "0");
        discount.setPromptText("0 sampai 90");
        TextArea description = new TextArea(editing ? existing.game().getDeskripsi() : "");
        description.setPromptText("Deskripsi game");
        description.setPrefRowCount(4);
        GridPane form = new GridPane();
        form.setHgap(12); form.setVgap(10);
        form.add(teks("Nama game", "field-label"), 0, 0); form.add(name, 1, 0);
        form.add(teks("Genre", "field-label"), 0, 1); form.add(genre, 1, 1);
        form.add(teks("Harga (Rp, 0 = gratis)", "field-label"), 0, 2); form.add(price, 1, 2);
        form.add(teks("Diskon (%)", "field-label"), 0, 3); form.add(discount, 1, 3);
        form.add(teks("Deskripsi", "field-label"), 0, 4); form.add(description, 1, 4);
        GridPane.setHgrow(name, Priority.ALWAYS); GridPane.setHgrow(genre, Priority.ALWAYS);
        GridPane.setHgrow(price, Priority.ALWAYS); GridPane.setHgrow(discount, Priority.ALWAYS);
        GridPane.setHgrow(description, Priority.ALWAYS);
        form.getStyleClass().add("panel");
        form.setPadding(new Insets(18));
        contentRoot.getChildren().add(form);
        contentRoot.getChildren().add(new HBox(10,
                tombol(editing ? "SIMPAN" : "KIRIM UNTUK REVIEW", "primary-button",
                        () -> simpanGame(existing, developer, name.getText(), genre.getValue(), price.getText(), discount.getText(), description.getText())),
                tombol("BATAL", "secondary-button", () -> { editingGameId = null; bukaHalaman("dev-dashboard"); })));
    }

    /** Menampilkan statistik platform dan daftar game terlaris untuk Admin. */
    private void tampilkanDashboardAdmin() throws SQLException {
        AdminSummary summary = service.ringkasanAdmin();
        contentRoot.getChildren().add(judul("DASHBOARD ADMIN", "Ringkasan GameHub."));
        FlowPane stats = new FlowPane(12, 12);
        stats.getChildren().addAll(kartuStatistik(String.valueOf(summary.jumlahAkun()), "Total akun"),
                kartuStatistik(String.valueOf(summary.gameTerbit()), "Game terbit"),
                kartuStatistik(String.valueOf(summary.gameDalamReview()), "Antrean review"),
                kartuStatistik(String.valueOf(summary.jumlahTransaksi()), "Transaksi"),
                kartuStatistik(formatRupiah(summary.pendapatanPlatform()), "Pendapatan platform (30%)"));
        contentRoot.getChildren().add(stats);
        contentRoot.getChildren().add(teks("GAME TERLARIS", "section-title"));
        for (GameRecord record : service.gameTerlaris(5)) {
            contentRoot.getChildren().add(barisKartu(record.game().getNamaGame(), record.studio(),
                    record.terjual() + " terjual · " + formatRupiah(record.pendapatan()), null));
        }
    }

    /** Menampilkan antrean game PENDING agar Admin bisa menyetujui atau menolak. */
    private void tampilkanReview() throws SQLException {
        contentRoot.getChildren().add(judul("ANTREAN REVIEW", "Tinjau game sebelum diterbitkan di Store."));
        List<GameRecord> pending = service.ambilGameMenungguReview();
        if (pending.isEmpty()) {
            contentRoot.getChildren().add(kartuKosong("Antrean kosong. Semua game sudah di-review."));
            return;
        }
        for (GameRecord record : pending) {
            Game game = record.game();
            ComboBox<String> reasons = new ComboBox<>(FXCollections.observableArrayList(REJECTION_REASONS));
            reasons.getSelectionModel().selectFirst();
            VBox details = new VBox(7, teks(game.getNamaGame(), "card-title"),
                    teks(game.getGenre() + " · " + record.studio() + " · " + teksHarga(record), "muted"),
                    teks(game.getDeskripsi(), "body-text"), reasons,
                    new HBox(8, tombol("SETUJUI", "primary-button", () -> tinjauGame(record, GameStatus.APPROVED, null)),
                            tombol("TOLAK", "danger-button", () -> tinjauGame(record, GameStatus.REJECTED, reasons.getValue()))));
            contentRoot.getChildren().add(kartu(new HBox(14, gambarGame(record, 110), details)));
        }
    }

    /** Menampilkan katalog seluruh game (selain PENDING) agar Admin bisa takedown atau menghapus. */
    private void tampilkanKatalogAdmin() throws SQLException {
        contentRoot.getChildren().add(judul("KATALOG GAME", "Kelola game yang sudah ditinjau."));
        for (GameRecord record : service.ambilSemuaGame().stream()
                .filter(game -> game.game().getStatus() != GameStatus.PENDING).toList()) {
            Game game = record.game();
            HBox actions = new HBox(8);
            if (game.getStatus() == GameStatus.APPROVED) {
                actions.getChildren().add(tombol(record.disembunyikan() ? "TERBITKAN LAGI" : "TAKEDOWN", "secondary-button",
                        () -> ubahPenurunan(record)));
            }
            if (game.getStatus() != GameStatus.APPROVED || record.disembunyikan()) {
                actions.getChildren().add(tombol("HAPUS", "danger-button", () -> hapusGame(record)));
            }
            contentRoot.getChildren().add(barisKartu(game.getNamaGame(), record.studio() + " · " + game.getGenre(),
                    teksHarga(record) + " · " + teksStatus(record), actions));
        }
    }

    /** Menampilkan daftar akun agar Admin bisa mengaktifkan atau men-suspend akun. */
    private void tampilkanAkun() throws SQLException {
        contentRoot.getChildren().add(judul("KELOLA AKUN", "Aktifkan atau suspend akun Pemain dan Developer."));
        for (AccountRecord record : service.ambilDaftarAkun()) {
            User user = record.pengguna();
            String role = namaPeran(user);
            String subtitle = role + (user instanceof Developer developer ? " · " + developer.getNamaStudio() : "");
            Button action = user instanceof Admin ? null : tombol(record.aktif() ? "SUSPEND" : "AKTIFKAN",
                    record.aktif() ? "danger-button" : "primary-button", () -> aturAktif(user, !record.aktif()));
            contentRoot.getChildren().add(barisKartu(user.getNamaPengguna() + "  |  " + user.getEmail(), subtitle,
                    record.aktif() ? "Aktif" : "Suspend", action));
        }
    }

    /** Menampilkan seluruh transaksi GameHub untuk dipantau Admin. */
    private void tampilkanTransaksi() throws SQLException {
        contentRoot.getChildren().add(judul("SEMUA TRANSAKSI", "Riwayat checkout GameHub."));
        for (TransactionRecord transaction : service.ambilSemuaTransaksi()) {
            contentRoot.getChildren().add(barisKartu(transaction.id(), transaction.tanggal() + " · " + transaction.pembeli()
                    + " · " + transaction.metode(), formatRupiah(transaction.total()) + " · " + transaction.status(),
                    tombol("STRUK", "secondary-button", () -> bukaStruk(transaction.id(), "transactions"))));
        }
    }

    /** Menampilkan notifikasi pengguna lalu menandainya sudah dibaca. */
    private void tampilkanDaftarNotifikasi() throws SQLException {
        contentRoot.getChildren().add(judul("NOTIFIKASI", "Pembaruan akun dan aktivitas GameHub."));
        service.tandaiNotifikasiDibaca(context.getPenggunaAktif());
        List<NotificationRecord> notifications = service.ambilNotifikasi(context.getPenggunaAktif());
        if (notifications.isEmpty()) contentRoot.getChildren().add(kartuKosong("Belum ada notifikasi."));
        for (NotificationRecord notification : notifications) {
            contentRoot.getChildren().add(barisKartu(notification.pesan(), notification.tanggal(),
                    notification.dibaca() ? "Dibaca" : "Baru", null));
        }
        contentRoot.getChildren().add(tombol("KEMBALI", "secondary-button", () -> bukaHalaman(previousPage)));
    }

    /** Aksi tombol TAMBAH KE KERANJANG: menyimpan game ke keranjang pembeli di database. */
    private void tambahKeKeranjang(Game game) {
        try {
            service.tambahKeKeranjang((Customer) context.getPenggunaAktif(), game.getIdGame());
            context.tampilkanPeringatan(Alert.AlertType.INFORMATION, "GameHub", game.getNamaGame() + " ditambahkan ke keranjang.");
            tampilkanHalaman();
        } catch (SQLException exception) { tampilkanGalat(exception); }
    }

    /** Aksi tombol AMBIL GRATIS: mengklaim game gratis langsung ke Library. */
    private void ambilGameGratis(Game game) {
        try {
            service.klaimGameGratis((Customer) context.getPenggunaAktif(), game.getIdGame());
            context.tampilkanPeringatan(Alert.AlertType.INFORMATION, "GameHub", game.getNamaGame() + " masuk ke Library.");
            bukaHalaman("library");
        } catch (SQLException exception) { tampilkanGalat(exception); }
    }

    /** Aksi tombol HAPUS di keranjang: menghapus satu game dari keranjang. */
    private void hapusDariKeranjang(String gameId) {
        try { service.hapusDariKeranjang((Customer) context.getPenggunaAktif(), gameId); tampilkanHalaman(); }
        catch (SQLException exception) { tampilkanGalat(exception); }
    }

    /** Aksi tombol KOSONGKAN: menghapus seluruh isi keranjang pembeli. */
    private void kosongkanKeranjang() {
        try { service.kosongkanKeranjang((Customer) context.getPenggunaAktif()); tampilkanHalaman(); }
        catch (SQLException exception) { tampilkanGalat(exception); }
    }

    /** Aksi tombol BAYAR: memproses checkout lalu membuka struk; saldo kurang ditangani terpisah. */
    private void prosesPembayaran(String method, String bankAccount) {
        try {
            TransactionRecord receipt = service.prosesCheckout((Customer) context.getPenggunaAktif(), method, bankAccount);
            previousPage = "cart";
            selectedReceiptId = receipt.id();
            bukaHalaman("receipt");
        } catch (MarketplaceDao.SaldoTidakCukupException exception) {
            context.tampilkanPeringatan(Alert.AlertType.WARNING, "Saldo tidak cukup", exception.getMessage());
        } catch (IllegalArgumentException | SQLException exception) { tampilkanGalat(exception); }
    }

    /** Aksi tombol TOP UP: menambah saldo E-Wallet setelah nominal divalidasi. */
    private void lakukanTopUp(String text) {
        try {
            double amount = Double.parseDouble(text.trim());
            service.tambahSaldo((Customer) context.getPenggunaAktif(), amount);
            context.tampilkanPeringatan(Alert.AlertType.INFORMATION, "GameHub", "Top up berhasil.");
            tampilkanHalaman();
        } catch (NumberFormatException exception) {
            context.tampilkanPeringatan(Alert.AlertType.WARNING, "Jumlah tidak valid", "Masukkan nominal angka.");
        } catch (IllegalArgumentException | SQLException exception) { tampilkanGalat(exception); }
    }

    /** Membuka form edit untuk game milik developer yang dipilih. */
    private void mulaiEdit(GameRecord record) {
        editingGameId = record.game().getIdGame();
        bukaHalaman("game-form");
    }

    /** Menyimpan game baru atau perubahan game: validasi input, buat objek FreeGame/GamePremium, lalu simpan. */
    private void simpanGame(GameRecord existing, Developer developer, String name, String genre,
                          String rawPrice, String rawDiscount, String description) {
        try {
            if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Nama game wajib diisi.");
            if (genre == null || genre.isBlank()) throw new IllegalArgumentException("Genre wajib diisi.");
            double basePrice = Double.parseDouble(rawPrice.trim());
            double discount = Double.parseDouble(rawDiscount.trim());
            if (basePrice < 0) throw new IllegalArgumentException("Harga tidak boleh negatif.");
            if (discount < 0 || discount > 90) throw new IllegalArgumentException("Diskon harus antara 0 sampai 90.");
            String id = existing == null ? service.idGameBerikutnya() : existing.game().getIdGame();
            GameStatus status = existing == null ? GameStatus.PENDING : existing.game().getStatus();
            if (status == GameStatus.REJECTED) status = GameStatus.PENDING;
            String cleanDescription = description == null || description.isBlank() ? "Belum ada deskripsi." : description.trim();
            Game game = basePrice == 0
                    ? new FreeGame(id, name.trim(), genre.trim(), developer, cleanDescription)
                    : new GamePremium(id, name.trim(), genre.trim(), developer, basePrice, cleanDescription, discount);
            game.setStatus(status);
            service.simpanGame(game, existing == null);
            editingGameId = null;
            context.tampilkanPeringatan(Alert.AlertType.INFORMATION, "GameHub", existing == null
                    ? "Game masuk antrean review Admin." : "Perubahan game tersimpan.");
            bukaHalaman("dev-dashboard");
        } catch (NumberFormatException exception) {
            context.tampilkanPeringatan(Alert.AlertType.WARNING, "Data tidak valid", "Harga dan diskon harus berupa angka.");
        } catch (IllegalArgumentException | SQLException exception) { tampilkanGalat(exception); }
    }

    /** Aksi KIRIM ULANG: mengembalikan game yang ditolak ke antrean review Admin. */
    private void kirimUlang(GameRecord record) {
        try { service.kirimUlangGame(record.game().getIdGame()); tampilkanHalaman(); }
        catch (SQLException exception) { tampilkanGalat(exception); }
    }

    /** Menghapus game dari database; game yang sudah pernah terjual tidak bisa dihapus. */
    private void hapusGame(GameRecord record) {
        try {
            service.hapusGame(record.game().getIdGame());
            tampilkanHalaman();
        } catch (SQLException exception) {
            context.tampilkanPeringatan(Alert.AlertType.WARNING, "Game tidak bisa dihapus",
                    "Game mungkin sudah tercatat dalam transaksi. " + exception.getMessage());
        }
    }

    /** Aksi SETUJUI/TOLAK: mengubah status review game beserta alasan penolakannya. */
    private void tinjauGame(GameRecord record, GameStatus status, String reason) {
        try {
            service.tinjauGame(record.game().getIdGame(), status, reason);
            tampilkanHalaman();
        } catch (SQLException exception) { tampilkanGalat(exception); }
    }

    /** Aksi TAKEDOWN/TERBITKAN LAGI: menyembunyikan atau menampilkan kembali game di Store. */
    private void ubahPenurunan(GameRecord record) {
        try { service.aturPenurunanGame(record.game().getIdGame(), !record.disembunyikan()); tampilkanHalaman(); }
        catch (SQLException exception) { tampilkanGalat(exception); }
    }

    /** Aksi AKTIFKAN/SUSPEND pada halaman kelola akun. */
    private void aturAktif(User user, boolean active) {
        try { service.aturAkunAktif(user.getIdUser(), active); tampilkanHalaman(); }
        catch (SQLException exception) { tampilkanGalat(exception); }
    }

    /** Membuka struk transaksi tertentu dan mengingat halaman asal untuk tombol KEMBALI. */
    private void bukaStruk(String transactionId, String returnPage) {
        selectedReceiptId = transactionId;
        previousPage = returnPage;
        bukaHalaman("receipt");
    }

    /** Aksi CETAK STRUK: meminta ReceiptReportService membuat PDF JasperReports lalu membukanya. */
    private void cetakStruk() {
        if (selectedReceiptId == null) {
            context.tampilkanPeringatan(Alert.AlertType.WARNING, "Cetak struk", "Tidak ada struk yang dipilih.");
            return;
        }
        try {
            Path pdf = reportService.cetakStruk(selectedReceiptId);
            bukaPdf(pdf);
        } catch (Exception exception) {
            context.tampilkanPeringatan(Alert.AlertType.WARNING, "Cetak struk gagal",
                    exception.getMessage() == null ? "Struk Jasper tidak bisa dibuat." : exception.getMessage());
        }
    }

    // Struk dibuat JasperReports sebagai PDF lalu dibuka dengan aplikasi PDF bawaan.
    /** Membuka file PDF struk memakai aplikasi default; jika gagal, pengguna diberi tahu lokasi filenya. */
    private void bukaPdf(Path pdf) {
        String pesan = "Struk PDF (JasperReports) tersimpan di:\n" + pdf;
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(pdf.toFile());
            }
        } catch (Exception exception) {
            context.tampilkanPeringatan(Alert.AlertType.INFORMATION, "Struk tersimpan",
                    pesan + "\n\nBuka file tersebut secara manual untuk mencetaknya.");
            return;
        }
        context.tampilkanPeringatan(Alert.AlertType.INFORMATION, "Struk siap dicetak", pesan);
    }

    /** Handler tombol keranjang di header: membuka halaman keranjang. */
    @FXML
    private void bukaKeranjang() {
        previousPage = page;
        bukaHalaman("cart");
    }

    /** Handler tombol notifikasi di header: membuka daftar notifikasi. */
    @FXML
    private void bukaNotifikasi() {
        previousPage = page;
        bukaHalaman("notifications");
    }

    /** Handler tombol profil di header. */
    @FXML
    private void bukaProfil() {
        bukaHalaman("profile");
    }

    /** Handler tombol keluar: menghapus sesi lalu kembali ke halaman login. */
    @FXML
    private void keluar() {
        context.setPenggunaAktif(null);
        context.navigasi("login.fxml", "GameHub | Masuk");
    }

    /** Menyegarkan label saldo, jumlah keranjang, dan jumlah notifikasi di header. */
    private void segarkanHeader() {
        User user = context.getPenggunaAktif();
        if (user instanceof Customer customer) {
            balanceLabel.setText(formatRupiah(customer.getSaldo()));
            try {
                service.ambilKeranjang(customer);
                cartButton.setText("KERANJANG  " + customer.getKeranjang().getJumlahItem());
            } catch (SQLException exception) {
                cartButton.setText("KERANJANG");
            }
        }
        try {
            long unread = service.ambilNotifikasi(user).stream().filter(item -> !item.dibaca()).count();
            notificationButton.setText(unread > 0 ? "NOTIFIKASI  " + unread : "NOTIFIKASI");
        } catch (SQLException exception) { notificationButton.setText("NOTIFIKASI"); }
    }

    /** Membuat judul halaman beserta subjudulnya. */
    private Node judul(String title, String subtitle) {
        VBox box = new VBox(5, teks(title, "page-title"), teks(subtitle == null ? "" : subtitle, "muted"));
        return box;
    }

    /** Menampilkan logo GameHub dengan tinggi tertentu (dipakai di halaman struk). */
    private ImageView tampilanLogo(double fitHeight) {
        Image image = new Image(getClass().getResource("/gameHub/view/gamehub-logo.png").toExternalForm());
        ImageView logo = new ImageView(image);
        logo.setFitHeight(fitHeight);
        logo.setPreserveRatio(true);
        logo.setSmooth(true);
        logo.setAccessibleText("GameHub - Buy, Play, Enjoy");
        return logo;
    }

    /** Membuat panel kartu (VBox bergaya "panel") berisi komponen apa pun. */
    private VBox kartu(Node... children) {
        VBox box = new VBox(10, children);
        box.getStyleClass().add("panel");
        box.setPadding(new Insets(16));
        return box;
    }

    /** Kartu kosong untuk menandai tidak ada data pada suatu daftar. */
    private VBox kartuKosong(String text) {
        VBox box = kartu(teks(text, "muted"));
        box.setAlignment(Pos.CENTER);
        box.setMinHeight(130);
        return box;
    }

    /** Membuat baris ringkas: judul, keterangan, nilai kanan, dan tombol aksi opsional. */
    private HBox barisKartu(String primary, String secondary, String trailing, Node action) {
        VBox details = new VBox(4, teks(primary, "card-title"));
        if (secondary != null && !secondary.isBlank()) details.getChildren().add(teks(secondary, "muted"));
        Region spacer = pengisi();
        HBox row = new HBox(12, details, spacer, teks(trailing == null ? "" : trailing, "price"));
        if (action != null) row.getChildren().add(action);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("panel");
        row.setPadding(new Insets(12, 16, 12, 16));
        HBox.setHgrow(details, Priority.ALWAYS);
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return row;
    }

    /** Menggambar "sampul" game berupa gradien warna unik yang dihitung dari ID game. */
    private Node gambarGame(GameRecord record, double height) {
        StackPane art = new StackPane();
        art.setPrefHeight(height);
        art.setMinHeight(height);
        art.setMaxWidth(Double.MAX_VALUE);
        Color first = Color.web(record.warnaSatu());
        Color second = Color.web(record.warnaDua());
        art.setBackground(new Background(new BackgroundFill(new LinearGradient(0, 0, 1, 1, true,
                CycleMethod.NO_CYCLE, new Stop(0, first), new Stop(1, second)), CornerRadii.EMPTY, Insets.EMPTY)));
        Label letter = teks(record.game().getNamaGame().substring(0, 1).toUpperCase(), "art-letter");
        art.getChildren().add(letter);
        return art;
    }

    /** Kartu angka statistik (nilai besar + keterangan) untuk dashboard Developer/Admin. */
    private VBox kartuStatistik(String value, String caption) {
        VBox stat = kartu(teks(value, "stat-value"), teks(caption, "muted"));
        stat.setPrefWidth(190);
        return stat;
    }

    /** Membuat tombol dengan gaya CSS tertentu dan aksi yang dijalankan saat diklik. */
    private Button tombol(String text, String style, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().addAll(List.of(style.split("\\s+")));
        button.setOnAction(event -> action.run());
        return button;
    }

    /** Membuat Label teks dengan gaya CSS tertentu dan teks otomatis dibungkus. */
    private Label teks(String text, String style) {
        Label label = new Label(text == null ? "" : text);
        label.getStyleClass().addAll(List.of(style.split("\\s+")));
        label.setWrapText(true);
        return label;
    }

    /** Membuat satu baris detail: nama field di kiri dan nilainya di kanan. */
    private Node barisDetail(String name, String value) {
        HBox line = new HBox(16, teks(name, "muted"), pengisi(), teks(value, "body-text"));
        line.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(line.getChildren().get(1), Priority.ALWAYS);
        return line;
    }

    /** Menambah satu pasangan label-nilai ke dalam GridPane detail game. */
    private void tambahDetail(GridPane grid, int row, String key, String value) {
        grid.add(teks(key, "muted"), 0, row);
        grid.add(teks(value, "body-text"), 1, row);
    }

    /** Membuat Region kosong yang mengisi sisa ruang pada HBox (pendorong ke kanan). */
    private Region pengisi() {
        Region region = new Region();
        HBox.setHgrow(region, Priority.ALWAYS);
        return region;
    }

    /** Menyusun teks harga: "GRATIS" untuk game gratis atau harga setelah diskon beserta harga aslinya. */
    private String teksHarga(GameRecord record) {
        if (record.game() instanceof FreeGame) return "GRATIS";
        GamePremium game = (GamePremium) record.game();
        if (game.getDiskon() <= 0) return formatRupiah(game.getHarga());
        return formatRupiah(record.hargaAsli()) + "  -" + (int) game.getDiskon() + "%  →  " + formatRupiah(game.getHarga());
    }

    /** Mengambil harga dasar (sebelum diskon) dalam bentuk angka bulat untuk form edit. */
    private String teksHargaDasar(GameRecord record) {
        return String.valueOf(Math.round(record.hargaAsli()));
    }

    /** Mengambil nilai diskon game premium dalam bentuk angka untuk form edit. */
    private String nilaiDiskon(Game game) {
        return game instanceof GamePremium premium ? String.valueOf((int) premium.getDiskon()) : "0";
    }

    /** Menuliskan diskon dalam bentuk persen (0% bila game gratis). */
    private String teksDiskon(Game game) {
        return game instanceof GamePremium premium ? (int) premium.getDiskon() + "%" : "0%";
    }

    /** Menerjemahkan status game (termasuk status diturunkan) menjadi teks Indonesia. */
    private String teksStatus(GameRecord record) {
        if (record.disembunyikan()) return "Diturunkan";
        return switch (record.game().getStatus()) {
            case PENDING -> "Menunggu Review";
            case APPROVED -> "Terbit";
            case REJECTED -> "Ditolak";
        };
    }

    /** Membuat lencana status berwarna: hijau (terbit), kuning (menunggu), merah (ditolak/diturunkan). */
    private Label lencanaStatus(GameRecord record) {
        String status = teksStatus(record);
        String style = record.disembunyikan() || record.game().getStatus() == GameStatus.REJECTED
                ? "badge bad" : record.game().getStatus() == GameStatus.PENDING ? "badge warning" : "badge good";
        return teks(status, style);
    }

    /** Menerjemahkan objek pengguna menjadi nama peran yang ramah dibaca. */
    private String namaPeran(User user) {
        if (user instanceof Customer) return "Pemain";
        if (user instanceof Developer) return "Developer";
        return "Admin";
    }

    /** Memformat nominal menjadi rupiah dengan pemisah ribuan, mis. Rp 1.250.000. */
    private String formatRupiah(double amount) {
        return "Rp " + String.format("%,.0f", amount).replace(',', '.');
    }

    /** Memformat nominal riwayat saldo dengan tanda + atau − sesuai arah dana. */
    private String formatRupiahBertanda(double amount) {
        return (amount < 0 ? "− " : "+ ") + formatRupiah(Math.abs(amount));
    }

    /** Menampilkan dialog peringatan berisi pesan error dari exception. */
    private void tampilkanGalat(Exception exception) {
        context.tampilkanPeringatan(Alert.AlertType.WARNING, "GameHub", exception.getMessage() == null ? "Operasi gagal." : exception.getMessage());
    }
}
