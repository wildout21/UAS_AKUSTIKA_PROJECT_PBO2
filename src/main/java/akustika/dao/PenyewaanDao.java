package akustika.dao;

import akustika.exception.AkustikaException;
import akustika.exception.DataTidakDitemukanException;
import akustika.exception.DatabaseException;
import akustika.exception.StokTidakCukupException;
import akustika.exception.ValidasiException;
import akustika.model.DetailPenyewaan;
import akustika.model.JenisPelanggan;
import akustika.model.Pelanggan;
import akustika.model.Penyewaan;
import akustika.model.StatusSewa;
import akustika.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

/**
 * Akses data penyewaan. Simpan, hapus, dan selesaikan berjalan dalam satu transaksi database
 * karena mengubah stok perangkat (transaksi yang mengubah keadaan data lain).
 */
// ATRIBUSI AI: alur transaksi JDBC (commit/rollback) dibuat dengan bantuan Claude (Anthropic); pelajari urutan commit dan rollback sebelum demo.
public class PenyewaanDao implements CrudDao<Penyewaan> {

    private static final String SELECT_DASAR =
            "SELECT s.id_penyewaan, s.tanggal_sewa, s.lama_hari, s.status, "
            + "pl.id_pelanggan, pl.nama AS nama_pelanggan, pl.no_telp, pl.alamat, pl.jenis AS jenis_pelanggan "
            + "FROM penyewaan s JOIN pelanggan pl ON pl.id_pelanggan = s.id_pelanggan ";

    private static Penyewaan petakan(ResultSet rs) throws SQLException {
        Pelanggan pel = new Pelanggan(rs.getInt("id_pelanggan"), rs.getString("nama_pelanggan"),
                rs.getString("no_telp"), rs.getString("alamat"),
                JenisPelanggan.valueOf(rs.getString("jenis_pelanggan")));
        return new Penyewaan(rs.getInt("id_penyewaan"), pel, rs.getDate("tanggal_sewa").toLocalDate(),
                rs.getInt("lama_hari"), StatusSewa.valueOf(rs.getString("status")));
    }

