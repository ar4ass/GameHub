package gameHub.model;

public class TransactionItem {

    private Game game;
    private String namaGame;
    private double harga;

    public TransactionItem(CartItem item) {

        this.game = item.getGame();
        this.namaGame = game.getNamaGame();
        this.harga = item.getHarga();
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
