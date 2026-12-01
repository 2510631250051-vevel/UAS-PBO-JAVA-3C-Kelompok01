package LAUNDRY;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class LaundryDAO {

    // 1. Validasi Login ke Database
    public boolean cekLogin(String username, String password) {
        String sql = "SELECT * FROM tb_users WHERE username = ? AND password = ?";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 2. Generate ID Otomatis berurutan
    public String generateNextId() {
        String sql = "SELECT id_transaksi FROM tb_transaksi";
        int maxNum = 0;
        try (Connection conn = KoneksiDB.getKoneksi();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String id = rs.getString("id_transaksi");
                if (id != null && id.startsWith("L00")) {
                    try {
                        int num = Integer.parseInt(id.substring(1));
                        if (num > maxNum) maxNum = num;
                    } catch (NumberFormatException ignored) {}
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "L00" + (maxNum + 1);
    }

    // 3. Simpan Pesanan Baru (CREATE) termasuk Status Pembayaran
    public boolean insertData(LayananLaundry item) {
        String sql = "INSERT INTO tb_transaksi (id_transaksi, nama_pelanggan, tipe_layanan, jenis_item, " +
                     "rincian_pesanan, status_pengerjaan, status_pembayaran, total_biaya, waktu_masuk, estimasi_selesai) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, item.getIdTransaksi());
            ps.setString(2, item.getNamaPelanggan());
            ps.setString(3, item.getTipeLayanan());
            ps.setString(4, item.getJenisItem());
            ps.setString(5, item.getRincianPesanan());
            ps.setString(6, item.getStatusPengerjaan());
            ps.setString(7, item.getStatusPembayaran());
            ps.setDouble(8, item.hitungTotalHarga());
            ps.setTimestamp(9, Timestamp.valueOf(item.getWaktuMasuk()));
            ps.setTimestamp(10, Timestamp.valueOf(item.getEstimasiSelesai()));

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 4. Ambil Data Pesanan Aktif atau Riwayat Selesai (Khusus Selesai yang sudah Lunas)
    public List<LayananLaundry> getTransaksiByKategori(boolean hanyaSelesai, String keyword) {
        List<LayananLaundry> list = new ArrayList<>();
        String sql;
        if (hanyaSelesai) {
            sql = "SELECT * FROM tb_transaksi WHERE status_pengerjaan = 'Selesai' AND status_pembayaran = 'Lunas' " +
                  "AND (id_transaksi LIKE ? OR nama_pelanggan LIKE ?) ORDER BY waktu_masuk DESC";
        } else {
            sql = "SELECT * FROM tb_transaksi WHERE status_pengerjaan != 'Selesai' " +
                  "AND (id_transaksi LIKE ? OR nama_pelanggan LIKE ?) ORDER BY waktu_masuk DESC";
        }

        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String cari = "%" + keyword + "%";
            ps.setString(1, cari);
            ps.setString(2, cari);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToObjek(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Ambil 1 Objek Pesanan berdasarkan ID (untuk cetak struk)
    public LayananLaundry getTransaksiById(String id) {
        String sql = "SELECT * FROM tb_transaksi WHERE id_transaksi = ?";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToObjek(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // 5. Update Status Pengerjaan
    public boolean updateStatus(String id, String statusBaru) {
        String sql = "UPDATE tb_transaksi SET status_pengerjaan = ? WHERE id_transaksi = ?";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusBaru);
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 6. Update Status Pembayaran (Lunas / Belum Lunas)
    public boolean updateStatusPembayaran(String id, String statusBayarBaru) {
        String sql = "UPDATE tb_transaksi SET status_pembayaran = ? WHERE id_transaksi = ?";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusBayarBaru);
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 7. Hapus Data Pesanan
    public boolean deleteData(String id) {
        String sql = "DELETE FROM tb_transaksi WHERE id_transaksi = ?";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 8. Ringkasan & Laporan Mingguan
    public List<Object[]> getLaporanMingguan() {
        List<Object[]> laporan = new ArrayList<>();
        String sql = "SELECT YEAR(waktu_masuk) AS tahun, WEEK(waktu_masuk, 1) AS minggu_ke, " +
                     "MIN(DATE(waktu_masuk)) AS tgl_awal, MAX(DATE(waktu_masuk)) AS tgl_akhir, " +
                     "COUNT(*) AS jumlah_pesanan, SUM(total_biaya) AS total_pendapatan " +
                     "FROM tb_transaksi GROUP BY YEAR(waktu_masuk), WEEK(waktu_masuk, 1) " +
                     "ORDER BY tahun DESC, minggu_ke DESC";

        try (Connection conn = KoneksiDB.getKoneksi();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String periode = "Minggu ke-" + rs.getInt("minggu_ke") + " (" + rs.getInt("tahun") + ")";
                String rentang = rs.getString("tgl_awal") + " s/d " + rs.getString("tgl_akhir");
                int jumlah = rs.getInt("jumlah_pesanan");
                double pendapatan = rs.getDouble("total_pendapatan");

                laporan.add(new Object[]{
                    periode, rentang, jumlah + " Pesanan", "Rp " + String.format("%,.0f", pendapatan)
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return laporan;
    }

    public double getTotalPendapatanKeseluruhan() {
        String sql = "SELECT COALESCE(SUM(total_biaya), 0) AS grand_total FROM tb_transaksi";
        try (Connection conn = KoneksiDB.getKoneksi();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble("grand_total");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private LayananLaundry mapResultSetToObjek(ResultSet rs) throws SQLException {
        String id = rs.getString("id_transaksi");
        String nama = rs.getString("nama_pelanggan");
        String tipe = rs.getString("tipe_layanan");
        String item = rs.getString("jenis_item");
        String rincian = rs.getString("rincian_pesanan");
        String status = rs.getString("status_pengerjaan");
        String statusBayar = rs.getString("status_pembayaran");
        LocalDateTime masuk = rs.getTimestamp("waktu_masuk").toLocalDateTime();
        LocalDateTime selesai = rs.getTimestamp("estimasi_selesai").toLocalDateTime();

        if (tipe.equalsIgnoreCase("Kiloan")) {
            double kg = Double.parseDouble(rincian.replace(" kg", "").trim());
            return new LaundryKiloan(id, nama, item, status, statusBayar, masuk, selesai, kg);
        } else if (tipe.equalsIgnoreCase("Satuan")) {
            int pcs = Integer.parseInt(rincian.replace(" pcs", "").trim());
            return new LaundrySatuan(id, nama, item, status, statusBayar, masuk, selesai, pcs);
        } else {
            String[] parts = rincian.split("&");
            int pcs = Integer.parseInt(parts[0].replace("pcs", "").trim());
            double kg = Double.parseDouble(parts[1].replace("kg", "").trim());
            return new LaundryCampuran(id, nama, item, status, statusBayar, masuk, selesai, pcs, kg);
        }
    }
}