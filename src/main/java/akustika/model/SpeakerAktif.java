package akustika.model;

/** Speaker aktif: selalu dikenai biaya teknisi tetap karena perlu dipasang dan dicek di lokasi. */
public class SpeakerAktif extends Perangkat {
    /** Biaya teknisi tetap per baris transaksi, dalam rupiah. */
    public static final double BIAYA_TEKNISI = 50_000;

    public SpeakerAktif(int id, String nama, String merek, double harga, int stokTotal, int stokTersedia) {
        super(id, nama, merek, harga, stokTotal, stokTersedia);
    }

    @Override
    public double hitungBiaya(int lamaHari, int jumlah) {
        return biayaDasar(lamaHari, jumlah) + BIAYA_TEKNISI;
    }

    @Override
    public String getJenis() { return "SPEAKER"; }
}
