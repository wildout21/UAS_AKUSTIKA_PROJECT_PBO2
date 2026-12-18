package akustika;

import akustika.exception.BerkasException;
import akustika.util.DatabaseConnection;
import akustika.util.DatabaseInitializer;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseTest {

    @Test
    void pesanAksesDitolakMenyebutBerkasKonfigurasi() {
        String pesan = DatabaseConnection.jelaskan(new SQLException("x", "28000", 1045));
        assertTrue(pesan.contains("akustika.properties"));
    }

    @Test
    void pesanDatabaseTidakAdaMenyebutDatabaseBelumDibuat() {
        String pesan = DatabaseConnection.jelaskan(new SQLException("x", "42000", 1049));
        assertTrue(pesan.contains("belum dibuat"));
    }

    @Test
    void pecahMembuangKomentarDanPerintahKosong() {
        List<String> hasil = DatabaseInitializer.pecah("-- komentar\nCREATE TABLE a (id INT);\n\nINSERT INTO a VALUES (1);\n");
        assertEquals(List.of("CREATE TABLE a (id INT)", "INSERT INTO a VALUES (1)"), hasil);
    }

    @Test
    void skripBawaanAplikasiTerbacaDanTidakMenghapusDatabase() throws BerkasException {
        String skrip = DatabaseInitializer.bacaSkrip();
        assertFalse(skrip.toUpperCase().contains("DROP DATABASE"));
        assertTrue(DatabaseInitializer.pecah(skrip).size() >= 10);
    }
}
