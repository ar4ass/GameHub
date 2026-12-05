package gameHub.model;

import gameHub.service.GameService;

public class Developer extends User {

    private String namaStudio;

    public Developer(String id, String username,
                     String email, String password,
                     String namaStudio) {

        super(id, username, email, password);
        this.namaStudio = namaStudio;
    }

    public void uploadGame(GameService service, Game game) {

        System.out.println("Developer " + getUsername()
                + " sedang mengunggah game...");

        service.uploadGame(game);
    }

    public String getNamaStudio() {
        return namaStudio;
    }

    public String getIdDeveloper() {
        return getIdUser();
    }

    @Override
    public void tampilkanMenu() {
        System.out.println("=== MENU DEVELOPER ===");
        System.out.println("1. Upload Game");
        System.out.println("2. Lihat Game");
    }
}
