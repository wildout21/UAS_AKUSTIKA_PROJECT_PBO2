package akustika.controller;

import akustika.dao.PenyewaanDao;
import akustika.exception.AkustikaException;
import akustika.exception.ValidasiException;
import akustika.model.DetailPenyewaan;
import akustika.model.Pelanggan;
import akustika.model.Penyewaan;
import akustika.model.Perangkat;
import akustika.model.StatusSewa;
import akustika.util.CsvExporter;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;

/** Penghubung view dan DAO untuk transaksi penyewaan. Tidak berisi kode Swing. */
public class PenyewaanController {
    private final PenyewaanDao dao = new PenyewaanDao();

    /**
     * Menyusun objek Penyewaan (belum disimpan) dari pilihan di keranjang.
     *
     * @param keranjang perangkat beserta jumlahnya
     * @throws ValidasiException bila pelanggan belum dipilih, lama sewa kurang dari 1, atau keranjang kosong
     */
    public Penyewaan buatDraft(Pelanggan pelanggan, int lamaHari, Map<Perangkat, Integer> keranjang)
            throws ValidasiException {
        if (pelanggan == null) throw new ValidasiException("Pilih pelanggan terlebih dahulu.");
        if (lamaHari < 1) throw new ValidasiException("Lama sewa minimal 1 hari.");
        if (keranjang.isEmpty()) throw new ValidasiException("Keranjang kosong. Tambahkan minimal satu perangkat.");
        Penyewaan p = new Penyewaan(0, pelanggan, LocalDate.now(), lamaHari, StatusSewa.AKTIF);
        keranjang.forEach((perangkat, jumlah) -> p.tambahDetail(new DetailPenyewaan(perangkat, jumlah)));
        return p;
    }

    /** @return total tagihan sementara untuk ditampilkan sebelum disimpan */
    public double hitungTotal(Pelanggan pelanggan, int lamaHari, Map<Perangkat, Integer> keranjang)
            throws ValidasiException {
        return buatDraft(pelanggan, lamaHari, keranjang).hitungTotal();
    }

    public void sewa(Pelanggan pelanggan, int lamaHari, Map<Perangkat, Integer> keranjang) throws AkustikaException {
        dao.simpan(buatDraft(pelanggan, lamaHari, keranjang));
    }

    public void selesaikan(int id) throws AkustikaException { dao.selesaikan(id); }

    public void hapus(int id) throws AkustikaException { dao.hapus(id); }

    public void ubahLama(int id, int lamaHari) throws AkustikaException {
        if (lamaHari < 1) throw new ValidasiException("Lama sewa minimal 1 hari.");
        Penyewaan p = dao.cari(id);
        p.setLamaHari(lamaHari);
        dao.ubah(p);
    }

    /** @return seluruh penyewaan, terbaru di atas */
    public List<Penyewaan> semua() throws AkustikaException {
        return dao.semua().stream()
                .sorted(Comparator.comparing(Penyewaan::getTanggalSewa)
                        .thenComparingInt(Penyewaan::getId).reversed())
                .collect(Collectors.toList());
    }

    /** @return jumlah pendapatan dari penyewaan berstatus SELESAI pada daftar yang diberikan */
    public static double pendapatanSelesai(List<Penyewaan> daftar) {
        return daftar.stream().filter(p -> p.getStatus() == StatusSewa.SELESAI)
                .mapToDouble(Penyewaan::hitungTotal).sum();
    }

    public boolean eksporRekap(Path tujuan, BooleanSupplier dibatalkan) throws AkustikaException {
        return CsvExporter.ekspor(tujuan, dao.semua(), dibatalkan);
    }
}
