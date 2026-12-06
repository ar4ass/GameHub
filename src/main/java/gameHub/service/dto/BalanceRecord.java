package gameHub.service.dto;

/** Satu baris riwayat saldo E-Wallet (top up bernilai positif, pembelian bernilai negatif). */
public record BalanceRecord(String tanggal, String keterangan, double jumlah) {
}
