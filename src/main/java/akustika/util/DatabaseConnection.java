package akustika.util;

import akustika.exception.DatabaseException;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Pembuat koneksi JDBC. Pengaturan dicari berurutan:
 * 1) environment variable AKUSTIKA_DB_URL / AKUSTIKA_DB_USER / AKUSTIKA_DB_PASSWORD,
 * 2) berkas akustika.properties di folder kerja (tidak ikut ke Git),
 * 3) nilai bawaan yang cocok untuk Laragon (localhost, user root, tanpa kata sandi).
 */
public final class DatabaseConnection {
    /** Kode kesalahan MySQL: user atau kata sandi salah. */
    public static final int KODE_AKSES_DITOLAK = 1045;
    /** Kode kesalahan MySQL: database belum dibuat. */
    public static final int KODE_DB_TIDAK_ADA = 1049;

    private static final Properties KONFIG = muatKonfigurasi();

    private DatabaseConnection() { }

    private static Properties muatKonfigurasi() {
        Properties p = new Properties();
        Path berkas = Path.of("akustika.properties");
        if (Files.exists(berkas)) {
            try (Reader in = Files.newBufferedReader(berkas, StandardCharsets.UTF_8)) {
                p.load(in);
            } catch (IOException e) {
                System.err.println("Berkas akustika.properties tidak dapat dibaca: " + e.getMessage());
            }
        }
        return p;
    }

    private static String ambil(String kunciEnv, String kunciBerkas, String bawaan) {
        String nilai = System.getenv(kunciEnv);
        if (nilai != null && !nilai.isBlank()) return nilai;
        nilai = KONFIG.getProperty(kunciBerkas);
        if (nilai != null && !nilai.isBlank()) return nilai.trim();
        return bawaan;
    }

    private static String url() { return ambil("AKUSTIKA_DB_URL", "db.url", "jdbc:mysql://localhost:3306/akustika"); }
    private static String user() { return ambil("AKUSTIKA_DB_USER", "db.user", "root"); }
    private static String sandi() { return ambil("AKUSTIKA_DB_PASSWORD", "db.password", ""); }

    /**
     * Membuka koneksi baru ke database aplikasi.
     *
     * @return koneksi aktif; penutupnya adalah tanggung jawab pemanggil (pakai try-with-resources)
     * @throws DatabaseException bila MySQL tidak menyala, pengaturan salah, atau database belum ada
     */
    public static Connection getConnection() throws DatabaseException {
        try {
            return DriverManager.getConnection(url(), user(), sandi());
        } catch (SQLException e) {
            throw new DatabaseException(jelaskan(e), e, e.getErrorCode());
        }
    }

    /**
     * Membuka koneksi ke server MySQL tanpa memilih database, dipakai untuk membuat database pertama kali.
     *
     * @throws DatabaseException bila server tidak dapat dihubungi
     */
    public static Connection getServerConnection() throws DatabaseException {
        String alamat = url();
        int garis = alamat.lastIndexOf('/');
        int tanya = alamat.indexOf('?', garis);
        String tanpaDb = alamat.substring(0, garis + 1) + (tanya < 0 ? "" : alamat.substring(tanya));
        try {
            return DriverManager.getConnection(tanpaDb, user(), sandi());
        } catch (SQLException e) {
            throw new DatabaseException(jelaskan(e), e, e.getErrorCode());
        }
    }

    /**
     * Menerjemahkan kegagalan koneksi menjadi pesan yang menyebut penyebab dan cara memperbaikinya.
     *
     * @param e kesalahan dari driver JDBC
     * @return pesan untuk pengguna awam
     */
    public static String jelaskan(SQLException e) {
        if (e.getErrorCode() == KODE_AKSES_DITOLAK) {
            return "Akses ditolak oleh MySQL. Periksa db.user dan db.password di berkas akustika.properties "
                    + "(Laragon: user root, kata sandi dikosongkan).";
        }
        if (e.getErrorCode() == KODE_DB_TIDAK_ADA) {
            return "Database \"akustika\" belum dibuat.";
        }
        String sqlState = e.getSQLState();
        if (sqlState != null && sqlState.startsWith("08")) {
            return "MySQL tidak dapat dihubungi. Pastikan MySQL sudah menyala (di Laragon klik Start All) "
                    + "dan nomor port pada db.url benar.";
        }
        return "Tidak dapat terhubung ke basis data. Pastikan MySQL menyala dan pengaturan koneksi benar.";
    }
}
