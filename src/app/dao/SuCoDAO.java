package app.dao;

import app.db.DBConnect;
import app.model.SuCo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SuCoDAO {

    private SuCo docDong(ResultSet rs) throws SQLException {
        SuCo suCo = new SuCo();
        suCo.setMaSuCo(rs.getInt("MaSuCo"));
        suCo.setTenPhong(rs.getInt("TenPhong"));
        suCo.setLoaiSuCo(rs.getString("LoaiSuCo"));
        suCo.setNgayGhiNhan(rs.getDate("NgayGhiNhan").toLocalDate());
        suCo.setTrangThai(rs.getString("TrangThai"));
        suCo.setMoTa(rs.getString("MoTa"));
        return suCo;
    }

    public List<SuCo> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT * FROM SuCo"
                + " WHERE CAST(TenPhong AS CHAR) LIKE ?"
                + " OR LoaiSuCo LIKE ? OR TrangThai LIKE ?"
                + " ORDER BY NgayGhiNhan DESC";
        List<SuCo> danhSachSuCo = new ArrayList<>();

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String tuKhoaTim = "%" + tuKhoa + "%";
            ps.setString(1, tuKhoaTim);
            ps.setString(2, tuKhoaTim);
            ps.setString(3, tuKhoaTim);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    danhSachSuCo.add(docDong(rs));
                }
            }
        }
        return danhSachSuCo;
    }

    public List<SuCo> layTatCa() throws SQLException {
        return timKiem("");
    }

    public boolean them(SuCo suCo) throws SQLException {
        String sql = "INSERT INTO SuCo"
                + " (TenPhong, LoaiSuCo, NgayGhiNhan, TrangThai, MoTa)"
                + " VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ghiDuLieu(ps, suCo);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean sua(SuCo suCo) throws SQLException {
        String sql = "UPDATE SuCo SET TenPhong=?, LoaiSuCo=?, NgayGhiNhan=?,"
                + " TrangThai=?, MoTa=? WHERE MaSuCo=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ghiDuLieu(ps, suCo);
            ps.setInt(6, suCo.getMaSuCo());
            return ps.executeUpdate() > 0;
        }
    }

    private void ghiDuLieu(PreparedStatement ps, SuCo suCo)
            throws SQLException {
        ps.setInt(1, suCo.getTenPhong());
        ps.setString(2, suCo.getLoaiSuCo());
        ps.setDate(3, java.sql.Date.valueOf(suCo.getNgayGhiNhan()));
        ps.setString(4, suCo.getTrangThai());
        ps.setString(5, suCo.getMoTa());
    }

    public boolean xoa(int maSuCo) throws SQLException {
        String sql = "DELETE FROM SuCo WHERE MaSuCo=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maSuCo);
            return ps.executeUpdate() > 0;
        }
    }
}
