package gameHub.service.dto;

import gameHub.model.Game;

public record GameRecord(Game game, String studio, double hargaAsli, boolean disembunyikan, int terjual,
                         double pendapatan, String alasanPenolakan, String warnaSatu, String warnaDua) {
    /** Harga yang benar-benar dibayar pembeli (sudah memperhitungkan diskon). */
    public double hargaFinal() {
        return game.getHarga();
    }
}
