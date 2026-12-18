package akustika.dao;

import akustika.exception.AkustikaException;
import akustika.exception.DataTidakDitemukanException;
import akustika.exception.DatabaseException;
import akustika.exception.ValidasiException;
import akustika.model.JenisPelanggan;
import akustika.model.Pelanggan;
import akustika.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Akses data tabel pelanggan. */
public class PelangganDao implements CrudDao<Pelanggan> {

    private static Pelanggan petakan(ResultSet rs) throws SQLException {
        return new Pelanggan(rs.getInt("id_pelanggan"), rs.getString("nama"), rs.getString("no_telp"),
                rs.getString("alamat"), JenisPelanggan.valueOf(rs.getString("jenis")));
    }

    @Override
    public void simpan(Pelanggan p) throws AkustikaException {
        String sql = "INSERT INTO pelanggan (nama, no_telp, alamat, jenis) VALUES (?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getNoTelp());
            ps.setString(3, p.getAlamat());
            ps.setString(4, p.getJenis().name());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) p.setId(kunci.getInt(1));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan data pelanggan.", e);
        }
    }

    @Override
    public void ubah(Pelanggan p) throws AkustikaException {
        String sql = "UPDATE pelanggan SET nama=?, no_telp=?, alamat=?, jenis=? WHERE id_pelanggan=?";
        int baris;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getNoTelp());
            ps.setString(3, p.getAlamat());
            ps.setString(4, p.getJenis().name());
            ps.setInt(5, p.getId());
            baris = ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengubah data pelanggan.", e);
        }
        if (baris == 0) throw new DataTidakDitemukanException("Pelanggan", p.getId());
    }

    @Override
    public void hapus(int id) throws AkustikaException {
        int baris;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM pelanggan WHERE id_pelanggan=?")) {
            ps.setInt(1, id);
            baris = ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new ValidasiException("Pelanggan ini masih memiliki riwayat penyewaan sehingga tidak dapat dihapus.");
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus data pelanggan.", e);
        }
        if (baris == 0) throw new DataTidakDitemukanException("Pelanggan", id);
    }

    @Override
    public Pelanggan cari(int id) throws AkustikaException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM pelanggan WHERE id_pelanggan=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return petakan(rs);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membaca data pelanggan.", e);
        }
        throw new DataTidakDitemukanException("Pelanggan", id);
    }

    @Override
    public List<Pelanggan> semua() throws AkustikaException {
        List<Pelanggan> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM pelanggan ORDER BY nama");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.add(petakan(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membaca daftar pelanggan.", e);
        }
        return hasil;
    }
}
