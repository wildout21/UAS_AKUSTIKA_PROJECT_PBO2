package akustika.view;

import akustika.controller.PerangkatController;
import akustika.exception.AkustikaException;
import akustika.model.Perangkat;
import akustika.model.PerangkatFactory;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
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

/** Tab pengelolaan perangkat: CRUD, pencarian, penyaringan stok, dan ekspor CSV. */
// ATRIBUSI AI: tata letak panel dan event handler dibuat dengan bantuan Claude (Anthropic).
public class PerangkatPanel extends JPanel {
    private final PerangkatController controller = new PerangkatController();
    private final JTextField tfNama = new JTextField();
    private final JTextField tfMerek = new JTextField();
    private final JComboBox<String> cbJenis = new JComboBox<>(PerangkatFactory.JENIS_TERSEDIA);
    private final JTextField tfHarga = new JTextField();
    private final JTextField tfStok = new JTextField();
    private final JTextField tfCari = new JTextField(18);
    private final JCheckBox cbTersedia = new JCheckBox("Hanya yang tersedia");
    private final DefaultTableModel model = ViewUtil.modelTabel(
            "ID", "Nama", "Merek", "Jenis", "Harga/Hari", "Stok Total", "Tersedia");
    private final JTable tabel = new JTable(model);
    private final JLabel lblRingkasan = new JLabel(" ");
    private List<Perangkat> tampil = new ArrayList<>();

    public PerangkatPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel form = new JPanel(new GridLayout(0, 4, 8, 6));
        form.setBorder(BorderFactory.createTitledBorder("Data Perangkat"));
        form.add(new JLabel("Nama")); form.add(tfNama);
        form.add(new JLabel("Merek")); form.add(tfMerek);
        form.add(new JLabel("Jenis")); form.add(cbJenis);
        form.add(new JLabel("Harga per hari (Rp)")); form.add(tfHarga);
        form.add(new JLabel("Stok total")); form.add(tfStok);

        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersih = new JButton("Bersihkan");
        JButton btnCari = new JButton("Cari");
        JButton btnEkspor = new JButton("Ekspor CSV");

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(btnTambah); tombol.add(btnUbah); tombol.add(btnHapus); tombol.add(btnBersih);
        tombol.add(new JLabel("   Cari:")); tombol.add(tfCari); tombol.add(cbTersedia);
        tombol.add(btnCari); tombol.add(btnEkspor);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form, BorderLayout.CENTER);
        atas.add(tombol, BorderLayout.SOUTH);
        add(atas, BorderLayout.NORTH);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(lblRingkasan, BorderLayout.SOUTH);

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) isiFormDariBaris();
        });
        btnTambah.addActionListener(e -> tambah());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersihkan());
        btnCari.addActionListener(e -> refresh());
        tfCari.addActionListener(e -> refresh());
        cbTersedia.addActionListener(e -> refresh());
        btnEkspor.addActionListener(e ->
                EksporWorker.mulai(this, "perangkat.csv", controller::ekspor));

        refresh();
    }

    /** Memuat ulang tabel sesuai kata kunci dan filter yang aktif. */
    public void refresh() {
        try {
            tampil = controller.cari(tfCari.getText(), cbTersedia.isSelected());
            model.setRowCount(0);
            for (Perangkat p : tampil) {
                model.addRow(new Object[]{p.getId(), p.getNama(), p.getMerek(), p.getJenis(),
                        ViewUtil.rupiah(p.getHargaPerHari()), p.getStokTotal(), p.getStokTersedia()});
            }
            lblRingkasan.setText("Stok tersedia per jenis: " + controller.stokPerJenis());
        } catch (AkustikaException e) {
            ViewUtil.error(this, e.getMessage());
        }
    }

    private Perangkat terpilih() {
        int baris = tabel.getSelectedRow();
        return baris < 0 ? null : tampil.get(baris);
    }

    private void isiFormDariBaris() {
        Perangkat p = terpilih();
        if (p == null) return;
        tfNama.setText(p.getNama());
        tfMerek.setText(p.getMerek());
        cbJenis.setSelectedItem(p.getJenis());
        tfHarga.setText(String.valueOf((long) p.getHargaPerHari()));
        tfStok.setText(String.valueOf(p.getStokTotal()));
    }

    private void tambah() {
        try {
            controller.tambah(tfNama.getText(), tfMerek.getText(), (String) cbJenis.getSelectedItem(),
                    tfHarga.getText(), tfStok.getText());
            bersihkan();
            refresh();
        } catch (AkustikaException e) {
            ViewUtil.error(this, e.getMessage());
        }
    }

    private void ubah() {
        Perangkat p = terpilih();
        if (p == null) { ViewUtil.error(this, "Pilih perangkat di tabel terlebih dahulu."); return; }
        try {
            controller.ubah(p.getId(), tfNama.getText(), tfMerek.getText(), (String) cbJenis.getSelectedItem(),
                    tfHarga.getText(), tfStok.getText());
            refresh();
        } catch (AkustikaException e) {
            ViewUtil.error(this, e.getMessage());
        }
    }

    private void hapus() {
        Perangkat p = terpilih();
        if (p == null) { ViewUtil.error(this, "Pilih perangkat di tabel terlebih dahulu."); return; }
        if (!ViewUtil.konfirmasi(this, "Hapus perangkat \"" + p.getNama() + "\"?")) return;
        try {
            controller.hapus(p.getId());
            bersihkan();
            refresh();
        } catch (AkustikaException e) {
            ViewUtil.error(this, e.getMessage());
        }
    }

    private void bersihkan() {
        tfNama.setText(""); tfMerek.setText(""); tfHarga.setText(""); tfStok.setText("");
        cbJenis.setSelectedIndex(0);
        tabel.clearSelection();
    }
}
