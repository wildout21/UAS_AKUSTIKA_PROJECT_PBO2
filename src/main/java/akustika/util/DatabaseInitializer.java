package akustika.util;

import akustika.exception.AkustikaException;
import akustika.exception.BerkasException;
import akustika.exception.DatabaseException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Membuat database akustika beserta tabel dan data contoh pada pemakaian pertama.
 * Hanya dipanggil bila database belum ada, sehingga data yang sudah ada tidak pernah tertimpa.
 */
// ATRIBUSI AI: pembuatan database otomatis ini dibuat dengan bantuan Claude (Anthropic); pahami cara skrip dipecah per perintah.
public final class DatabaseInitializer {
    private static final String RESOURCE = "/akustika-schema.sql";

    private DatabaseInitializer() { }

    /**
     * Menjalankan skrip pembuatan database dari resource aplikasi.
     *
     * @throws BerkasException   bila skrip tidak dapat dibaca
     * @throws DatabaseException bila server MySQL menolak salah satu perintah
     */
    public static void buat() throws AkustikaException {
        List<String> perintah = pecah(bacaSkrip());
        try (Connection c = DatabaseConnection.getServerConnection(); Statement st = c.createStatement()) {
            for (String sql : perintah) {
                st.execute(sql);
            }
        } catch (SQLException e) {
            throw new DatabaseException(
                    "Database gagal dibuat otomatis. Impor berkas sql/akustika.sql secara manual lewat HeidiSQL.",
                    e, e.getErrorCode());
        }
    }

    /**
     * Memecah isi skrip SQL menjadi perintah terpisah: baris komentar (--) dibuang, pemisahnya titik koma.
     *
     * @param skrip isi berkas SQL
     * @return daftar perintah tanpa titik koma dan tanpa perintah kosong
     */
    public static List<String> pecah(String skrip) {
        StringBuilder bersih = new StringBuilder();
        for (String baris : skrip.split("\\R")) {
            if (!baris.trim().startsWith("--")) {
                bersih.append(baris).append('\n');
            }
        }
        List<String> hasil = new ArrayList<>();
        for (String potongan : bersih.toString().split(";")) {
            if (!potongan.isBlank()) {
                hasil.add(potongan.trim());
            }
        }
        return hasil;
    }

    /** @return isi skrip pembuatan database dari resource aplikasi */
    public static String bacaSkrip() throws BerkasException {
        try (InputStream in = DatabaseInitializer.class.getResourceAsStream(RESOURCE)) {
            if (in == null) {
                throw new BerkasException("Skrip pembuatan database tidak ditemukan di dalam aplikasi.", null);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new BerkasException("Skrip pembuatan database tidak dapat dibaca.", e);
        }
    }
}
