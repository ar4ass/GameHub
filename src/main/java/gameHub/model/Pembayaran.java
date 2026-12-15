package gameHub.model;

/**
 * Kontrak abstrak untuk proses pembayaran sejumlah nominal.
 * Setiap mekanisme pembayaran cukup mengimplementasikan method bayar.
 */
public interface Pembayaran {

    /**
     * Memproses pembayaran sebesar nominal yang diberikan.
     *
     * @param jumlah nominal yang harus dibayar
     * @return true jika pembayaran berhasil, false jika gagal
     */
    boolean bayar(double jumlah);
}
