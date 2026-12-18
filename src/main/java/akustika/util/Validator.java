package akustika.util;

import akustika.exception.ValidasiException;

/** Pemeriksa masukan teks dari form. Semua pesan ditulis untuk pengguna awam. */
public final class Validator {
    private Validator() { }

    /**
     * Memastikan teks tidak kosong.
     *
     * @param field nama kolom untuk pesan kesalahan
     * @param nilai teks masukan
     * @return teks yang sudah dipangkas spasinya
     * @throws ValidasiException bila kosong
     */
    public static String wajibIsi(String field, String nilai) throws ValidasiException {
        if (nilai == null || nilai.isBlank()) {
            throw new ValidasiException(field + " wajib diisi.");
        }
        return nilai.trim();
    }

    /**
     * Mengubah teks menjadi bilangan bulat dengan batas bawah.
     *
     * @param minimal nilai terkecil yang diperbolehkan
     * @throws ValidasiException bila bukan angka bulat atau kurang dari minimal
     */
    public static int bilanganBulat(String field, String nilai, int minimal) throws ValidasiException {
        String teks = wajibIsi(field, nilai);
        int hasil;
        try {
            hasil = Integer.parseInt(teks);
        } catch (NumberFormatException e) {
            throw new ValidasiException(field + " harus berupa angka bulat.");
        }
        if (hasil < minimal) {
            throw new ValidasiException(field + " tidak boleh kurang dari " + minimal + ".");
        }
        return hasil;
    }

    /**
     * Mengubah teks menjadi harga (angka lebih dari 0).
     *
     * @throws ValidasiException bila bukan angka atau tidak positif
     */
    public static double hargaPositif(String field, String nilai) throws ValidasiException {
        String teks = wajibIsi(field, nilai);
        double hasil;
        try {
            hasil = Double.parseDouble(teks);
        } catch (NumberFormatException e) {
            throw new ValidasiException(field + " harus berupa angka.");
        }
        if (hasil <= 0) {
            throw new ValidasiException(field + " harus lebih dari 0.");
        }
        return hasil;
    }

    /**
     * Memeriksa nomor telepon: 8 sampai 15 karakter berupa angka, spasi, plus, atau tanda hubung.
     *
     * @throws ValidasiException bila format tidak sesuai
     */
    public static String nomorTelepon(String field, String nilai) throws ValidasiException {
        String teks = wajibIsi(field, nilai);
        if (!teks.matches("[0-9+\\-\\s]{8,15}")) {
            throw new ValidasiException(field + " tidak valid. Gunakan 8 sampai 15 digit angka.");
        }
        return teks;
    }
}
