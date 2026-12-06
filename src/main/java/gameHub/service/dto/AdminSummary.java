package gameHub.service.dto;

/** Statistik ringkas dashboard Admin: jumlah akun, game terbit/review, transaksi, dan pendapatan platform. */
public record AdminSummary(int jumlahAkun, int gameTerbit, int gameDalamReview,
                           int jumlahTransaksi, double pendapatanPlatform) {
}
