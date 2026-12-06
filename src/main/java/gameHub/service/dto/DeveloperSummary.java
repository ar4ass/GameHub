package gameHub.service.dto;

/** Statistik ringkas dashboard Developer: jumlah game, total penjualan, dan pendapatannya. */
public record DeveloperSummary(int jumlahGame, int jumlahPenjualan, double pendapatan) {
}
