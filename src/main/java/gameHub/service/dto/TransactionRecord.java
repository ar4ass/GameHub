package gameHub.service.dto;

import java.util.List;

/**
 * Data satu transaksi untuk ditampilkan di tabel/struk.
 * Berisi ringkasan transaksi dan daftar item yang dibeli.
 */
public record TransactionRecord(String id, String tanggal, String pembeli, String metode,
                                double total, String status, List<Item> daftarItem) {
    /** Satu item transaksi: nama game saat dibeli dan harga belinya. */
    public record Item(String namaGame, double harga) {
    }
}
