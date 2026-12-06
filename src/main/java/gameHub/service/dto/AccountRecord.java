package gameHub.service.dto;

import gameHub.model.User;

/** Satu baris daftar akun di halaman Admin: data pengguna dan status aktifnya. */
public record AccountRecord(User pengguna, boolean aktif) {
}
