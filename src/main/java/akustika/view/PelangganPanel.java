package akustika.view;

import akustika.controller.PelangganController;
import akustika.exception.AkustikaException;
import akustika.model.JenisPelanggan;
import akustika.model.Pelanggan;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/** Tab pengelolaan pelanggan: CRUD, pencarian, dan ekspor CSV. */
// ATRIBUSI AI: tata letak panel dan event handler dibuat dengan bantuan Claude (Anthropic).
public class PelangganPanel extends JPanel {
    private final PelangganController controller = new PelangganController();
    private final JTextField tfNama = new JTextField();
    private final JTextField tfTelp = new JTextField();
    private final JTextField tfAlamat = new JTextField();
    private final JComboBox<JenisPelanggan> cbJenis = new JComboBox<>(JenisPelanggan.values());
    private final JTextField tfCari = new JTextField(18);
    private final DefaultTableModel model = ViewUtil.modelTabel("ID", "Nama", "No. Telepon", "Alamat", "Jenis");
    private final JTable tabel = new JTable(model);
    private List<Pelanggan> tampil = new ArrayList<>();

    public PelangganPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel form = new JPanel(new GridLayout(0, 4, 8, 6));
        form.setBorder(BorderFactory.createTitledBorder("Data Pelanggan"));
        form.add(new JLabel("Nama")); form.add(tfNama);
        form.add(new JLabel("No. telepon")); form.add(tfTelp);
        form.add(new JLabel("Alamat")); form.add(tfAlamat);
        form.add(new JLabel("Jenis (menentukan diskon)")); form.add(cbJenis);

        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersih = new JButton("Bersihkan");
        JButton btnCari = new JButton("Cari");
        JButton btnEkspor = new JButton("Ekspor CSV");
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(btnTambah); tombol.add(btnUbah); tombol.add(btnHapus); tombol.add(btnBersih);
        tombol.add(new JLabel("   Cari:")); tombol.add(tfCari); tombol.add(btnCari); tombol.add(btnEkspor);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form, BorderLayout.CENTER);
        atas.add(tombol, BorderLayout.SOUTH);
        add(atas, BorderLayout.NORTH);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) isiFormDariBaris();
        });
        btnTambah.addActionListener(e -> tambah());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersihkan());
        btnCari.addActionListener(e -> refresh());
        tfCari.addActionListener(e -> refresh());
        btnEkspor.addActionListener(e ->
                EksporWorker.mulai(this, "pelanggan.csv", controller::ekspor));

        refresh();
    }

    /** Memuat ulang tabel sesuai kata kunci pencarian. */
    public void refresh() {
        try {
            tampil = controller.cari(tfCari.getText());
            model.setRowCount(0);
            for (Pelanggan p : tampil) {
                model.addRow(new Object[]{p.getId(), p.getNama(), p.getNoTelp(), p.getAlamat(), p.getJenis()});
            }
        } catch (AkustikaException e) {
            ViewUtil.error(this, e.getMessage());
        }
    }

    private Pelanggan terpilih() {
        int baris = tabel.getSelectedRow();
        return baris < 0 ? null : tampil.get(baris);
    }

    private void isiFormDariBaris() {
        Pelanggan p = terpilih();
        if (p == null) return;
        tfNama.setText(p.getNama());
        tfTelp.setText(p.getNoTelp());
        tfAlamat.setText(p.getAlamat());
        cbJenis.setSelectedItem(p.getJenis());
    }

    private void tambah() {
        try {
            controller.tambah(tfNama.getText(), tfTelp.getText(), tfAlamat.getText(),
                    (JenisPelanggan) cbJenis.getSelectedItem());
            bersihkan();
            refresh();
        } catch (AkustikaException e) {
            ViewUtil.error(this, e.getMessage());
        }
    }

    private void ubah() {
        Pelanggan p = terpilih();
        if (p == null) { ViewUtil.error(this, "Pilih pelanggan di tabel terlebih dahulu."); return; }
        try {
            controller.ubah(p.getId(), tfNama.getText(), tfTelp.getText(), tfAlamat.getText(),
                    (JenisPelanggan) cbJenis.getSelectedItem());
            refresh();
        } catch (AkustikaException e) {
            ViewUtil.error(this, e.getMessage());
        }
    }

    private void hapus() {
        Pelanggan p = terpilih();
        if (p == null) { ViewUtil.error(this, "Pilih pelanggan di tabel terlebih dahulu."); return; }
        if (!ViewUtil.konfirmasi(this, "Hapus pelanggan \"" + p.getNama() + "\"?")) return;
        try {
            controller.hapus(p.getId());
            bersihkan();
            refresh();
        } catch (AkustikaException e) {
            ViewUtil.error(this, e.getMessage());
        }
    }

    private void bersihkan() {
        tfNama.setText(""); tfTelp.setText(""); tfAlamat.setText("");
        cbJenis.setSelectedIndex(0);
        tabel.clearSelection();
    }
}
