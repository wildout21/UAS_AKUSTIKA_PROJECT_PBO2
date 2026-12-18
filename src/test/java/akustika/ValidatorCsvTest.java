package akustika;

import akustika.exception.ValidasiException;
import akustika.model.Pelanggan;
import akustika.model.JenisPelanggan;
import akustika.util.CsvExporter;
import akustika.util.Validator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidatorCsvTest {

    @Test
    void stokNolDiterimaSebagaiBatasBawah() throws ValidasiException {
        assertEquals(0, Validator.bilanganBulat("Stok", "0", 0));
    }

    @Test
    void stokMinusSatuDitolak() { // batas tepat di bawah minimal
        assertThrows(ValidasiException.class, () -> Validator.bilanganBulat("Stok", "-1", 0));
    }

    @Test
    void hargaHurufDitolakDenganPesanRamah() {
        ValidasiException e = assertThrows(ValidasiException.class, () -> Validator.hargaPositif("Harga", "abc"));
        assertEquals("Harga harus berupa angka.", e.getMessage());
    }

    @Test
    void teleponTerlaluPendekDitolak() {
        assertThrows(ValidasiException.class, () -> Validator.nomorTelepon("Telepon", "0812"));
    }

    @Test
    void csvMengutipKolomYangMemuatKoma() {
        assertEquals("1,\"Medan, Sumut\"", CsvExporter.gabung(new String[]{"1", "Medan, Sumut"}));
    }

    @Test
    void eksporDibatalkanMenghapusBerkas(@TempDir Path folder) throws Exception {
        Path berkas = folder.resolve("p.csv");
        List<Pelanggan> data = List.of(new Pelanggan(1, "A", "0812345678", "X", JenisPelanggan.UMUM));
        boolean selesai = CsvExporter.ekspor(berkas, data, () -> true);
        assertFalse(selesai);
        assertFalse(Files.exists(berkas));
    }

    @Test
    void eksporDataKosongDitolak(@TempDir Path folder) throws IOException {
        assertThrows(ValidasiException.class, () -> CsvExporter.ekspor(folder.resolve("k.csv"), List.of(), () -> false));
    }
}
