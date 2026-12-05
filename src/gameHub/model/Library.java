package gameHub.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;

public class Library {
    private User pemilik;
    private ArrayList<Game> daftarGame;

    public Library(User pemilik) {
        this.pemilik = pemilik;
        this.daftarGame = new ArrayList<>();
    }

    public User getPemilik() {
        return pemilik;
    }

    
    public boolean tambahGame(Game game) {

        if (game == null) {
            System.out.println("Game tidak valid!");
            return false;
        }

        if (game.getStatus() != GameStatus.APPROVED) {
            System.out.println("Game belum disetujui Admin!");
            return false;
        }

        if (cekKepemilikan(game.getIdGame())) {
            System.out.println("Game sudah dimiliki!");
            return false;
        }

        daftarGame.add(game);

        System.out.println(
            game.getNamaGame() + " berhasil ditambahkan ke Library!"
        );

        return true;
    }


    public boolean hapusGame(String idGame) {
        Iterator<Game> iterator = daftarGame.iterator();

        while (iterator.hasNext()) {
            Game game = iterator.next();
            if (game.getIdGame().equalsIgnoreCase(idGame)) {
                iterator.remove();
                System.out.println("Game berhasil dihapus!");
                return true;
            }
        }
        System.out.println("Game tidak ditemukan!");
        return false;
    }

    public Game cariGame(String idGame) {
        for (Game game : daftarGame) {
            if (game.getIdGame().equalsIgnoreCase(idGame)) {
                return game;
            }
        }
        return null;
    }

    public boolean cekKepemilikan(String idGame) {
        return cariGame(idGame) != null;
    }

    public int getJumlahGame() {
        return daftarGame.size();
    }

    public ArrayList<Game> getDaftarGame() {
        return new ArrayList<>(daftarGame);
    }

    public void tampilkanLibrary() {

        System.out.println("\n================================");
        System.out.println("           MY LIBRARY");
        System.out.println("================================");

        System.out.println("Pemilik : " + pemilik.getUsername());

        System.out.println("Jumlah Game : " + getJumlahGame());

        if (daftarGame.isEmpty()) {
            System.out.println("Library masih kosong!");
            return;
        }
        for (Game game : daftarGame) {
            System.out.println("--------------------------------");
            game.tampilkanDetail();
        }
        System.out.println("================================");
    }

    public ArrayList<Game> filterGameByGenre(String genre) {

        ArrayList<Game> hasil = new ArrayList<>();

        for (Game game : daftarGame) {
            if (game.getGenre().equalsIgnoreCase(genre)) {
                hasil.add(game);
            }
        }
        return hasil;
    }

    public void urutkanGameByNama() {
        Collections.sort(daftarGame,
                (game1, game2) ->
                game1.getNamaGame().compareToIgnoreCase(
                        game2.getNamaGame()
                )
        );
        System.out.println("Library berhasil diurutkan!");
    }
}
