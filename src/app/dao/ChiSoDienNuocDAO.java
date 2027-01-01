package app.dao;

import app.db.DBConnect;
import app.model.ChiSoDienNuoc;
import java.time.LocalDate;
import java.sql.Date;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ChiSoDienNuocDAO {

    private ChiSoDienNuoc docDong(ResultSet rs) throws SQLException {
        ChiSoDienNuoc duLieu = new ChiSoDienNuoc();
        duLieu.setMaChiSo(rs.getInt("MaChiSo"));
        duLieu.setTenPhong(rs.getInt("TenPhong"));
        duLieu.setKyGhi(rs.getDate("KyGhi").toLocalDate());
        duLieu.setChiSoDienCu(rs.getBigDecimal("ChiSoDienCu"));
        duLieu.setChiSoDienMoi(rs.getBigDecimal("ChiSoDienMoi"));
        duLieu.setChiSoNuocCu(rs.getBigDecimal("ChiSoNuocCu"));
        duLieu.setChiSoNuocMoi(rs.getBigDecimal("ChiSoNuocMoi"));
        duLieu.setGhiChu(rs.getString("GhiChu"));
        duLieu.setDonGiaDien(rs.getBigDecimal("DonGiaDien"));
        duLieu.setDonGiaNuoc(rs.getBigDecimal("DonGiaNuoc"));
        return duLieu;
    }

    public List<ChiSoDienNuoc> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT t.* FROM ChiSoDienNuoc t"
                + " WHERE CAST(t.TenPhong AS CHAR) LIKE ? OR DATE_FORMAT(t.KyGhi, '%m/%Y') LIKE ? OR t.GhiChu LIKE ?"
                + " ORDER BY t.KyGhi DESC";
        List<ChiSoDienNuoc> danhSach = new ArrayList<>();

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String tuKhoaTim = "%" + tuKhoa + "%";
            ps.setString(1, tuKhoaTim);
            ps.setString(2, tuKhoaTim);
            ps.setString(3, tuKhoaTim);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(docDong(rs));
                }
            }
        }
        return danhSach;
    }

    public ChiSoDienNuoc layTheoKy(int tenPhong, LocalDate kyGhi) throws SQLException {
        String sql = "SELECT * FROM ChiSoDienNuoc WHERE TenPhong=? AND KyGhi=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tenPhong);
            ps.setDate(2, Date.valueOf(kyGhi));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? docDong(rs) : null;
            }
        }
    }

    public boolean them(ChiSoDienNuoc duLieu) throws SQLException {
        String sql = "INSERT INTO ChiSoDienNuoc"
                + " (TenPhong, KyGhi, ChiSoDienCu, ChiSoDienMoi, ChiSoNuocCu, ChiSoNuocMoi, GhiChu, DonGiaDien, DonGiaNuoc)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ghiDuLieu(ps, duLieu);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean sua(ChiSoDienNuoc duLieu) throws SQLException {
        String sql = "UPDATE ChiSoDienNuoc SET TenPhong=?, KyGhi=?, ChiSoDienCu=?, ChiSoDienMoi=?, ChiSoNuocCu=?"
                + ", ChiSoNuocMoi=?, GhiChu=?, DonGiaDien=?, DonGiaNuoc=? WHERE MaChiSo=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ghiDuLieu(ps, duLieu);
            ps.setInt(10, duLieu.getMaChiSo());
            return ps.executeUpdate() > 0;
        }
    }

    private void ghiDuLieu(PreparedStatement ps, ChiSoDienNuoc duLieu) throws SQLException {
        ps.setInt(1, duLieu.getTenPhong());
        ps.setDate(2, Date.valueOf(duLieu.getKyGhi()));
        ps.setBigDecimal(3, duLieu.getChiSoDienCu());
        ps.setBigDecimal(4, duLieu.getChiSoDienMoi());
        ps.setBigDecimal(5, duLieu.getChiSoNuocCu());
        ps.setBigDecimal(6, duLieu.getChiSoNuocMoi());
        ps.setString(7, duLieu.getGhiChu());
        ps.setBigDecimal(8, duLieu.getDonGiaDien());
        ps.setBigDecimal(9, duLieu.getDonGiaNuoc());
    }

    public boolean xoa(int maChiSo) throws SQLException {
        String sql = "DELETE FROM ChiSoDienNuoc WHERE MaChiSo=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maChiSo);
            return ps.executeUpdate() > 0;
        }
    }
}
