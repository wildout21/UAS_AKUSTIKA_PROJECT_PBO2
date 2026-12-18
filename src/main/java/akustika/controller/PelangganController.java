package akustika.controller;

import akustika.dao.PelangganDao;
import akustika.exception.AkustikaException;
import akustika.model.JenisPelanggan;
import akustika.model.Pelanggan;
import akustika.util.CsvExporter;
import akustika.util.Validator;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;

/** Penghubung view dan DAO untuk pelanggan. */
public class PelangganController {
    private final PelangganDao dao = new PelangganDao();

    public void tambah(String nama, String telp, String alamat, JenisPelanggan jenis) throws AkustikaException {
        dao.simpan(bentuk(0, nama, telp, alamat, jenis));
    }

    public void ubah(int id, String nama, String telp, String alamat, JenisPelanggan jenis) throws AkustikaException {
        dao.ubah(bentuk(id, nama, telp, alamat, jenis));
    }

    public void hapus(int id) throws AkustikaException { dao.hapus(id); }

    private Pelanggan bentuk(int id, String nama, String telp, String alamat, JenisPelanggan jenis)
            throws AkustikaException {
        return new Pelanggan(id, Validator.wajibIsi("Nama", nama), Validator.nomorTelepon("No. telepon", telp),
                Validator.wajibIsi("Alamat", alamat), jenis);
    }

    /**
     * Mencari pelanggan berdasarkan nama atau nomor telepon, terurut menurut nama.
     *
     * @param kata kata kunci; kosong berarti semua
     */
    public List<Pelanggan> cari(String kata) throws AkustikaException {
        String k = kata == null ? "" : kata.trim().toLowerCase();
        return dao.semua().stream()
                .filter(p -> k.isEmpty() || p.getNama().toLowerCase().contains(k) || p.getNoTelp().contains(k))
                .sorted(Comparator.comparing(Pelanggan::getNama, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    public boolean ekspor(Path tujuan, BooleanSupplier dibatalkan) throws AkustikaException {
        return CsvExporter.ekspor(tujuan, dao.semua(), dibatalkan);
    }
}
