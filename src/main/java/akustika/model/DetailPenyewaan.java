package akustika.model;

/**
 * Satu baris isi penyewaan: perangkat dan jumlahnya.
 * Detail tidak bermakna tanpa Penyewaan (komposisi).
 */
public class DetailPenyewaan {
    private final Perangkat perangkat;
    private final int jumlah;

    public DetailPenyewaan(Perangkat perangkat, int jumlah) {
        this.perangkat = perangkat;
        this.jumlah = jumlah;
    }

    /**
     * Menghitung subtotal baris ini. Rumus ditentukan oleh jenis perangkat (polimorfisme),
     * sehingga tidak ada pengecekan instanceof.
     *
     * @param lamaHari lama sewa transaksi induk
     * @return subtotal sebelum diskon pelanggan
     */
    public double hitungSubtotal(int lamaHari) {
        return perangkat.hitungBiaya(lamaHari, jumlah);
    }

    public Perangkat getPerangkat() { return perangkat; }
    public int getJumlah() { return jumlah; }
}
