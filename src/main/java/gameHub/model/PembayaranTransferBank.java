package gameHub.model;

import java.util.regex.Pattern;

/**
 * Pembayaran melalui transfer bank.
 * Nomor rekening divalidasi saat objek dibuat: wajib 8 sampai 16 digit angka.
 */
public class PembayaranTransferBank implements Pembayaran {

    private static final Pattern REKENING_BANK = Pattern.compile("\\d{8,16}");

    /** Membuat metode transfer bank; melempar IllegalArgumentException jika nomor rekening tidak valid. */
    public PembayaranTransferBank(String bankAccount) {
        if (bankAccount == null || !REKENING_BANK.matcher(bankAccount.trim()).matches()) {
            throw new IllegalArgumentException("Nomor rekening harus 8 sampai 16 digit.");
        }
    }

    /**
     * Transfer bank dianggap berhasil setelah nomor rekening tervalidasi.
     *
     * @return selalu true
     */
    @Override
    public boolean bayar(double jumlah) {
        return true;
    }
}
