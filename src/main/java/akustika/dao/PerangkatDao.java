package akustika.dao;

import akustika.exception.AkustikaException;
import akustika.exception.DataTidakDitemukanException;
import akustika.exception.DatabaseException;
import akustika.exception.ValidasiException;
import akustika.model.Perangkat;
import akustika.model.PerangkatFactory;
import akustika.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Akses data tabel perangkat. Seluruh query memakai PreparedStatement. */
// ATRIBUSI AI: pola DAO JDBC ini dibuat dengan bantuan Claude (Anthropic); query UPDATE stok perlu dipahami sendiri sebelum dipresentasikan.
public class PerangkatDao implements CrudDao<Perangkat> {

    /**
     * Mengubah satu baris ResultSet menjadi objek Perangkat lewat factory.
     *
     * @param rs ResultSet yang kursornya sudah berada di baris data
     * @return objek turunan Perangkat sesuai kolom jenis
     */
    public static Perangkat petakan(ResultSet rs) throws SQLException, ValidasiException {
        return PerangkatFactory.buat(rs.getString("jenis"), rs.getInt("id_perangkat"),
                rs.getString("nama"), rs.getString("merek"), rs.getDouble("harga_per_hari"),
                rs.getInt("stok_total"), rs.getInt("stok_tersedia"));
    }

    @Override
    public void simpan(Perangkat p) throws AkustikaException {
        String sql = "INSERT INTO perangkat (nama, merek, jenis, harga_per_hari, stok_total, stok_tersedia) VALUES (?,?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getMerek());
            ps.setString(3, p.getJenis());
            ps.setDouble(4, p.getHargaPerHari());
            ps.setInt(5, p.getStokTotal());
            ps.setInt(6, p.getStokTotal());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) p.setId(kunci.getInt(1));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan data perangkat.", e);
        }
    }

    @Override
    public void ubah(Perangkat p) throws AkustikaException {
        // Stok tersedia ikut bergeser sebesar selisih stok total; ditolak bila hasilnya negatif.
        String sql = "UPDATE perangkat SET nama=?, merek=?, jenis=?, harga_per_hari=?, "
                + "stok_tersedia = stok_tersedia + (? - stok_total), stok_total=? "
                + "WHERE id_perangkat=? AND stok_tersedia + (? - stok_total) >= 0";
        int baris;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getMerek());
            ps.setString(3, p.getJenis());
            ps.setDouble(4, p.getHargaPerHari());
            ps.setInt(5, p.getStokTotal());
            ps.setInt(6, p.getStokTotal());
            ps.setInt(7, p.getId());
            ps.setInt(8, p.getStokTotal());
            baris = ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengubah data perangkat.", e);
        }
        if (baris == 0) {
            cari(p.getId()); // melempar DataTidakDitemukanException bila memang tidak ada
            throw new ValidasiException("Stok total tidak boleh lebih kecil dari jumlah perangkat yang sedang disewa.");
        }
    }

    @Override
    public void hapus(int id) throws AkustikaException {
        int baris;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM perangkat WHERE id_perangkat=?")) {
            ps.setInt(1, id);
            baris = ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new ValidasiException("Perangkat ini sudah tercatat pada data penyewaan sehingga tidak dapat dihapus.");
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus data perangkat.", e);
        }
        if (baris == 0) throw new DataTidakDitemukanException("Perangkat", id);
    }

    @Override
    public Perangkat cari(int id) throws AkustikaException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM perangkat WHERE id_perangkat=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return petakan(rs);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membaca data perangkat.", e);
        }
        throw new DataTidakDitemukanException("Perangkat", id);
    }

    @Override
    public List<Perangkat> semua() throws AkustikaException {
        List<Perangkat> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM perangkat ORDER BY nama");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.add(petakan(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membaca daftar perangkat.", e);
        }
        return hasil;
    }
}
