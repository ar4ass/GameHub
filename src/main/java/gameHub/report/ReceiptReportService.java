package gameHub.report;

import gameHub.koneksi.Koneksi;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * Pembuat struk pembelian berbasis JasperReports.
 * Data diambil langsung dari database lewat koneksi JDBC, template ada di
 * resources/gameHub/report/struk.jrxml, hasil akhirnya berupa file PDF.
 */
public final class ReceiptReportService {
    private static final String TEMPLATE = "/gameHub/report/struk.jrxml";
    private static final String FOLDER_KELUARAN = "GameHub/struk";

    private static volatile JasperReport templateTerkompilasi;

    /**
     * Membuat file PDF struk untuk satu transaksi.
     *
     * @param idTransaksi primary key tabel transaksi
     * @return lokasi file PDF yang sudah dibuat
     */
    public Path cetakStruk(String idTransaksi) throws SQLException, JRException, IOException {
        if (idTransaksi == null || idTransaksi.isBlank()) {
            throw new IllegalArgumentException("ID transaksi tidak boleh kosong.");
        }

        Map<String, Object> parameters = new HashMap<>();
        parameters.put("idTransaksi", idTransaksi);

        JasperPrint print;
        try (Connection connection = Koneksi.buka()) {
            print = JasperFillManager.fillReport(templat(), parameters, connection);
        }
        if (print.getPages() == null || print.getPages().isEmpty()) {
            throw new JRException("Transaksi " + idTransaksi + " tidak ditemukan di database.");
        }

        Path file = folderKeluaran().resolve("struk-" + namaFileAman(idTransaksi) + ".pdf");
        JasperExportManager.exportReportToPdfFile(print, file.toString());
        return file;
    }

    /** Folder tempat PDF struk disimpan (dibuat otomatis bila belum ada). */
    public Path folderKeluaran() throws IOException {
        Path folder = Path.of(System.getProperty("user.home"), FOLDER_KELUARAN);
        Files.createDirectories(folder);
        return folder;
    }

    /** Template jrxml dikompilasi sekali lalu dipakai ulang. */
    private JasperReport templat() throws JRException, IOException {
        JasperReport cached = templateTerkompilasi;
        if (cached != null) {
            return cached;
        }
        try (InputStream stream = ReceiptReportService.class.getResourceAsStream(TEMPLATE)) {
            if (stream == null) {
                throw new IOException("Template laporan tidak ditemukan: " + TEMPLATE);
            }
            cached = JasperCompileManager.compileReport(stream);
        }
        templateTerkompilasi = cached;
        return cached;
    }

    /** Membersihkan ID transaksi agar aman dipakai sebagai nama file. */
    private String namaFileAman(String value) {
        return value.replaceAll("[^A-Za-z0-9_-]", "_");
    }
}
