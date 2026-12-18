package akustika.view;

import akustika.controller.PelangganController;
import akustika.controller.PenyewaanController;
import akustika.controller.PerangkatController;
import akustika.exception.AkustikaException;
import akustika.model.DetailPenyewaan;
import akustika.model.Pelanggan;
import akustika.model.Penyewaan;
import akustika.model.Perangkat;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Tab transaksi penyewaan: keranjang perangkat, simpan sewa, selesaikan, ubah lama, hapus, ekspor rekap. */
// ATRIBUSI AI: tata letak panel, keranjang, dan event handler dibuat dengan bantuan Claude (Anthropic).
public class PenyewaanPanel extends JPanel {
    private final PenyewaanController controller = new PenyewaanController();
    private final PelangganController pelangganController = new PelangganController();
    private final PerangkatController perangkatController = new PerangkatController();

    private final JComboBox<Pelanggan> cbPelanggan = new JComboBox<>();
    private final JComboBox<Perangkat> cbPerangkat = new JComboBox<>();
    private final JSpinner spLama = new JSpinner(new SpinnerNumberModel(1, 1, 365, 1));
    private final JSpinner spJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final JLabel lblTotal = new JLabel("Total: Rp 0");

    private final Map<Perangkat, Integer> keranjang = new LinkedHashMap<>();
    private final List<Perangkat> urutanKeranjang = new ArrayList<>();
    private final DefaultTableModel modelKeranjang = ViewUtil.modelTabel("Perangkat", "Jenis", "Jumlah", "Tersedia");
    private final JTable tabelKeranjang = new JTable(modelKeranjang);

    private final DefaultTableModel modelRiwayat = ViewUtil.modelTabel(
            "ID", "Pelanggan", "Tgl Sewa", "Kembali", "Lama", "Status", "Total");
    private final JTable tabelRiwayat = new JTable(modelRiwayat);
    private List<Penyewaan> riwayat = new ArrayList<>();

    public PenyewaanPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel atas = new JPanel(new BorderLayout(6, 6));
        atas.setBorder(BorderFactory.createTitledBorder("Penyewaan Baru"));
        JPanel baris1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambah = new JButton("Tambah ke Keranjang");
        baris1.add(new JLabel("Pelanggan")); baris1.add(cbPelanggan);
        baris1.add(new JLabel("Lama sewa (hari)")); baris1.add(spLama);
        baris1.add(new JLabel("  Perangkat")); baris1.add(cbPerangkat);
        baris1.add(new JLabel("Jumlah")); baris1.add(spJumlah);
        baris1.add(btnTambah);
        atas.add(baris1, BorderLayout.NORTH);

        JScrollPane spKeranjang = new JScrollPane(tabelKeranjang);
        spKeranjang.setPreferredSize(new Dimension(100, 110));
        atas.add(spKeranjang, BorderLayout.CENTER);

        JPanel baris3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnBuangItem = new JButton("Buang Item");
        JButton btnSimpan = new JButton("Simpan Penyewaan");
        baris3.add(btnBuangItem); baris3.add(lblTotal); baris3.add(btnSimpan);
        atas.add(baris3, BorderLayout.SOUTH);
        add(atas, BorderLayout.NORTH);

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.setBorder(BorderFactory.createTitledBorder("Riwayat Penyewaan"));
        tabelRiwayat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tengah.add(new JScrollPane(tabelRiwayat), BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSelesai = new JButton("Tandai Selesai (Dikembalikan)");
        JButton btnUbahLama = new JButton("Ubah Lama Sewa (pakai nilai di atas)");
        JButton btnHapus = new JButton("Hapus");
        JButton btnEkspor = new JButton("Ekspor Rekap CSV");
        JButton btnSegarkan = new JButton("Segarkan");
        bawah.add(btnSelesai); bawah.add(btnUbahLama); bawah.add(btnHapus);
        bawah.add(btnEkspor); bawah.add(btnSegarkan);
        add(bawah, BorderLayout.SOUTH);

        btnTambah.addActionListener(e -> tambahKeKeranjang());
        btnBuangItem.addActionListener(e -> buangItem());
        btnSimpan.addActionListener(e -> simpan());
        cbPelanggan.addActionListener(e -> perbaruiTotal());
        spLama.addChangeListener(e -> perbaruiTotal());
        btnSelesai.addActionListener(e -> selesaikan());
        btnUbahLama.addActionListener(e -> ubahLama());
        btnHapus.addActionListener(e -> hapus());
        btnEkspor.addActionListener(e ->
                EksporWorker.mulai(this, "rekap_penyewaan.csv", controller::eksporRekap));
        btnSegarkan.addActionListener(e -> refresh());

        refresh();
    }

