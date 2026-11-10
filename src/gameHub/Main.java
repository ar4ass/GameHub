package gamehub;

import gameHub.model.Game;
import gameHub.model.GamePremium;
import gameHub.model.FreeGame;
import gameHub.model.User;

import java.util.ArrayList;

public class Main {

    public static void main(String[] args) {   
    User user1 = new User(
        "U001",
        "rasya",
        "rasya@gmail.com",
        "gamehub123"
    );

    user1.tampilkanProfil();

    user1.topUp(100000);
    user1.topUp(50000);

    if (user1.verifikasiPassword("gamehub123")) {
        System.out.println("\nLogin berhasil!");
    } else {
        System.out.println("Password salah!");
        }
    }
}
