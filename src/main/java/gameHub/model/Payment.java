package gameHub.model;

import java.time.LocalDateTime;

/**
 * Pembayaran untuk satu transaksi.
 * Menyimpan metode bayar, nominal, status, dan waktu pembayaran berhasil.
 */
public class Payment {

    private String idPayment;
    private Transaction transaction;
    private String metode;
    private double jumlahPembayaran;
    private PaymentStatus status;
    private LocalDateTime tanggalPembayaran;

    public Payment(String idPayment, Transaction transaction) {
        this(idPayment, transaction, null);
    }

    public Payment(String idPayment, Transaction transaction, String metode) {

        this.idPayment = idPayment;
        this.transaction = transaction;
        this.metode = metode;
        this.jumlahPembayaran = transaction.getTotalHarga();
        this.status = PaymentStatus.PENDING;
        this.tanggalPembayaran = null;
    }

    public String getIdPembayaran() {
        return idPayment;
    }

    public Transaction getTransaksi() {
        return transaction;
    }

    public String getMetode() {
        return metode;
    }

    public double getJumlahPembayaran() {
        return jumlahPembayaran;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public LocalDateTime getTanggalPembayaran() {
        return tanggalPembayaran;
    }

    /** Mengubah status pembayaran; jika berhasil, tanggal pembayaran otomatis diisi. */
    public void setStatus(PaymentStatus status) {
        this.status = status;

        if (status == PaymentStatus.SUCCESS) {
            this.tanggalPembayaran = LocalDateTime.now();
        }
    }

    public void tampilkanDetail() {

        System.out.println("\n================================");
        System.out.println("       DETAIL PEMBAYARAN");
        System.out.println("================================");

        System.out.println("ID Payment : " + idPayment);
        System.out.println("ID Transaksi : "
                + transaction.getIdTransaksi());

        System.out.println("Jumlah : Rp" + jumlahPembayaran);
        System.out.println("Status : " + status);

        if (tanggalPembayaran != null) {
            System.out.println("Tanggal Pembayaran : "
                    + tanggalPembayaran);
        }

        System.out.println("================================");
    }
}
