package akustika.model;

/**
 * Kontrak untuk objek yang dapat ditulis sebagai satu baris CSV.
 * Hanya dipasang pada kelas yang memang diekspor: Perangkat, Pelanggan, dan Penyewaan.
 */
public interface DapatDiekspor {
    /** @return judul kolom CSV, urutannya sama dengan {@link #barisCsv()} */
    String[] judulKolom();

    /** @return nilai kolom untuk satu baris CSV */
    String[] barisCsv();
}
