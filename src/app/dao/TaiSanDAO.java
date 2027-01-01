package app.dao;

import app.db.DBConnect;
import app.model.TaiSan;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TaiSanDAO {

    private TaiSan docDong(ResultSet rs) throws SQLException {
        TaiSan duLieu = new TaiSan();
        duLieu.setMaTaiSan(rs.getInt("MaTaiSan"));
        duLieu.setTenTaiSan(rs.getString("TenTaiSan"));
        duLieu.setViTri(rs.getString("ViTri"));
        duLieu.setSoLuong(rs.getInt("SoLuong"));
        duLieu.setTinhTrang(rs.getString("TinhTrang"));
        duLieu.setGhiChu(rs.getString("GhiChu"));
        return duLieu;
    }

    public List<TaiSan> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT t.* FROM TaiSan t"
                + " WHERE t.TenTaiSan LIKE ? OR t.ViTri LIKE ? OR t.TinhTrang LIKE ? OR t.GhiChu LIKE ?"
                + " ORDER BY t.MaTaiSan DESC";
        List<TaiSan> danhSach = new ArrayList<>();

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

    public boolean them(TaiSan duLieu) throws SQLException {
        String sql = "INSERT INTO TaiSan"
                + " (TenTaiSan, ViTri, SoLuong, TinhTrang, GhiChu)"
                + " VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ghiDuLieu(ps, duLieu);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean sua(TaiSan duLieu) throws SQLException {
        String sql = "UPDATE TaiSan SET TenTaiSan=?, ViTri=?, SoLuong=?"
                + ", TinhTrang=?, GhiChu=? WHERE MaTaiSan=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ghiDuLieu(ps, duLieu);
            ps.setInt(6, duLieu.getMaTaiSan());
            return ps.executeUpdate() > 0;
        }
    }

    private void ghiDuLieu(PreparedStatement ps, TaiSan duLieu) throws SQLException {
        ps.setString(1, duLieu.getTenTaiSan());
        ps.setString(2, duLieu.getViTri());
        ps.setInt(3, duLieu.getSoLuong());
        ps.setString(4, duLieu.getTinhTrang());
        ps.setString(5, duLieu.getGhiChu());
    }

    public boolean xoa(int maTaiSan) throws SQLException {
        String sql = "DELETE FROM TaiSan WHERE MaTaiSan=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maTaiSan);
            return ps.executeUpdate() > 0;
        }
    }
}
