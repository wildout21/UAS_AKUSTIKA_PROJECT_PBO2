package akustika.model;

import akustika.exception.ValidasiException;

/**
 * Pola Factory untuk membuat objek Perangkat dari nama jenisnya.
 *
 * Alasan: pembuatan objek bergantung pada teks jenis dari basis data atau dari combo box,
 * sehingga logika "jenis apa menjadi kelas apa" cukup ditulis di satu tempat.
 * Tanpa factory, DAO dan controller masing-masing harus menulis rantai if-else yang sama.
 * Dua kemungkinan nyata: (1) toko menambah jenis baru seperti Lampu Panggung, cukup membuat satu kelas
 * turunan dan satu baris case di sini; (2) data dibaca dari sumber lain, misalnya impor CSV, tanpa mengubah DAO.
 */
// ATRIBUSI AI: struktur factory dan komentar alasan dibuat dengan bantuan Claude (Anthropic); tulis ulang alasan dengan kata sendiri saat belajar.
public final class PerangkatFactory {
    /** Daftar jenis yang dikenali, dipakai combo box di GUI. */
    public static final String[] JENIS_TERSEDIA = {"SPEAKER", "MIXER", "MIKROFON"};

    private PerangkatFactory() { }

    /**
     * Membuat perangkat sesuai jenis.
     *
     * @param jenis nama jenis (tidak peka huruf besar/kecil)
     * @return objek turunan Perangkat yang sesuai
     * @throws ValidasiException bila jenis tidak dikenali
     */
    public static Perangkat buat(String jenis, int id, String nama, String merek,
                                 double harga, int stokTotal, int stokTersedia) throws ValidasiException {
        if (jenis == null) {
            throw new ValidasiException("Jenis perangkat wajib dipilih.");
        }
        switch (jenis.toUpperCase()) {
            case "SPEAKER":  return new SpeakerAktif(id, nama, merek, harga, stokTotal, stokTersedia);
            case "MIXER":    return new Mixer(id, nama, merek, harga, stokTotal, stokTersedia);
            case "MIKROFON": return new Mikrofon(id, nama, merek, harga, stokTotal, stokTersedia);
            default:
                throw new ValidasiException("Jenis perangkat \"" + jenis + "\" tidak dikenali.");
        }
    }
}
