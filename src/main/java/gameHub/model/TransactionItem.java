package gameHub.model;

/** Satu baris game pada sebuah transaksi (snapshot nama dan harga saat dibeli). */
public class TransactionItem {

    private Game game;
    private String namaGame;
    private double harga;

    public TransactionItem(CartItem item) {

        this.game = item.getGame();
        this.namaGame = game.getNamaGame();
        this.harga = item.getHarga();
    }

    // Dipakai saat menyusun struk dari snapshot nama dan harga di database.
    /** Membuat item dari snapshot database saat struk lama dibaca ulang (tanpa objek Game). */
    public TransactionItem(String namaGame, double harga) {

        this.game = null;
        this.namaGame = namaGame;
        this.harga = harga;
    }

    public Game getGame() {
        return game;
    }

    public String getNamaGame() {
        return namaGame;
    }

    public double getHarga() {
        return harga;
    }

    public void tampilkanDetail() {

        System.out.println("Game  : " + namaGame);
        System.out.println("Harga : Rp" + harga);
    }
}
