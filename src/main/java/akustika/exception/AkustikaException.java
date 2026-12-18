package akustika.exception;

/**
 * Eksepsi induk seluruh kesalahan yang dapat dipahami pengguna pada aplikasi AKUSTIKA.
 * Pesan (getMessage) selalu ditulis dalam bahasa awam agar boleh langsung ditampilkan di GUI.
 */
// ATRIBUSI AI: hierarki eksepsi dirancang dengan bantuan Claude (Anthropic); nama kelas dan pesan perlu disesuaikan sendiri.
public class AkustikaException extends Exception {
    public AkustikaException(String pesan) { super(pesan); }
    public AkustikaException(String pesan, Throwable penyebab) { super(pesan, penyebab); }
}
