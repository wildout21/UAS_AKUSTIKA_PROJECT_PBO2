package akustika.exception;

/** Data dengan ID tertentu tidak ada di basis data (mungkin sudah dihapus). */
public class DataTidakDitemukanException extends AkustikaException {
    public DataTidakDitemukanException(String entitas, int id) {
        super(entitas + " dengan ID " + id + " tidak ditemukan. Mungkin data sudah dihapus.");
    }
}
