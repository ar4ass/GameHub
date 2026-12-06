package gameHub.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;

/**
 * Koleksi game yang dimiliki satu pengguna.
 * Menjadi sumber pengecekan kepemilikan sebelum game bisa dibeli atau diklaim lagi.
 */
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

    
    /** Menambah game ke koleksi jika game sudah APPROVED dan belum pernah dimiliki. */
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

    /** Mencari game di koleksi berdasarkan ID game; null jika tidak ditemukan. */
    public Game cariGame(String idGame) {
        for (Game game : daftarGame) {
            if (game.getIdGame().equalsIgnoreCase(idGame)) {
                return game;
            }
        }
        return null;
    }

    /** Memeriksa apakah pengguna sudah memiliki game tertentu (mencegah pembelian ganda). */
    public boolean cekKepemilikan(String idGame) {
        return cariGame(idGame) != null;
    }

    public int getJumlahGame() {
        return daftarGame.size();
    }

    public ArrayList<Game> getDaftarGame() {
        return new ArrayList<>(daftarGame);
    }

    public void tampilkanKoleksi() {

        System.out.println("\n================================");
        System.out.println("           MY LIBRARY");
        System.out.println("================================");

        System.out.println("Pemilik : " + pemilik.getNamaPengguna());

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

    /** Menyaring koleksi berdasarkan genre tertentu. */
    public ArrayList<Game> filterGameBerdasarkanGenre(String genre) {

        ArrayList<Game> hasil = new ArrayList<>();

        for (Game game : daftarGame) {
            if (game.getGenre().equalsIgnoreCase(genre)) {
                hasil.add(game);
            }
        }
        return hasil;
    }

    /** Mengurutkan koleksi berdasarkan nama game (tidak membedakan huruf besar/kecil). */
    public void urutkanGameBerdasarkanNama() {
        Collections.sort(daftarGame,
                (game1, game2) ->
                game1.getNamaGame().compareToIgnoreCase(
                        game2.getNamaGame()
                )
        );
        System.out.println("Library berhasil diurutkan!");
    }

    // Mengisi ulang library dari hasil query database tanpa validasi dan tanpa mencetak ke konsol.
    /** Mengisi ulang koleksi dari hasil query database (dipakai saat memuat data library). */
    public void muatDari(Collection<Game> games) {
        daftarGame.clear();
        if (games == null) {
            return;
        }
        for (Game game : games) {
            if (game != null) {
                daftarGame.add(game);
            }
        }
    }
}
