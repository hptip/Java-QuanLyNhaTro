package app.dao;

import app.db.DBConnect;
import app.model.Xe;
import java.sql.Date;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class XeDAO {

    private Xe docDong(ResultSet rs) throws SQLException {
        Xe duLieu = new Xe();
        duLieu.setMaXe(rs.getInt("MaXe"));
        duLieu.setCCCD(rs.getString("CCCD"));
        duLieu.setBienSo(rs.getString("BienSo"));
        duLieu.setLoaiXe(rs.getString("LoaiXe"));
        duLieu.setNgayDangKy(rs.getDate("NgayDangKy").toLocalDate());
        duLieu.setGhiChu(rs.getString("GhiChu"));
        return duLieu;
    }

    public List<Xe> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT t.* FROM Xe t JOIN NguoiThue n ON n.CCCD=t.CCCD"
                + " WHERE t.BienSo LIKE ? OR t.LoaiXe LIKE ? OR t.CCCD LIKE ? OR n.HoTen LIKE ?"
                + " ORDER BY t.NgayDangKy DESC";
        List<Xe> danhSach = new ArrayList<>();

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

    public boolean them(Xe duLieu) throws SQLException {
        String sql = "INSERT INTO Xe"
                + " (CCCD, BienSo, LoaiXe, NgayDangKy, GhiChu)"
                + " VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ghiDuLieu(ps, duLieu);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean sua(Xe duLieu) throws SQLException {
        String sql = "UPDATE Xe SET CCCD=?, BienSo=?, LoaiXe=?"
                + ", NgayDangKy=?, GhiChu=? WHERE MaXe=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ghiDuLieu(ps, duLieu);
            ps.setInt(6, duLieu.getMaXe());
            return ps.executeUpdate() > 0;
        }
    }

    private void ghiDuLieu(PreparedStatement ps, Xe duLieu) throws SQLException {
        ps.setString(1, duLieu.getCCCD());
        ps.setString(2, duLieu.getBienSo());
        ps.setString(3, duLieu.getLoaiXe());
        ps.setDate(4, Date.valueOf(duLieu.getNgayDangKy()));
        ps.setString(5, duLieu.getGhiChu());
    }

    public boolean xoa(int maXe) throws SQLException {
        String sql = "DELETE FROM Xe WHERE MaXe=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maXe);
            return ps.executeUpdate() > 0;
        }
    }
}
