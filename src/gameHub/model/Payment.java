package gameHub.model;

import java.time.LocalDateTime;

public class Payment {

    private String idPayment;
    private Transaction transaction;
    private double jumlahPembayaran;
    private PaymentStatus status;
    private LocalDateTime tanggalPembayaran;

    public Payment(String idPayment, Transaction transaction) {

        this.idPayment = idPayment;
        this.transaction = transaction;
        this.jumlahPembayaran = transaction.getTotalHarga();
        this.status = PaymentStatus.PENDING;
        this.tanggalPembayaran = null;
    }

    public String getIdPayment() {
        return idPayment;
    }

    public Transaction getTransaction() {
        return transaction;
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
                + transaction.getIdTransaction());

        System.out.println("Jumlah : Rp" + jumlahPembayaran);
        System.out.println("Status : " + status);

        if (tanggalPembayaran != null) {
            System.out.println("Tanggal Pembayaran : "
                    + tanggalPembayaran);
        }

        System.out.println("================================");
    }
}
