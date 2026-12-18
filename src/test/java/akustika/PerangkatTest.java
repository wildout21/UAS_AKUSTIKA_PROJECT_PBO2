package akustika;

import akustika.model.Mikrofon;
import akustika.model.Mixer;
import akustika.model.Perangkat;
import akustika.model.SpeakerAktif;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// ATRIBUSI AI: kasus uji dibuat dengan bantuan Claude (Anthropic); nilai harapan sudah dihitung ulang dengan tangan.
class PerangkatTest {

    @Test
    void speakerMenambahBiayaTeknisiTetap() {
        Perangkat speaker = new SpeakerAktif(1, "JBL", "JBL", 100_000, 5, 5);
        assertEquals(250_000, speaker.hitungBiaya(2, 1), 0.001); // 200.000 + 50.000
    }

    @Test
    void mixerBatasHariDuaBelumDapatDiskon() {
        Perangkat mixer = new Mixer(2, "X32", "Behringer", 100_000, 2, 2);
        assertEquals(200_000, mixer.hitungBiaya(2, 1), 0.001); // batas bawah: 2 hari
    }

    @Test
    void mixerBatasHariTigaMulaiDapatDiskon() {
        Perangkat mixer = new Mixer(2, "X32", "Behringer", 100_000, 2, 2);
        assertEquals(270_000, mixer.hitungBiaya(3, 1), 0.001); // batas: 3 hari, diskon 10%
    }

    @Test
    void mikrofonTigaUnitBelumDapatDiskonPaket() {
        Perangkat mic = new Mikrofon(3, "SM58", "Shure", 10_000, 10, 10);
        assertEquals(30_000, mic.hitungBiaya(1, 3), 0.001); // batas bawah: 3 unit
    }

    @Test
    void mikrofonEmpatUnitMulaiDapatDiskonPaket() {
        Perangkat mic = new Mikrofon(3, "SM58", "Shure", 10_000, 10, 10);
        assertEquals(36_000, mic.hitungBiaya(1, 4), 0.001); // batas: 4 unit, diskon 10%
    }

    @Test
    void lamaSewaNolDitolak() { // keadaan gagal
        Perangkat speaker = new SpeakerAktif(1, "JBL", "JBL", 100_000, 5, 5);
        assertThrows(IllegalArgumentException.class, () -> speaker.hitungBiaya(0, 1));
    }

    @Test
    void koleksiBertipeIndukDihitungSecaraPolimorfik() {
        List<Perangkat> semua = List.of(
                new SpeakerAktif(1, "S", "A", 100_000, 1, 1),
                new Mixer(2, "M", "B", 100_000, 1, 1),
                new Mikrofon(3, "K", "C", 100_000, 1, 1));
        double total = semua.stream().mapToDouble(p -> p.hitungBiaya(1, 1)).sum();
        assertEquals(350_000, total, 0.001); // 150.000 + 100.000 + 100.000
    }
}
