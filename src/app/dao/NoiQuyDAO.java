package app.dao;

import app.db.DBConnect;
import app.model.NoiQuy;
import java.sql.Date;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NoiQuyDAO {

    private NoiQuy docDong(ResultSet rs) throws SQLException {
        NoiQuy duLieu = new NoiQuy();
        duLieu.setMaNoiQuy(rs.getInt("MaNoiQuy"));
        duLieu.setTenNoiQuy(rs.getString("TenNoiQuy"));
        duLieu.setNoiDung(rs.getString("NoiDung"));
        duLieu.setNgayBanHanh(rs.getDate("NgayBanHanh").toLocalDate());
        duLieu.setTrangThai(rs.getString("TrangThai"));
        return duLieu;
    }

    public List<NoiQuy> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT t.* FROM NoiQuy t"
                + " WHERE t.TenNoiQuy LIKE ? OR t.NoiDung LIKE ? OR DATE_FORMAT(t.NgayBanHanh, '%d/%m/%Y') LIKE ? OR t.TrangThai LIKE ?"
                + " ORDER BY t.NgayBanHanh DESC";
        List<NoiQuy> danhSach = new ArrayList<>();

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

    public List<NoiQuy> layTatCa() throws SQLException {
        return timKiem("");
    }

    public boolean them(NoiQuy duLieu) throws SQLException {
        String sql = "INSERT INTO NoiQuy"
                + " (TenNoiQuy, NoiDung, NgayBanHanh, TrangThai)"
                + " VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ghiDuLieu(ps, duLieu);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean sua(NoiQuy duLieu) throws SQLException {
        String sql = "UPDATE NoiQuy SET TenNoiQuy=?, NoiDung=?"
                + ", NgayBanHanh=?, TrangThai=? WHERE MaNoiQuy=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ghiDuLieu(ps, duLieu);
            ps.setInt(5, duLieu.getMaNoiQuy());
            return ps.executeUpdate() > 0;
        }
    }

    private void ghiDuLieu(PreparedStatement ps, NoiQuy duLieu) throws SQLException {
        ps.setString(1, duLieu.getTenNoiQuy());
        ps.setString(2, duLieu.getNoiDung());
        ps.setDate(3, Date.valueOf(duLieu.getNgayBanHanh()));
        ps.setString(4, duLieu.getTrangThai());
    }

    public boolean xoa(int maNoiQuy) throws SQLException {
        String sql = "DELETE FROM NoiQuy WHERE MaNoiQuy=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maNoiQuy);
            return ps.executeUpdate() > 0;
        }
    }
}
