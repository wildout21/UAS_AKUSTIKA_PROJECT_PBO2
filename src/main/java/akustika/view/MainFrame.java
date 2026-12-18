package akustika.view;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import java.util.List;

/** Jendela utama: tiga tab (Penyewaan, Perangkat, Pelanggan). Data dimuat ulang saat tab berpindah. */
public class MainFrame extends JFrame {
    public MainFrame() {
        super("AKUSTIKA - Sistem Informasi Penyewaan Perangkat Sound System");
        PenyewaanPanel penyewaan = new PenyewaanPanel();
        PerangkatPanel perangkat = new PerangkatPanel();
        PelangganPanel pelanggan = new PelangganPanel();
        List<Runnable> penyegar = List.of(penyewaan::refresh, perangkat::refresh, pelanggan::refresh);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Penyewaan", penyewaan);
        tab.addTab("Perangkat", perangkat);
        tab.addTab("Pelanggan", pelanggan);
        tab.addChangeListener(e -> penyegar.get(tab.getSelectedIndex()).run());

        setContentPane(tab);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 650);
        setLocationRelativeTo(null);
    }
}
