package akustika.model;

/** Mixer: diskon 10 persen bila disewa 3 hari atau lebih. */
public class Mixer extends Perangkat {
    /** Batas minimal hari agar mendapat diskon. */
    public static final int HARI_MINIMAL_DISKON = 3;

    public Mixer(int id, String nama, String merek, double harga, int stokTotal, int stokTersedia) {
        super(id, nama, merek, harga, stokTotal, stokTersedia);
    }

    @Override
    public double hitungBiaya(int lamaHari, int jumlah) {
        double biaya = biayaDasar(lamaHari, jumlah);
        return lamaHari >= HARI_MINIMAL_DISKON ? biaya * 0.90 : biaya;
    }

    @Override
    public String getJenis() { return "MIXER"; }
}
