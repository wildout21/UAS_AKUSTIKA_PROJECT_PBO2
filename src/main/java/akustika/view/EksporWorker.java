package akustika.view;

import akustika.exception.AkustikaException;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Component;
import java.io.File;
import java.nio.file.Path;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.function.BooleanSupplier;

/**
 * Menjalankan ekspor berkas di thread latar belakang memakai SwingWorker,
 * dengan dialog progres dan tombol Batal. Pembatalan aman: pekerjaan memeriksa
 * status batal setiap baris, lalu berkas setengah jadi dihapus oleh CsvExporter.
 */
// ATRIBUSI AI: pola SwingWorker + dialog batal dibuat dengan bantuan Claude (Anthropic); pahami hubungan isCancelled dan BooleanSupplier.
final class EksporWorker {
    private EksporWorker() { }

    /** Pekerjaan ekspor yang dapat dibatalkan. */
    @FunctionalInterface
    interface Pekerjaan {
        boolean jalankan(Path tujuan, BooleanSupplier dibatalkan) throws AkustikaException;
    }

    static void mulai(Component induk, String namaBawaan, Pekerjaan pekerjaan) {
        JFileChooser pemilih = new JFileChooser();
        pemilih.setSelectedFile(new File(namaBawaan));
        if (pemilih.showSaveDialog(induk) != JFileChooser.APPROVE_OPTION) return;
        Path tujuan = pemilih.getSelectedFile().toPath();

        JDialog dialog = new JDialog(javax.swing.SwingUtilities.getWindowAncestor(induk), "Mengekspor...");
        JProgressBar bar = new JProgressBar();
        bar.setIndeterminate(true);
        JButton batal = new JButton("Batal");
        JPanel isi = new JPanel(new BorderLayout(8, 8));
        isi.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        isi.add(new JLabel("Sedang menulis berkas CSV..."), BorderLayout.NORTH);
        isi.add(bar, BorderLayout.CENTER);
        isi.add(batal, BorderLayout.SOUTH);
        dialog.setContentPane(isi);
        dialog.pack();
        dialog.setLocationRelativeTo(induk);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            private String pesanError;

            @Override
            protected Boolean doInBackground() {
                try {
                    return pekerjaan.jalankan(tujuan, this::isCancelled);
                } catch (AkustikaException e) {
                    pesanError = e.getMessage();
                    return false;
                }
            }

            @Override
            protected void done() {
                dialog.dispose();
                try {
                    boolean selesai = get();
                    if (pesanError != null) ViewUtil.error(induk, pesanError);
                    else if (selesai) ViewUtil.info(induk, "Ekspor selesai:\n" + tujuan);
                    else ViewUtil.info(induk, "Ekspor dibatalkan.");
                } catch (CancellationException e) {
                    ViewUtil.info(induk, "Ekspor dibatalkan.");
                } catch (InterruptedException | ExecutionException e) {
                    ViewUtil.error(induk, "Ekspor gagal karena kesalahan tak terduga.");
                }
            }
        };
        batal.addActionListener(e -> worker.cancel(true));
        worker.execute();
        dialog.setVisible(true);
    }
}
