package akustika;

import akustika.exception.AkustikaException;
import akustika.exception.DatabaseException;
import akustika.util.DatabaseConnection;
import akustika.util.DatabaseInitializer;
import akustika.view.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.sql.Connection;
import java.sql.SQLException;

/** Titik masuk aplikasi AKUSTIKA. */
public class Main {
    public static void main(String[] args) {
        if (!pastikanDatabaseSiap()) {
            return;
        }
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Tampilan bawaan Swing dipakai bila tema sistem tidak tersedia; aplikasi tetap berjalan.
                System.err.println("Tema sistem tidak dapat dipakai: " + e.getMessage());
            }
            new MainFrame().setVisible(true);
        });
    }

    /**
     * Memeriksa koneksi. Bila database belum ada, menawarkan pembuatan otomatis beserta data contoh.
     *
     * @return true bila aplikasi boleh dilanjutkan
     */
    private static boolean pastikanDatabaseSiap() {
        try {
            cobaKoneksi();
            return true;
        } catch (DatabaseException e) {
            e.printStackTrace(); // penyebab teknis lengkap muncul di jendela Output
            if (e.getKodeSql() != DatabaseConnection.KODE_DB_TIDAK_ADA) {
                tampilkanGagal(e.getMessage());
                return false;
            }
            int jawab = JOptionPane.showConfirmDialog(null,
                    e.getMessage() + "\n\nBuat database beserta data contoh sekarang?",
                    "AKUSTIKA", JOptionPane.YES_NO_OPTION);
            if (jawab != JOptionPane.YES_OPTION) {
                return false;
            }
            try {
                DatabaseInitializer.buat();
                cobaKoneksi();
                return true;
            } catch (AkustikaException ex) {
                ex.printStackTrace();
                tampilkanGagal(ex.getMessage());
                return false;
            }
        }
    }

    private static void cobaKoneksi() throws DatabaseException {
        try (Connection tes = DatabaseConnection.getConnection()) {
            tes.isValid(2);
        } catch (SQLException e) {
            throw new DatabaseException("Koneksi basis data tidak dapat ditutup dengan benar.", e);
        }
    }

    private static void tampilkanGagal(String pesan) {
        JOptionPane.showMessageDialog(null, pesan, "AKUSTIKA tidak dapat dimulai", JOptionPane.ERROR_MESSAGE);
    }
}
