
package gameHub.model;

public class Developer extends User {

    private String namaStudio;

    public Developer(String idUser, String username, String email, String password, String namaStudio) {
        super(idUser, username, email, password);
        this.namaStudio = namaStudio;
    }

    public String getNamaStudio() {
        return namaStudio;
    }

    public void setNamaStudio(String namaStudio) {
        if (namaStudio != null && !namaStudio.trim().isEmpty()) {
            this.namaStudio = namaStudio;
        }
    }

    @Override
    public void tampilkanMenu() {
        System.out.println("=== MENU DEVELOPER ===");
        System.out.println("1. Upload Game");
        System.out.println("2. Kelola Game");
        System.out.println("3. Lihat Penjualan");
        System.out.println("4. Lihat Pendapatan");
        System.out.println("5. Logout");
    }
}
