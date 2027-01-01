package app.dao;

import app.db.DBConnect;
import app.model.ViPhamNoiQuy;
import java.sql.Date;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ViPhamNoiQuyDAO {

    private ViPhamNoiQuy docDong(ResultSet rs) throws SQLException {
        ViPhamNoiQuy duLieu = new ViPhamNoiQuy();
        duLieu.setMaViPham(rs.getInt("MaViPham"));
        duLieu.setCCCD(rs.getString("CCCD"));
        duLieu.setMaNoiQuy(rs.getInt("MaNoiQuy"));
        duLieu.setNgayViPham(rs.getDate("NgayViPham").toLocalDate());
        duLieu.setMoTa(rs.getString("MoTa"));
        return duLieu;
    }

    public List<ViPhamNoiQuy> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT t.* FROM ViPhamNoiQuy t JOIN NguoiThue n ON n.CCCD=t.CCCD JOIN NoiQuy q ON q.MaNoiQuy=t.MaNoiQuy"
                + " WHERE t.CCCD LIKE ? OR n.HoTen LIKE ? OR q.TenNoiQuy LIKE ? OR t.MoTa LIKE ?"
                + " ORDER BY t.NgayViPham DESC";
        List<ViPhamNoiQuy> danhSach = new ArrayList<>();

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

    public boolean them(ViPhamNoiQuy duLieu) throws SQLException {
        String sql = "INSERT INTO ViPhamNoiQuy"
                + " (CCCD, MaNoiQuy, NgayViPham, MoTa)"
                + " VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ghiDuLieu(ps, duLieu);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean sua(ViPhamNoiQuy duLieu) throws SQLException {
        String sql = "UPDATE ViPhamNoiQuy SET CCCD=?, MaNoiQuy=?"
                + ", NgayViPham=?, MoTa=? WHERE MaViPham=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ghiDuLieu(ps, duLieu);
            ps.setInt(5, duLieu.getMaViPham());
            return ps.executeUpdate() > 0;
        }
    }

    private void ghiDuLieu(PreparedStatement ps, ViPhamNoiQuy duLieu) throws SQLException {
        ps.setString(1, duLieu.getCCCD());
        ps.setInt(2, duLieu.getMaNoiQuy());
        ps.setDate(3, Date.valueOf(duLieu.getNgayViPham()));
        ps.setString(4, duLieu.getMoTa());
    }

    public boolean xoa(int maViPham) throws SQLException {
        String sql = "DELETE FROM ViPhamNoiQuy WHERE MaViPham=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maViPham);
            return ps.executeUpdate() > 0;
        }
    }
}
