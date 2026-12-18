package akustika.model;

import java.util.Locale;

/**
 * Induk semua perangkat sound system yang disewakan.
 * Cara menghitung biaya berbeda tiap jenis, sehingga method hitungBiaya dibuat abstract
 * dan di-override oleh SpeakerAktif, Mixer, dan Mikrofon (polimorfisme).
 */
// ATRIBUSI AI: kerangka abstract class ini dibuat dengan bantuan Claude (Anthropic); aturan tarif tiap jenis adalah contoh dan boleh diganti.
public abstract class Perangkat implements DapatDiekspor {
    private int id;
    private String nama;
    private String merek;
    private double hargaPerHari;
    private int stokTotal;
    private int stokTersedia;

    protected Perangkat(int id, String nama, String merek, double hargaPerHari, int stokTotal, int stokTersedia) {
        this.id = id;
        this.nama = nama;
        this.merek = merek;
        this.hargaPerHari = hargaPerHari;
        this.stokTotal = stokTotal;
        this.stokTersedia = stokTersedia;
    }

    /**
     * Menghitung biaya sewa untuk satu baris transaksi.
     *
     * @param lamaHari lama sewa dalam hari, minimal 1
     * @param jumlah   banyaknya unit yang disewa, minimal 1
     * @return biaya sewa dalam rupiah, sebelum diskon pelanggan
     * @throws IllegalArgumentException bila lamaHari atau jumlah kurang dari 1
     */
    public abstract double hitungBiaya(int lamaHari, int jumlah);

    /** @return nama jenis perangkat, sama dengan nilai kolom jenis di basis data */
    public abstract String getJenis();

    /**
     * Biaya dasar tanpa aturan khusus jenis: harga per hari x hari x jumlah.
     *
     * @param lamaHari lama sewa dalam hari
     * @param jumlah   banyaknya unit
     * @return biaya dasar dalam rupiah
     * @throws IllegalArgumentException bila lamaHari atau jumlah kurang dari 1
     */
    protected double biayaDasar(int lamaHari, int jumlah) {
        if (lamaHari < 1 || jumlah < 1) {
            throw new IllegalArgumentException("Lama sewa dan jumlah harus minimal 1.");
        }
        return hargaPerHari * lamaHari * jumlah;
    }

    @Override
    public String[] judulKolom() {
        return new String[]{"ID", "Nama", "Merek", "Jenis", "Harga/Hari", "Stok Total", "Stok Tersedia"};
    }

    @Override
    public String[] barisCsv() {
        return new String[]{String.valueOf(id), nama, merek, getJenis(),
                String.format(Locale.ROOT, "%.0f", hargaPerHari),
                String.valueOf(stokTotal), String.valueOf(stokTersedia)};
    }

    // equals berdasarkan id agar Perangkat dapat dipakai sebagai kunci Map keranjang.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return id == ((Perangkat) o).id;
    }

    @Override
    public int hashCode() { return Integer.hashCode(id); }

    @Override
    public String toString() { return nama + " (" + merek + ")"; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getMerek() { return merek; }
    public void setMerek(String merek) { this.merek = merek; }
    public double getHargaPerHari() { return hargaPerHari; }
    public void setHargaPerHari(double hargaPerHari) { this.hargaPerHari = hargaPerHari; }
    public int getStokTotal() { return stokTotal; }
    public void setStokTotal(int stokTotal) { this.stokTotal = stokTotal; }
    public int getStokTersedia() { return stokTersedia; }
    public void setStokTersedia(int stokTersedia) { this.stokTersedia = stokTersedia; }
}
