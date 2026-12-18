package akustika.util;

import akustika.exception.BerkasException;
import akustika.exception.ValidasiException;
import akustika.model.DapatDiekspor;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.BooleanSupplier;

/** Penulis berkas CSV untuk objek DapatDiekspor. Dapat dibatalkan di tengah jalan. */
public final class CsvExporter {
    private CsvExporter() { }

    /**
     * Menulis daftar objek ke berkas CSV baris demi baris.
     * Bila dibatalkan, berkas yang setengah jadi dihapus.
     *
     * @param tujuan    berkas keluaran
     * @param data      objek yang ditulis
     * @param dibatalkan dicek tiap baris; true menghentikan penulisan
     * @return true bila selesai, false bila dibatalkan
     * @throws ValidasiException bila data kosong
     * @throws BerkasException   bila berkas tidak dapat ditulis
     */
    public static boolean ekspor(Path tujuan, List<? extends DapatDiekspor> data, BooleanSupplier dibatalkan)
            throws ValidasiException, BerkasException {
        if (data.isEmpty()) {
            throw new ValidasiException("Tidak ada data untuk diekspor.");
        }
        boolean selesai = true;
        try (BufferedWriter w = Files.newBufferedWriter(tujuan, StandardCharsets.UTF_8)) {
            w.write(gabung(data.get(0).judulKolom()));
            w.newLine();
            for (DapatDiekspor d : data) {
                if (dibatalkan.getAsBoolean()) {
                    selesai = false;
                    break;
                }
                w.write(gabung(d.barisCsv()));
                w.newLine();
            }
        } catch (IOException e) {
            throw new BerkasException("Berkas tidak dapat ditulis. Periksa folder tujuan dan izin aksesnya.", e);
        }
        if (!selesai) {
            try {
                Files.deleteIfExists(tujuan);
            } catch (IOException e) {
                throw new BerkasException("Ekspor dibatalkan, tetapi berkas sementara gagal dihapus.", e);
            }
        }
        return selesai;
    }

    /**
     * Menggabungkan kolom menjadi satu baris CSV; kolom yang memuat koma, kutip, atau baris baru diberi tanda kutip.
     *
     * @param kolom nilai-nilai kolom
     * @return satu baris CSV tanpa karakter baris baru di akhir
     */
    public static String gabung(String[] kolom) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < kolom.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(escape(kolom[i]));
        }
        return sb.toString();
    }

    private static String escape(String nilai) {
        String v = nilai == null ? "" : nilai;
        if (v.contains(",") || v.contains("\"") || v.contains("\n")) {
            return "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }
}
