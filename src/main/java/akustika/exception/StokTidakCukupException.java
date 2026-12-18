package akustika.exception;

/** Jumlah perangkat yang disewa melebihi stok yang tersedia. */
public class StokTidakCukupException extends AkustikaException {
    public StokTidakCukupException(String namaPerangkat) {
        super("Stok perangkat \"" + namaPerangkat + "\" tidak mencukupi untuk jumlah yang diminta.");
    }
}
