package app.dao;

import app.db.DBConnect;
import app.model.NguoiThue;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NguoiThueDAO {

    private NguoiThue docDong(ResultSet rs) throws SQLException {
        return new NguoiThue(
                rs.getString("CCCD"),
                rs.getString("HoTen"),
                rs.getString("SoDienThoai"),
                rs.getString("GioiTinh"),
                rs.getDate("NgaySinh").toLocalDate());
    }

    public List<NguoiThue> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT * FROM NguoiThue"
                + " WHERE CCCD LIKE ? OR HoTen LIKE ? OR SoDienThoai LIKE ?"
                + " ORDER BY HoTen";
        List<NguoiThue> danhSachNguoiThue = new ArrayList<>();

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String tuKhoaTim = "%" + tuKhoa + "%";
            ps.setString(1, tuKhoaTim);
            ps.setString(2, tuKhoaTim);
            ps.setString(3, tuKhoaTim);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    danhSachNguoiThue.add(docDong(rs));
                }
            }
        }
        return danhSachNguoiThue;
    }

    public List<NguoiThue> layTatCa() throws SQLException {
        return timKiem("");
    }

    public boolean them(NguoiThue nguoiThue) throws SQLException {
        String sql = "INSERT INTO NguoiThue VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ghiDuLieu(ps, nguoiThue);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean sua(NguoiThue nguoiThue, String cccdBanDau) throws SQLException {
        String sql = "UPDATE NguoiThue SET CCCD=?, HoTen=?, SoDienThoai=?,"
                + " GioiTinh=?, NgaySinh=? WHERE CCCD=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ghiDuLieu(ps, nguoiThue);
            ps.setString(6, cccdBanDau);
            return ps.executeUpdate() > 0;
        }
    }

    private void ghiDuLieu(PreparedStatement ps, NguoiThue nguoiThue)
            throws SQLException {
        ps.setString(1, nguoiThue.getCCCD());
        ps.setString(2, nguoiThue.getHoTen());
        ps.setString(3, nguoiThue.getSoDienThoai());
        ps.setString(4, nguoiThue.getGioiTinh());
        ps.setDate(5, java.sql.Date.valueOf(nguoiThue.getNgaySinh()));
    }

    public boolean xoa(String cccd) throws SQLException {
        String sql = "DELETE FROM NguoiThue WHERE CCCD=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cccd);
            return ps.executeUpdate() > 0;
        }
    }
}
