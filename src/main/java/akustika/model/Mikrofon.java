package akustika.model;

/** Mikrofon: diskon paket 10 persen bila disewa 4 unit atau lebih dalam satu transaksi. */
public class Mikrofon extends Perangkat {
    /** Batas minimal unit agar mendapat diskon paket. */
    public static final int JUMLAH_MINIMAL_PAKET = 4;

    public Mikrofon(int id, String nama, String merek, double harga, int stokTotal, int stokTersedia) {
        super(id, nama, merek, harga, stokTotal, stokTersedia);
    }

    @Override
    public double hitungBiaya(int lamaHari, int jumlah) {
        double biaya = biayaDasar(lamaHari, jumlah);
        return jumlah >= JUMLAH_MINIMAL_PAKET ? biaya * 0.90 : biaya;
    }

    @Override
    public String getJenis() { return "MIKROFON"; }
}
