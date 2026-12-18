package akustika.model;

/** Jenis pelanggan beserta persentase diskon sewa. */
public enum JenisPelanggan {
    UMUM(0.0), MEMBER(0.10), INSTANSI(0.15);

    private final double diskon;

    JenisPelanggan(double diskon) { this.diskon = diskon; }

    /** @return diskon dalam pecahan, misalnya 0.10 untuk 10 persen */
    public double getDiskon() { return diskon; }
}
