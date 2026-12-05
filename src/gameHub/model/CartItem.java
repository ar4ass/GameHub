package gameHub.model;

public class CartItem {

    private Game game;
    private double harga;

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
