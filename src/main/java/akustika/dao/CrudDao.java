package akustika.dao;

import akustika.exception.AkustikaException;

import java.util.List;

/**
 * Kontrak CRUD generik untuk semua DAO.
 *
 * @param <T> tipe entitas
 */
public interface CrudDao<T> {
    void simpan(T entitas) throws AkustikaException;
    void ubah(T entitas) throws AkustikaException;
    void hapus(int id) throws AkustikaException;
    T cari(int id) throws AkustikaException;
    List<T> semua() throws AkustikaException;
}
