package akustika;

import akustika.exception.ValidasiException;
import akustika.model.DetailPenyewaan;
import akustika.model.JenisPelanggan;
import akustika.model.Mikrofon;
import akustika.model.Pelanggan;
import akustika.model.Penyewaan;
import akustika.model.Perangkat;
import akustika.model.PerangkatFactory;
import akustika.model.SpeakerAktif;
import akustika.model.StatusSewa;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PenyewaanTest {

    private Penyewaan buat(JenisPelanggan jenis) {
        Pelanggan pel = new Pelanggan(1, "Budi", "081234567890", "Medan", jenis);
        Penyewaan s = new Penyewaan(1, pel, LocalDate.of(2026, 12, 10), 2, StatusSewa.AKTIF);
        Perangkat speaker = new SpeakerAktif(1, "JBL", "JBL", 100_000, 5, 5);
        Perangkat mic = new Mikrofon(2, "SM58", "Shure", 10_000, 10, 10);
        s.tambahDetail(new DetailPenyewaan(speaker, 1)); // 200.000 + 50.000 = 250.000
        s.tambahDetail(new DetailPenyewaan(mic, 4));     // 80.000 x 0,9 = 72.000
        return s;
    }

    @Test
    void totalPelangganUmumTanpaDiskon() {
        assertEquals(322_000, buat(JenisPelanggan.UMUM).hitungTotal(), 0.001);
    }

    @Test
    void totalPelangganInstansiDiskonLimaBelasPersen() {
        assertEquals(273_700, buat(JenisPelanggan.INSTANSI).hitungTotal(), 0.001); // 322.000 x 0,85
    }

    @Test
    void tanggalKembaliDihitungDariLamaSewa() {
        assertEquals(LocalDate.of(2026, 12, 12), buat(JenisPelanggan.UMUM).getTanggalKembali());
    }

    @Test
    void factoryMembuatKelasSesuaiJenis() throws ValidasiException {
        Perangkat p = PerangkatFactory.buat("mixer", 1, "X", "Y", 1000, 1, 1);
        assertEquals("MIXER", p.getJenis());
    }

    @Test
    void factoryMenolakJenisTakDikenali() { // keadaan gagal
        ValidasiException e = assertThrows(ValidasiException.class,
                () -> PerangkatFactory.buat("LAMPU", 1, "X", "Y", 1000, 1, 1));
        assertTrue(e.getMessage().contains("tidak dikenali"));
    }
}
