
package gamehub;

import gameHub.model.Game;
import gameHub.model.GamePremium;
import gameHub.model.FreeGame;

import java.util.ArrayList;

public class Main {

    public static void main(String[] args) {

        // Membuat objek PremiumGame
        GamePremium gta = new GamePremium(
            "G001",
            "GTA V",
            "Action",
            "Rockstar Games",
            200000,
            "Open world action adventure game",
            25
        );

        // Membuat objek FreeGame
        FreeGame valorant = new FreeGame(
            "G002",
            "Valorant",
            "FPS",
            "Riot Games",
            "Tactical 5v5 shooter game"
        );

        // Memasukkan kedua objek ke ArrayList<Game>
        ArrayList<Game> daftarGame = new ArrayList<>();

        daftarGame.add(gta);
        daftarGame.add(valorant);

        // Menampilkan seluruh game
        System.out.println("================================");
        System.out.println("       GAMEHUB DIGITAL STORE    ");
        System.out.println("================================");

        for (Game game : daftarGame) {
            System.out.println();
            game.tampilkanDetail();
            System.out.println("--------------------------------");
        }

    }
}
