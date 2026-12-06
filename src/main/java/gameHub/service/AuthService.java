package gameHub.service;

import gameHub.model.User;
import gameHub.model.Customer;
import gameHub.model.Developer;
import java.util.ArrayList;

/**
 * Layanan autentikasi in-memory (tanpa database).
 * Saat ini tidak dipakai oleh aplikasi JavaFX karena login sudah ditangani
 * UserDao/GameHubService; disisakan sebagai referensi logika autentikasi.
 */
public class AuthService {
    private ArrayList<User> daftarUser;
    
    public AuthService(){
        daftarUser = new ArrayList<>();
    }
    
    /** Menambahkan satu pengguna ke daftar in-memory. */
    public void tambahPengguna(User user){
        daftarUser.add(user);
    }
    
    /** Mencocokkan username dan kata sandi; mengembalikan null jika tidak ada yang cocok. */
    public User masuk(String username, String password){
        for(User user : daftarUser){
            if(user.getNamaPengguna().equals(username) && user.periksaKataSandi(password)){
                return user;
            }
        }
        return null;
    }
    
    
    /** Cek duplikat username tanpa membedakan huruf besar/kecil. */
    public boolean namaPenggunaSudahDigunakan(String username) {
        for (User user : daftarUser) {
            if (user.getNamaPengguna().equalsIgnoreCase(username)) {
                return true;
            }
        }

        return false;
    }
    
    /** Cek duplikat email tanpa membedakan huruf besar/kecil. */
    public boolean emailSudahDigunakan(String email) {

    for (User user : daftarUser) {
        if (user.getEmail().equalsIgnoreCase(email)) {
            return true;
        }
    }

    return false;
    }
    
    /** Mendaftarkan pembeli baru; gagal jika username atau email sudah dipakai. */
    public boolean daftarkanPembeli(String id, String username, String email, String password){
        if(namaPenggunaSudahDigunakan(username) || emailSudahDigunakan(email)){
            return false;
        }
        
        Customer customer = new Customer(id, username, email, password);
        
        daftarUser.add(customer);
        return true;
    }
    
    /** Mendaftarkan developer baru beserta nama studionya; gagal jika username/email sudah dipakai. */
    public boolean daftarkanDeveloper(String id, String username, String email, String password, String namaStudio){
        if(namaPenggunaSudahDigunakan(username) || emailSudahDigunakan(email)){
            return false;
        }
        
        Developer developer = new Developer(id, username, email, password, namaStudio);
        
        daftarUser.add(developer);
        return true;
    }
}
