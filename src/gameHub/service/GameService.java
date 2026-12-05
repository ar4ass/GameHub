
package gameHub.service;

import gameHub.model.Game;
import gameHub.model.GameStatus;
import java.util.ArrayList;

public class GameService {

    private ArrayList<Game> daftarGame;

    public GameService() {
        daftarGame = new ArrayList<>();
    }

    public void uploadGame(Game game) {
        daftarGame.add(game);
        System.out.println("Game berhasil diunggah!");
    }

    public ArrayList<Game> getDaftarGame() {
        return daftarGame;
    }
    
    
    public void verifikasiGame(String idGame, GameStatus statusBaru) {

        for (Game game : daftarGame) {

            if (game.getIdGame().equals(idGame)) {

                if (statusBaru == GameStatus.APPROVED ||
                    statusBaru == GameStatus.REJECTED) {

                    game.setStatus(statusBaru);

                    System.out.println("Verifikasi berhasil!");
                    System.out.println("Game: " + game.getNamaGame());
                    System.out.println("Status: " + game.getStatus());

                } else {
                    System.out.println("Status verifikasi tidak valid!");
                }

                return;
            }
        }

        System.out.println("Game tidak ditemukan!");
    }

}