    private static void muatDetail(Connection c, Penyewaan p) throws SQLException, ValidasiException {
        String sql = "SELECT d.jumlah, pr.* FROM detail_penyewaan d "
                + "JOIN perangkat pr ON pr.id_perangkat = d.id_perangkat WHERE d.id_penyewaan = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, p.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    p.tambahDetail(new DetailPenyewaan(PerangkatDao.petakan(rs), rs.getInt("jumlah")));
                }
            }
        }
    }

    @Override
    public void simpan(Penyewaan p) throws AkustikaException {
        if (p.getDetail().isEmpty()) {
            throw new ValidasiException("Keranjang kosong. Tambahkan minimal satu perangkat.");
        }
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int id = sisipHeader(c, p);
                for (DetailPenyewaan d : p.getDetail()) {
                    kurangiStok(c, d);
                    sisipDetail(c, id, d, p.getLamaHari());
                }
                c.commit();
                p.setId(id);
            } catch (AkustikaException e) {
                c.rollback();
                throw e;
            } catch (SQLException e) {
                c.rollback();
                throw new DatabaseException("Gagal menyimpan penyewaan. Tidak ada data yang berubah.", e);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan penyewaan.", e);
        }
    }

    private int sisipHeader(Connection c, Penyewaan p) throws SQLException {
        String sql = "INSERT INTO penyewaan (id_pelanggan, tanggal_sewa, lama_hari, status, total_biaya) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getPelanggan().getId());
            ps.setDate(2, Date.valueOf(p.getTanggalSewa()));
            ps.setInt(3, p.getLamaHari());
            ps.setString(4, p.getStatus().name());
            ps.setDouble(5, p.hitungTotal());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                kunci.next();
                return kunci.getInt(1);
            }
        }
    }

    private void kurangiStok(Connection c, DetailPenyewaan d) throws SQLException, StokTidakCukupException {
        String sql = "UPDATE perangkat SET stok_tersedia = stok_tersedia - ? WHERE id_perangkat = ? AND stok_tersedia >= ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, d.getJumlah());
            ps.setInt(2, d.getPerangkat().getId());
            ps.setInt(3, d.getJumlah());
            if (ps.executeUpdate() == 0) {
                throw new StokTidakCukupException(d.getPerangkat().getNama());
            }
        }
    }

    private void sisipDetail(Connection c, int idSewa, DetailPenyewaan d, int lamaHari) throws SQLException {
        String sql = "INSERT INTO detail_penyewaan (id_penyewaan, id_perangkat, jumlah, subtotal) VALUES (?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idSewa);
            ps.setInt(2, d.getPerangkat().getId());
            ps.setInt(3, d.getJumlah());
            ps.setDouble(4, d.hitungSubtotal(lamaHari));
            ps.executeUpdate();
        }
    }

    private void kembalikanStok(Connection c, Penyewaan p) throws SQLException {
        String sql = "UPDATE perangkat SET stok_tersedia = stok_tersedia + ? WHERE id_perangkat = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (DetailPenyewaan d : p.getDetail()) {
                ps.setInt(1, d.getJumlah());
                ps.setInt(2, d.getPerangkat().getId());
                ps.executeUpdate();
            }
        }
    }

    /** Hanya lama sewa yang dapat diubah, dan hanya selama status masih AKTIF. */
    @Override
    public void ubah(Penyewaan p) throws AkustikaException {
        cari(p.getId());
        String sql = "UPDATE penyewaan SET lama_hari=?, total_biaya=? WHERE id_penyewaan=? AND status='AKTIF'";
        int baris;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, p.getLamaHari());
            ps.setDouble(2, p.hitungTotal());
            ps.setInt(3, p.getId());
            baris = ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengubah data penyewaan.", e);
        }
        if (baris == 0) throw new ValidasiException("Penyewaan yang sudah selesai tidak dapat diubah.");
    }

    /**
     * Menandai penyewaan selesai dan mengembalikan stok perangkat.
     *
     * @param id ID penyewaan
     * @throws ValidasiException bila sudah selesai sebelumnya
     * @throws DataTidakDitemukanException bila ID tidak ada
     */
    public void selesaikan(int id) throws AkustikaException {
        Penyewaan p = cari(id);
        if (p.getStatus() == StatusSewa.SELESAI) {
            throw new ValidasiException("Penyewaan ini sudah ditandai selesai.");
        }
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement("UPDATE penyewaan SET status='SELESAI' WHERE id_penyewaan=?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
                kembalikanStok(c, p);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw new DatabaseException("Gagal menyelesaikan penyewaan. Tidak ada data yang berubah.", e);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyelesaikan penyewaan.", e);
        }
    }

    @Override
    public void hapus(int id) throws AkustikaException {
        Penyewaan p = cari(id);
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM penyewaan WHERE id_penyewaan=?")) {
                if (p.getStatus() == StatusSewa.AKTIF) kembalikanStok(c, p);
                ps.setInt(1, id);
                ps.executeUpdate();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw new DatabaseException("Gagal menghapus penyewaan. Tidak ada data yang berubah.", e);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus penyewaan.", e);
        }
    }

    @Override
    public Penyewaan cari(int id) throws AkustikaException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_DASAR + "WHERE s.id_penyewaan = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Penyewaan p = petakan(rs);
                    muatDetail(c, p);
                    return p;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membaca data penyewaan.", e);
        }
        throw new DataTidakDitemukanException("Penyewaan", id);
    }

    @Override
    public List<Penyewaan> semua() throws AkustikaException {
        List<Penyewaan> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_DASAR + "ORDER BY s.id_penyewaan DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.add(petakan(rs));
            for (Penyewaan p : hasil) muatDetail(c, p);
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membaca daftar penyewaan.", e);
        }
        return hasil;
    }
}