    /** Memuat ulang pilihan pelanggan, perangkat yang masih tersedia, dan riwayat. */
    public void refresh() {
        try {
            cbPelanggan.removeAllItems();
            for (Pelanggan p : pelangganController.cari("")) cbPelanggan.addItem(p);
            cbPerangkat.removeAllItems();
            for (Perangkat p : perangkatController.cari("", true)) cbPerangkat.addItem(p);
            riwayat = controller.semua();
            modelRiwayat.setRowCount(0);
            for (Penyewaan s : riwayat) {
                modelRiwayat.addRow(new Object[]{s.getId(), s.getPelanggan().getNama(), s.getTanggalSewa(),
                        s.getTanggalKembali(), s.getLamaHari() + " hari", s.getStatus(),
                        ViewUtil.rupiah(s.hitungTotal())});
            }
        } catch (AkustikaException e) {
            ViewUtil.error(this, e.getMessage());
        }
    }

    private void tambahKeKeranjang() {
        Perangkat p = (Perangkat) cbPerangkat.getSelectedItem();
        if (p == null) { ViewUtil.error(this, "Tidak ada perangkat yang tersedia."); return; }
        int jumlah = (Integer) spJumlah.getValue();
        int total = keranjang.getOrDefault(p, 0) + jumlah;
        if (total > p.getStokTersedia()) {
            ViewUtil.error(this, "Stok \"" + p.getNama() + "\" hanya tersedia " + p.getStokTersedia() + " unit.");
            return;
        }
        keranjang.put(p, total);
        muatKeranjang();
    }

    private void buangItem() {
        int baris = tabelKeranjang.getSelectedRow();
        if (baris < 0) { ViewUtil.error(this, "Pilih item di keranjang terlebih dahulu."); return; }
        keranjang.remove(urutanKeranjang.get(baris));
        muatKeranjang();
    }

    private void muatKeranjang() {
        modelKeranjang.setRowCount(0);
        urutanKeranjang.clear();
        keranjang.forEach((p, jumlah) -> {
            urutanKeranjang.add(p);
            modelKeranjang.addRow(new Object[]{p.getNama(), p.getJenis(), jumlah, p.getStokTersedia()});
        });
        perbaruiTotal();
    }

    private void perbaruiTotal() {
        if (keranjang.isEmpty() || cbPelanggan.getSelectedItem() == null) {
            lblTotal.setText("Total: Rp 0");
            return;
        }
        try {
            double total = controller.hitungTotal((Pelanggan) cbPelanggan.getSelectedItem(),
                    (Integer) spLama.getValue(), keranjang);
            lblTotal.setText("Total (setelah diskon pelanggan): " + ViewUtil.rupiah(total));
        } catch (AkustikaException e) {
            lblTotal.setText("Total: -");
        }
    }

    private void simpan() {
        try {
            controller.sewa((Pelanggan) cbPelanggan.getSelectedItem(), (Integer) spLama.getValue(), keranjang);
            keranjang.clear();
            muatKeranjang();
            refresh();
            ViewUtil.info(this, "Penyewaan berhasil disimpan dan stok perangkat sudah dikurangi.");
        } catch (AkustikaException e) {
            ViewUtil.error(this, e.getMessage());
            refresh();
        }
    }

    private Penyewaan terpilih() {
        int baris = tabelRiwayat.getSelectedRow();
        return baris < 0 ? null : riwayat.get(baris);
    }

    private void selesaikan() {
        Penyewaan s = terpilih();
        if (s == null) { ViewUtil.error(this, "Pilih penyewaan di tabel riwayat terlebih dahulu."); return; }
        try {
            controller.selesaikan(s.getId());
            refresh();
        } catch (AkustikaException e) {
            ViewUtil.error(this, e.getMessage());
        }
    }

    private void ubahLama() {
        Penyewaan s = terpilih();
        if (s == null) { ViewUtil.error(this, "Pilih penyewaan di tabel riwayat terlebih dahulu."); return; }
        try {
            controller.ubahLama(s.getId(), (Integer) spLama.getValue());
            refresh();
        } catch (AkustikaException e) {
            ViewUtil.error(this, e.getMessage());
        }
    }

    private void hapus() {
        Penyewaan s = terpilih();
        if (s == null) { ViewUtil.error(this, "Pilih penyewaan di tabel riwayat terlebih dahulu."); return; }
        if (!ViewUtil.konfirmasi(this, "Hapus penyewaan #" + s.getId() + "? Stok perangkat akan dikembalikan bila masih aktif.")) return;
        try {
            controller.hapus(s.getId());
            refresh();
        } catch (AkustikaException e) {
            ViewUtil.error(this, e.getMessage());
        }
    }
}
