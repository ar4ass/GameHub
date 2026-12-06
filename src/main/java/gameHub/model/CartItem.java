package gameHub.model;

/** Satu baris game di dalam keranjang beserta harga final saat ditambahkan. */
public class CartItem {

    private Game game;
    private double harga;

    /** Menyimpan game dan mengunci harga finalnya pada saat dimasukkan ke keranjang. */
    public CartItem(Game game) {
        this.game = game;
        this.harga = game.getHarga();
    }

    public Game getGame() {
        return game;
    }

    public double getHarga() {
        return harga;
    }

    public void tampilkanDetail() {
        System.out.println("Nama Game : " + game.getNamaGame());
        System.out.println("Harga     : Rp" + harga);
    }
}
