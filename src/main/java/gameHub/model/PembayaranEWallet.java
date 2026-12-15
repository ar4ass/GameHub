package gameHub.model;

import gameHub.dao.UserDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Pembayaran memakai saldo E-Wallet pembeli.
 * Memotong saldo di database dalam transaksi checkout, mencatat riwayat saldo,
 * lalu memperbarui saldo objek pembeli di memori.
 */
public class PembayaranEWallet implements Pembayaran {

    private final Customer customer;
    private final UserDao userDao;
    private final Connection connection;
    private final String transactionId;

    /** Dibuat saat checkout dengan koneksi transaksi dan ID transaksi yang sedang diproses. */
    public PembayaranEWallet(Customer customer, UserDao userDao, Connection connection, String transactionId) {
        this.customer = customer;
        this.userDao = userDao;
        this.connection = connection;
        this.transactionId = transactionId;
    }

    /**
     * Memotong saldo pembeli sebesar nominal.
     *
     * @return true jika saldo cukup dan pembayaran berhasil, false jika saldo tidak mencukupi
     */
    @Override
    public boolean bayar(double jumlah) {
        try {
            if (!userDao.potongSaldoJikaCukup(connection, customer.getIdCustomer(), jumlah)) {
                return false;
            }
            catatRiwayat(jumlah);
            if (jumlah > 0) customer.kurangiSaldo(jumlah);
            return true;
        } catch (SQLException exception) {
            throw new RuntimeException(exception);
        }
    }

    /** Mencatat pengeluaran pembelian ke tabel riwayat_saldo dalam transaksi yang sama. */
    private void catatRiwayat(double jumlah) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO riwayat_saldo(id_user,keterangan,jumlah) VALUES(?,?,?)")) {
            statement.setString(1, customer.getIdCustomer());
            statement.setString(2, "Pembelian " + transactionId);
            statement.setDouble(3, -jumlah);
            statement.executeUpdate();
        }
    }
}
