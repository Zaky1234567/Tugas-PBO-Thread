import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdukDAO {

    public void insertProduk(Produk produk) throws SQLException {
        String sql = "INSERT INTO produk (kode_produk, nama_produk, stok, harga) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            stmt = conn.prepareStatement(sql);
            stmt.setString(1, produk.getKodeProduk());
            stmt.setString(2, produk.getNamaProduk());
            stmt.setInt(3, produk.getStok());
            stmt.setInt(4, produk.getHarga());

            stmt.executeUpdate();
            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (stmt != null) stmt.close();
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public List<Produk> getAllProduk() throws SQLException {
        List<Produk> daftarProduk = new ArrayList<>();
        String sql = "SELECT * FROM produk ORDER BY id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Produk p = new Produk(
                    rs.getInt("id"),
                    rs.getString("kode_produk"),
                    rs.getString("nama_produk"),
                    rs.getInt("stok"),
                    rs.getInt("harga")
                );
                daftarProduk.add(p);
            }
        }
        return daftarProduk;
    }

    public void updateStok(int id, int stokBaru) throws SQLException {
        String sql = "UPDATE produk SET stok = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, stokBaru);
            stmt.setInt(2, id);

            stmt.executeUpdate();
            conn.commit();
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (stmt != null) stmt.close();
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public void deleteProduk(int id) throws SQLException {
        String sql = "DELETE FROM produk WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);

            stmt.executeUpdate();
            conn.commit();
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (stmt != null) stmt.close();
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }
}