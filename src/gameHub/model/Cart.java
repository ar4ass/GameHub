package gameHub.model;

import java.util.ArrayList;

public class Cart {

    private Customer pemilik;
    private ArrayList<CartItem> daftarItem;

    public Cart(Customer pemilik) {
        this.pemilik = pemilik;
        this.daftarItem = new ArrayList<>();
    }

    public Customer getPemilik() {
        return pemilik;
    }

    // Menambahkan game ke keranjang
    public boolean tambahGame(Game game) {

        if (game == null) {
            System.out.println("Game tidak valid!");
            return false;
        }

        if (game.getStatus() != GameStatus.APPROVED) {
            System.out.println("Game belum disetujui Admin!");
            return false;
        }

        if (pemilik.getLibrary().cekKepemilikan(game.getIdGame())) {
            System.out.println("Game sudah dimiliki!");
            return false;
        }

        for (CartItem item : daftarItem) {
            if (item.getGame().getIdGame()
                    .equalsIgnoreCase(game.getIdGame())) {

                System.out.println("Game sudah ada di keranjang!");
                return false;
            }
        }

        daftarItem.add(new CartItem(game));

        System.out.println(
                game.getNamaGame() + " berhasil ditambahkan ke keranjang!"
        );

        return true;
    }

    // Menghapus game dari keranjang
    
    public boolean hapusGame(String idGame) {

        java.util.Iterator<CartItem> iterator =
                daftarItem.iterator();

        while (iterator.hasNext()) {

            CartItem item = iterator.next();

            if (item.getGame().getIdGame()
                    .equalsIgnoreCase(idGame)) {

                iterator.remove();

                System.out.println(
                        "Game berhasil dihapus dari keranjang!"
                );

                return true;
            }
        }

        System.out.println("Game tidak ditemukan di keranjang!");
        return false;
    }


    // Menghitung total harga
    public double hitungTotal() {

        double total = 0;

        for (CartItem item : daftarItem) {
            total += item.getHarga();
        }

        return total;
    }

    // Mendapatkan jumlah item
    public int getJumlahItem() {
        return daftarItem.size();
    }

    // Mengambil daftar item
    public ArrayList<CartItem> getDaftarItem() {
        return new ArrayList<>(daftarItem);
    }

    // Mengosongkan keranjang
    public void kosongkanCart() {
        daftarItem.clear();
        System.out.println("Keranjang berhasil dikosongkan!");
    }

    // Menampilkan isi keranjang
    public void tampilkanCart() {

        System.out.println("\n================================");
        System.out.println("          SHOPPING CART");
        System.out.println("================================");

        if (daftarItem.isEmpty()) {
            System.out.println("Keranjang masih kosong!");
            return;
        }

        for (CartItem item : daftarItem) {
            System.out.println("--------------------------------");
            item.tampilkanDetail();
        }

        System.out.println("--------------------------------");
        System.out.println("Total : Rp" + hitungTotal());
        System.out.println("Jumlah Item : " + getJumlahItem());
        System.out.println("================================");
    }
}
