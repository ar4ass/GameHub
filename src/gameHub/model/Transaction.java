package gameHub.model;

import java.time.LocalDateTime;
import java.util.ArrayList;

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

    public String getIdTransaction() {
        return idTransaction;
    }

    public Customer getCustomer() {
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
                + customer.getUsername());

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
