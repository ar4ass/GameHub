package gameHub.service;

import gameHub.model.Customer;
import gameHub.model.Payment;
import gameHub.model.PaymentStatus;
import gameHub.model.Transaction;
import gameHub.model.TransactionItem;
import gameHub.model.TransactionStatus;
import gameHub.service.dto.TransactionRecord;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Menyusun objek domain Transaction dan Payment dari data struk yang dibaca
 * database. Database tetap menjadi sumber data utama; class ini hanya
 * menerjemahkan record menjadi model objek agar dapat dipakai lapisan UI.
 */
public final class ReceiptAssembler {
    public static final DateTimeFormatter FORMAT_TANGGAL_DATABASE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** Hasil gabungan struk: satu transaksi beserta data pembayarannya. */
    public record Receipt(Transaction transaksi, Payment pembayaran) {
    }

    private ReceiptAssembler() {
    }

    /** Mengubah TransactionRecord menjadi objek Transaction + Payment milik model domain. */
    public static Receipt susun(TransactionRecord record, Customer buyer) {
        if (record == null) {
            throw new IllegalArgumentException("Data transaksi tidak boleh kosong.");
        }

        TransactionStatus status = TransactionStatus.dariDatabase(record.status());
        Transaction transaction = new Transaction(record.id(), buyer, uraiTanggal(record.tanggal()), status);
        for (TransactionRecord.Item item : record.daftarItem()) {
            transaction.tambahItem(new TransactionItem(item.namaGame(), item.harga()));
        }

        Payment payment = new Payment("PAY-" + record.id(), transaction, record.metode());
        payment.setStatus(status == TransactionStatus.PAID ? PaymentStatus.SUCCESS : PaymentStatus.FAILED);
        return new Receipt(transaction, payment);
    }

    /** Mengubah teks tanggal database menjadi LocalDateTime; gagal parse berarti pakai waktu sekarang. */
    public static LocalDateTime uraiTanggal(String databaseDate) {
        if (databaseDate == null || databaseDate.isBlank()) {
            return LocalDateTime.now();
        }
        try {
            return LocalDateTime.parse(databaseDate, FORMAT_TANGGAL_DATABASE);
        } catch (DateTimeParseException exception) {
            return LocalDateTime.now();
        }
    }
}
