package akustika.model;

/** Pelanggan penyewa. Jenis pelanggan menentukan diskon. */
public class Pelanggan implements DapatDiekspor {
    private int id;
    private String nama;
    private String noTelp;
    private String alamat;
    private JenisPelanggan jenis;

    public Pelanggan(int id, String nama, String noTelp, String alamat, JenisPelanggan jenis) {
        this.id = id;
        this.nama = nama;
        this.noTelp = noTelp;
        this.alamat = alamat;
        this.jenis = jenis;
    }

    @Override
    public String[] judulKolom() { return new String[]{"ID", "Nama", "No. Telepon", "Alamat", "Jenis"}; }

    @Override
    public String[] barisCsv() { return new String[]{String.valueOf(id), nama, noTelp, alamat, jenis.name()}; }

    @Override
    public String toString() { return nama + " (" + jenis + ")"; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getNoTelp() { return noTelp; }
    public void setNoTelp(String noTelp) { this.noTelp = noTelp; }
    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }
    public JenisPelanggan getJenis() { return jenis; }
    public void setJenis(JenisPelanggan jenis) { this.jenis = jenis; }
}
