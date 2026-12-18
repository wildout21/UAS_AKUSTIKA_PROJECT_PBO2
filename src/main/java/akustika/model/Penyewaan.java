package akustika.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Transaksi penyewaan. Memiliki satu pelanggan (asosiasi) dan banyak detail (komposisi). */
public class Penyewaan implements DapatDiekspor {
    private int id;
    private final Pelanggan pelanggan;
    private final LocalDate tanggalSewa;
    private int lamaHari;
    private StatusSewa status;
    private final List<DetailPenyewaan> detail = new ArrayList<>();

    public Penyewaan(int id, Pelanggan pelanggan, LocalDate tanggalSewa, int lamaHari, StatusSewa status) {
        this.id = id;
        this.pelanggan = pelanggan;
        this.tanggalSewa = tanggalSewa;
        this.lamaHari = lamaHari;
        this.status = status;
    }

    public void tambahDetail(DetailPenyewaan d) { detail.add(d); }

    /**
     * Menghitung total tagihan: jumlah seluruh subtotal dikurangi diskon jenis pelanggan.
     *
     * @return total dalam rupiah
     */
    public double hitungTotal() {
        double bruto = detail.stream().mapToDouble(d -> d.hitungSubtotal(lamaHari)).sum();
        return bruto * (1 - pelanggan.getJenis().getDiskon());
    }

    public LocalDate getTanggalKembali() { return tanggalSewa.plusDays(lamaHari); }

    @Override
    public String[] judulKolom() {
        return new String[]{"ID", "Pelanggan", "Tanggal Sewa", "Lama (hari)", "Status", "Total (Rp)"};
    }

    @Override
    public String[] barisCsv() {
        return new String[]{String.valueOf(id), pelanggan.getNama(), tanggalSewa.toString(),
                String.valueOf(lamaHari), status.name(), String.format(Locale.ROOT, "%.0f", hitungTotal())};
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Pelanggan getPelanggan() { return pelanggan; }
    public LocalDate getTanggalSewa() { return tanggalSewa; }
    public int getLamaHari() { return lamaHari; }
    public void setLamaHari(int lamaHari) { this.lamaHari = lamaHari; }
    public StatusSewa getStatus() { return status; }
    public void setStatus(StatusSewa status) { this.status = status; }
    public List<DetailPenyewaan> getDetail() { return Collections.unmodifiableList(detail); }
}
