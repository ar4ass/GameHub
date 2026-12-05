package gameHub.model;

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

    public Library getLibrary() {
        return library;
    }
    
    public Cart getCart() {
        return cart;
    }

    public void tambahKeLibrary(Game game) {
        library.tambahGame(game);
    }

    public void lihatLibrary() {
        library.tampilkanLibrary();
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
