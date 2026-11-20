package gameHub.model;

public class Admin extends User {
    
    public Admin(String idUser, String username, String email, String password){
        
        super(idUser, username, email, password);
    }
    
    @Override
    public void tampilkanMenu(){
        System.out.println("=== MENU ADMIN ===");
        System.out.println("1. Kelola Pengguna");
        System.out.println("2. Verifikasi Game");
        System.out.println("3. Kelola Transaksi");
        System.out.println("4. Distribusi Pendapatan");
        System.out.println("5. Logout");
    }
}
