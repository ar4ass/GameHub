package gameHub.model;

import java.util.ArrayList;
import java.util.Collection;

/**
 * Keranjang belanja milik satu pembeli.
 * Menyimpan game pilihan beserta validasinya sebelum dibayar pada proses checkout.
 */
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
    /** Menambahkan game ke keranjang hanya jika game sudah APPROVED, belum dimiliki, dan belum ada di keranjang. */
    public boolean tambahGame(Game game) {

        if (game == null) {
            System.out.println("Game tidak valid!");
            return false;
        }

        if (game.getStatus() != GameStatus.APPROVED) {
            System.out.println("Game belum disetujui Admin!");
            return false;
        }

        if (pemilik.getKoleksi().cekKepemilikan(game.getIdGame())) {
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
    /** Menghapus satu game dari keranjang berdasarkan ID game. */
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
    /** Menjumlahkan harga final semua item di keranjang sebagai dasar nominal pembayaran. */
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
    public void kosongkanKeranjang() {
        daftarItem.clear();
        System.out.println("Keranjang berhasil dikosongkan!");
    }

    // Menampilkan isi keranjang
    public void tampilkanKeranjang() {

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

    // Mengisi ulang isi keranjang dari hasil query database tanpa mencetak ke konsol.
    public void muatDari(Collection<Game> games) {
        daftarItem.clear();
        if (games == null) {
            return;
        }
        for (Game game : games) {
            if (game != null) {
                daftarItem.add(new CartItem(game));
            }
        }
    }
}
