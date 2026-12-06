package gameHub.model;

/** Status pembayaran: PENDING (menunggu), SUCCESS (berhasil), FAILED (gagal). */
public enum PaymentStatus {
    PENDING,
    SUCCESS,
    FAILED;

    /** Label status berbahasa Indonesia untuk ditampilkan di UI/struk. */
    public String teksStatus() {
        return switch (this) {
            case PENDING -> "Menunggu";
            case SUCCESS -> "Berhasil";
            case FAILED -> "Gagal";
        };
    }
}
