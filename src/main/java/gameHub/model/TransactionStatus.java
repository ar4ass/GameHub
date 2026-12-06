package gameHub.model;

/** Status transaksi: PENDING (belum dibayar), PAID (berhasil), CANCELLED (dibatalkan). */
public enum TransactionStatus {
    PENDING,
    PAID,
    CANCELLED;

    // Memetakan status teks dari tabel transaksi menjadi status domain.
    /** Mengubah status teks database ("Berhasil"/"Dibatalkan") menjadi enum TransactionStatus. */
    public static TransactionStatus dariDatabase(String status) {
        return "Berhasil".equalsIgnoreCase(status) ? PAID : CANCELLED;
    }

    /** Label status berbahasa Indonesia untuk ditampilkan di UI/struk. */
    public String teksStatus() {
        return this == PAID ? "Berhasil" : "Dibatalkan";
    }
}
