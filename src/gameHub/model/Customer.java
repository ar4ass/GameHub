
package gameHub.model;

public class Customer extends User {

    public Customer(String idUser, String username, String email, String password) {

        super(idUser, username, email, password);
    }

    @Override
    public void tampilkanMenu() {
        System.out.println("=== MENU CUSTOMER ===");
        System.out.println("1. Lihat Katalog Game");
        System.out.println("2. Cari Game");
        System.out.println("3. Keranjang Belanja");
        System.out.println("4. Library Game");
        System.out.println("5. Riwayat Pembelian");
        System.out.println("6. Logout");
    }
}
