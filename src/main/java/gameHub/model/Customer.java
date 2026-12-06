package gameHub.model;

/**
 * Akun pembeli (Pemain).
 * Memiliki keranjang belanja dan library pribadi untuk game yang sudah dibeli/diklaim.
 */
public class Customer extends User {

    private Library library;
    private Cart cart;

    public Customer(String id, String username,
                    String email, String password) {

        super(id, username, email, password);

        // Setiap Customer memiliki Library sendiri
        this.library = new Library(this);
        this.cart = new Cart(this);
    }

    public Library getKoleksi() {
        return library;
    }
    
    public Cart getKeranjang() {
        return cart;
    }

    /** Menambahkan game ke library pembeli (mis. setelah checkout atau klaim game gratis). */
    public void tambahKeKoleksi(Game game) {
        library.tambahGame(game);
    }

    public void lihatKoleksi() {
        library.tampilkanKoleksi();
    }

    public String getIdCustomer() {
        return getIdUser();
    }

    @Override
    public void tampilkanMenu() {
        System.out.println("=== MENU CUSTOMER ===");
        System.out.println("1. Lihat Game");
        System.out.println("2. Beli Game");
        System.out.println("3. Lihat Library");
        System.out.println("0. Logout");
    }
}
