package app.dao;

import app.db.DBConnect;
import app.model.NhaCungCap;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NhaCungCapDAO {

    private NhaCungCap docDong(ResultSet rs) throws SQLException {
        NhaCungCap duLieu = new NhaCungCap();
        duLieu.setMaNhaCungCap(rs.getInt("MaNhaCungCap"));
        duLieu.setTenNhaCungCap(rs.getString("TenNhaCungCap"));
        duLieu.setLoaiDichVu(rs.getString("LoaiDichVu"));
        duLieu.setSoDienThoai(rs.getString("SoDienThoai"));
        duLieu.setDiaChi(rs.getString("DiaChi"));
        duLieu.setTrangThai(rs.getString("TrangThai"));
        duLieu.setGhiChu(rs.getString("GhiChu"));
        return duLieu;
    }

    public List<NhaCungCap> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT t.* FROM NhaCungCap t"
                + " WHERE t.TenNhaCungCap LIKE ? OR t.LoaiDichVu LIKE ? OR t.SoDienThoai LIKE ? OR t.TrangThai LIKE ?"
                + " ORDER BY t.MaNhaCungCap DESC";
        List<NhaCungCap> danhSach = new ArrayList<>();

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String tuKhoaTim = "%" + tuKhoa + "%";
            ps.setString(1, tuKhoaTim);
            ps.setString(2, tuKhoaTim);
            ps.setString(3, tuKhoaTim);
            ps.setString(4, tuKhoaTim);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(docDong(rs));
                }
            }
        }
        return danhSach;
    }

    public List<NhaCungCap> layTatCa() throws SQLException {
        return timKiem("");
    }

    public boolean them(NhaCungCap duLieu) throws SQLException {
        String sql = "INSERT INTO NhaCungCap"
                + " (TenNhaCungCap, LoaiDichVu, SoDienThoai, DiaChi, TrangThai, GhiChu)"
                + " VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ghiDuLieu(ps, duLieu);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean sua(NhaCungCap duLieu) throws SQLException {
        String sql = "UPDATE NhaCungCap SET TenNhaCungCap=?, LoaiDichVu=?, SoDienThoai=?"
                + ", DiaChi=?, TrangThai=?, GhiChu=? WHERE MaNhaCungCap=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ghiDuLieu(ps, duLieu);
            ps.setInt(7, duLieu.getMaNhaCungCap());
            return ps.executeUpdate() > 0;
        }
    }

    private void ghiDuLieu(PreparedStatement ps, NhaCungCap duLieu) throws SQLException {
        ps.setString(1, duLieu.getTenNhaCungCap());
        ps.setString(2, duLieu.getLoaiDichVu());
        ps.setString(3, duLieu.getSoDienThoai());
        ps.setString(4, duLieu.getDiaChi());
        ps.setString(5, duLieu.getTrangThai());
        ps.setString(6, duLieu.getGhiChu());
    }

    public boolean xoa(int maNhaCungCap) throws SQLException {
        String sql = "DELETE FROM NhaCungCap WHERE MaNhaCungCap=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maNhaCungCap);
            return ps.executeUpdate() > 0;
        }
    }
}
