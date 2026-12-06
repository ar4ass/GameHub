package gameHub.model;

import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Transaksi pembelian milik satu pembeli.
 * Menyimpan daftar item, total harga, tanggal, dan status pembayaran.
 */
public class Transaction {

    private String idTransaction;
    private Customer customer;
    private ArrayList<TransactionItem> daftarItem;
    private double totalHarga;
    private LocalDateTime tanggalTransaksi;
    private TransactionStatus status;

    public Transaction(
            String idTransaction,
            Customer customer,
            Cart cart) {

        this.idTransaction = idTransaction;
        this.customer = customer;
        this.daftarItem = new ArrayList<>();
        this.totalHarga = 0;
        this.tanggalTransaksi = LocalDateTime.now();
        this.status = TransactionStatus.PENDING;

        for (CartItem item : cart.getDaftarItem()) {

            TransactionItem transactionItem =
                    new TransactionItem(item);

            daftarItem.add(transactionItem);
            totalHarga += transactionItem.getHarga();
        }
    }

    // Dipakai saat menyusun struk dari data transaksi yang sudah tersimpan di database.
    public Transaction(
            String idTransaction,
            Customer customer,
            LocalDateTime tanggalTransaksi,
            TransactionStatus status) {

        this.idTransaction = idTransaction;
        this.customer = customer;
        this.daftarItem = new ArrayList<>();
        this.totalHarga = 0;
        this.tanggalTransaksi = tanggalTransaksi;
        this.status = status;
    }

    /** Menambahkan satu item ke transaksi sekaligus menaikkan total harga. */
    public void tambahItem(TransactionItem item) {

        if (item == null) {
            return;
        }

        daftarItem.add(item);
        totalHarga += item.getHarga();
    }

    public String getIdTransaksi() {
        return idTransaction;
    }

    public Customer getPembeli() {
        return customer;
    }

    public ArrayList<TransactionItem> getDaftarItem() {
        return new ArrayList<>(daftarItem);
    }

    public double getTotalHarga() {
        return totalHarga;
    }

    public LocalDateTime getTanggalTransaksi() {
        return tanggalTransaksi;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }

    public void tampilkanDetail() {

        System.out.println("\n================================");
        System.out.println("       DETAIL TRANSAKSI");
        System.out.println("================================");

        System.out.println("ID Transaksi : " + idTransaction);
        System.out.println("Customer     : "
                + (customer == null ? "-" : customer.getNamaPengguna()));

        System.out.println("Tanggal      : " + tanggalTransaksi);
        System.out.println("Status       : " + status);

        for (TransactionItem item : daftarItem) {

            System.out.println("--------------------------------");
            item.tampilkanDetail();
        }

        System.out.println("--------------------------------");
        System.out.println("Total : Rp" + totalHarga);
        System.out.println("================================");
    }
}
