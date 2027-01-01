package app.dao;

import app.db.DBConnect;
import app.model.LichXemTro;
import java.sql.Date;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LichXemTroDAO {

    private LichXemTro docDong(ResultSet rs) throws SQLException {
        LichXemTro duLieu = new LichXemTro();
        duLieu.setMaLichHen(rs.getInt("MaLichHen"));
        duLieu.setNgayHen(rs.getDate("NgayHen").toLocalDate());
        duLieu.setTenNguoiHen(rs.getString("TenNguoiHen"));
        duLieu.setSoDienThoai(rs.getString("SoDienThoai"));
        duLieu.setMoTaYeuCau(rs.getString("MoTaYeuCau"));
        return duLieu;
    }

    public List<LichXemTro> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT t.* FROM LichXemTro t"
                + " WHERE DATE_FORMAT(t.NgayHen, '%d/%m/%Y') LIKE ? OR t.TenNguoiHen LIKE ? OR t.SoDienThoai LIKE ? OR t.MoTaYeuCau LIKE ?"
                + " ORDER BY t.NgayHen DESC";
        List<LichXemTro> danhSach = new ArrayList<>();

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

    public boolean them(LichXemTro duLieu) throws SQLException {
        String sql = "INSERT INTO LichXemTro"
                + " (NgayHen, TenNguoiHen, SoDienThoai, MoTaYeuCau)"
                + " VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ghiDuLieu(ps, duLieu);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean sua(LichXemTro duLieu) throws SQLException {
        String sql = "UPDATE LichXemTro SET NgayHen=?, TenNguoiHen=?"
                + ", SoDienThoai=?, MoTaYeuCau=? WHERE MaLichHen=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ghiDuLieu(ps, duLieu);
            ps.setInt(5, duLieu.getMaLichHen());
            return ps.executeUpdate() > 0;
        }
    }

    private void ghiDuLieu(PreparedStatement ps, LichXemTro duLieu) throws SQLException {
        ps.setDate(1, Date.valueOf(duLieu.getNgayHen()));
        ps.setString(2, duLieu.getTenNguoiHen());
        ps.setString(3, duLieu.getSoDienThoai());
        ps.setString(4, duLieu.getMoTaYeuCau());
    }

    public boolean xoa(int maLichHen) throws SQLException {
        String sql = "DELETE FROM LichXemTro WHERE MaLichHen=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maLichHen);
            return ps.executeUpdate() > 0;
        }
    }
}
