package gameHub.model;

import gameHub.service.GameService;

public class Admin extends User {

    public Admin(String id, String username,
                 String email, String password) {

        super(id, username, email, password);
    }

    public void verifikasiGame(
            GameService service,
            String idGame,
            GameStatus status) {

        System.out.println("Admin " + getUsername()
                + " sedang memverifikasi game...");

        service.verifikasiGame(idGame, status);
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
