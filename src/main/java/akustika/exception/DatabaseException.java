package akustika.exception;

/** Kegagalan koneksi atau perintah SQL. Penyebab teknis disimpan di cause, bukan di pesan. */
public class DatabaseException extends AkustikaException {
    private final int kodeSql;

    public DatabaseException(String pesan, Throwable penyebab) {
        this(pesan, penyebab, 0);
    }

    public DatabaseException(String pesan, Throwable penyebab, int kodeSql) {
        super(pesan, penyebab);
        this.kodeSql = kodeSql;
    }

    /** @return kode kesalahan dari MySQL (misalnya 1045 akses ditolak, 1049 database tidak ada), 0 bila tidak ada */
    public int getKodeSql() { return kodeSql; }
}
