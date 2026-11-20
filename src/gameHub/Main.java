package gameHub;

import gameHub.model.*;
import gameHub.service.AuthService;

public class Main {

    public static void main(String[] args) {

        AuthService auth = new AuthService();

        // Membuat akun
        auth.tambahUser(new Admin(
            "ADM001", "admin", "admin@gmail.com", "123"
        ));

        auth.tambahUser(new Developer(
            "DEV001", "rasya_dev",
            "dev@gmail.com", "123", "Rasya Games"
        ));

        auth.tambahUser(new Customer(
            "CUS001", "rasya",
            "customer@gmail.com", "123"
        ));

        // Simulasi login
        User userLogin = auth.login("rasya", "123");

        if (userLogin != null) {

            System.out.println("Login berhasil!");
            userLogin.tampilkanProfil();

            userLogin.tampilkanMenu();

        } else {
            System.out.println("Username atau password salah!");
        }
    }
    
    
}
