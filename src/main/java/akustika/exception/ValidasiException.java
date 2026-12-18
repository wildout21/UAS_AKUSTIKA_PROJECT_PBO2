package akustika.exception;

/** Masukan pengguna tidak memenuhi aturan (kosong, bukan angka, di luar batas, dsb). */
public class ValidasiException extends AkustikaException {
    public ValidasiException(String pesan) { super(pesan); }
}
