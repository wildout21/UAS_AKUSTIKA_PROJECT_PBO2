package akustika.controller;

import akustika.dao.PerangkatDao;
import akustika.exception.AkustikaException;
import akustika.model.Perangkat;
import akustika.model.PerangkatFactory;
import akustika.util.CsvExporter;
import akustika.util.Validator;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;

/** Penghubung view dan DAO untuk perangkat: validasi masukan, pencarian, pengurutan, ringkasan. */
public class PerangkatController {
    private final PerangkatDao dao = new PerangkatDao();

    /** Pengurutan nama perangkat tanpa membedakan huruf besar/kecil. */
    public static final Comparator<Perangkat> URUT_NAMA =
            Comparator.comparing(Perangkat::getNama, String.CASE_INSENSITIVE_ORDER);

    public void tambah(String nama, String merek, String jenis, String harga, String stok) throws AkustikaException {
        dao.simpan(bentuk(0, nama, merek, jenis, harga, stok));
    }

    public void ubah(int id, String nama, String merek, String jenis, String harga, String stok) throws AkustikaException {
        dao.ubah(bentuk(id, nama, merek, jenis, harga, stok));
    }

    public void hapus(int id) throws AkustikaException { dao.hapus(id); }

    private Perangkat bentuk(int id, String nama, String merek, String jenis, String harga, String stok)
            throws AkustikaException {
        int jumlahStok = Validator.bilanganBulat("Stok", stok, 0);
        return PerangkatFactory.buat(jenis, id,
                Validator.wajibIsi("Nama", nama), Validator.wajibIsi("Merek", merek),
                Validator.hargaPositif("Harga per hari", harga), jumlahStok, jumlahStok);
    }

    /**
     * Mencari perangkat berdasarkan kata kunci (nama, merek, atau jenis) lalu mengurutkan menurut nama.
     *
     * @param kata          kata kunci; kosong berarti semua
     * @param hanyaTersedia true bila hanya menampilkan yang stoknya masih ada
     * @return daftar hasil terurut
     */
    public List<Perangkat> cari(String kata, boolean hanyaTersedia) throws AkustikaException {
        String k = kata == null ? "" : kata.trim().toLowerCase();
        return dao.semua().stream()
                .filter(p -> !hanyaTersedia || p.getStokTersedia() > 0)
                .filter(p -> k.isEmpty()
                        || p.getNama().toLowerCase().contains(k)
                        || p.getMerek().toLowerCase().contains(k)
                        || p.getJenis().toLowerCase().contains(k))
                .sorted(URUT_NAMA)
                .collect(Collectors.toList());
    }

    /** @return jumlah stok tersedia dikelompokkan per jenis perangkat */
    public Map<String, Integer> stokPerJenis() throws AkustikaException {
        Map<String, Integer> hasil = new TreeMap<>();
        for (Perangkat p : dao.semua()) {
            hasil.merge(p.getJenis(), p.getStokTersedia(), Integer::sum);
        }
        return hasil;
    }

    public boolean ekspor(Path tujuan, BooleanSupplier dibatalkan) throws AkustikaException {
        return CsvExporter.ekspor(tujuan, dao.semua(), dibatalkan);
    }
}
