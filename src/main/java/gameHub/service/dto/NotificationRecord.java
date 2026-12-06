package gameHub.service.dto;

/** Satu notifikasi pengguna beserta status sudah dibaca atau belum. */
public record NotificationRecord(long id, String tanggal, String pesan, boolean dibaca) {
}
