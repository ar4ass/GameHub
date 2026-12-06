package gameHub.model;

/**
 * Akun administrator GameHub.
 * Bertugas meninjau game baru, mengelola katalog, dan mengatur status akun pengguna.
 */
public class Admin extends User {

    public Admin(String id, String username,
                 String email, String password) {

        super(id, username, email, password);
    }

    public String getIdAdmin() {
        return getIdUser();
    }

    @Override
    public void tampilkanMenu() {
        System.out.println("=== MENU ADMIN ===");
        System.out.println("1. Lihat Game");
        System.out.println("2. Verifikasi Game");
        System.out.println("3. Kelola Pengguna");
    }
}
