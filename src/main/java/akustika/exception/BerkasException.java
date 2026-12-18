package akustika.exception;

/** Kegagalan membaca atau menulis berkas (misalnya saat ekspor CSV). */
public class BerkasException extends AkustikaException {
    public BerkasException(String pesan, Throwable penyebab) { super(pesan, penyebab); }
}
