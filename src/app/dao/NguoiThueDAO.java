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

    private NguoiThue docDong(ResultSet dongDuLieu) throws SQLException {
        return new NguoiThue(
                dongDuLieu.getString("CCCD"),
                dongDuLieu.getString("HoTen"),
                dongDuLieu.getString("SoDienThoai"),
                dongDuLieu.getString("GioiTinh"),
                dongDuLieu.getDate("NgaySinh").toLocalDate());
    }

    public List<NguoiThue> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT * FROM NguoiThue"
                + " WHERE CCCD LIKE ? OR HoTen LIKE ? OR SoDienThoai LIKE ?"
                + " ORDER BY HoTen";
        List<NguoiThue> danhSachNguoiThue = new ArrayList<>();

        try (Connection ketNoi = DBConnect.getConnection();
             PreparedStatement lenhSQL = ketNoi.prepareStatement(sql)) {
            String tuKhoaTim = "%" + tuKhoa + "%";
            lenhSQL.setString(1, tuKhoaTim);
            lenhSQL.setString(2, tuKhoaTim);
            lenhSQL.setString(3, tuKhoaTim);

            try (ResultSet dongDuLieu = lenhSQL.executeQuery()) {
                while (dongDuLieu.next()) {
                    danhSachNguoiThue.add(docDong(dongDuLieu));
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
        try (Connection ketNoi = DBConnect.getConnection();
             PreparedStatement lenhSQL = ketNoi.prepareStatement(sql)) {
            ghiDuLieu(lenhSQL, nguoiThue);
            return lenhSQL.executeUpdate() > 0;
        }
    }

    public boolean sua(NguoiThue nguoiThue, String cccdBanDau) throws SQLException {
        String sql = "UPDATE NguoiThue SET CCCD=?, HoTen=?, SoDienThoai=?,"
                + " GioiTinh=?, NgaySinh=? WHERE CCCD=?";
        try (Connection ketNoi = DBConnect.getConnection();
             PreparedStatement lenhSQL = ketNoi.prepareStatement(sql)) {
            ghiDuLieu(lenhSQL, nguoiThue);
            lenhSQL.setString(6, cccdBanDau);
            return lenhSQL.executeUpdate() > 0;
        }
    }

    private void ghiDuLieu(PreparedStatement lenhSQL, NguoiThue nguoiThue)
            throws SQLException {
        lenhSQL.setString(1, nguoiThue.getCCCD());
        lenhSQL.setString(2, nguoiThue.getHoTen());
        lenhSQL.setString(3, nguoiThue.getSoDienThoai());
        lenhSQL.setString(4, nguoiThue.getGioiTinh());
        lenhSQL.setDate(5, java.sql.Date.valueOf(nguoiThue.getNgaySinh()));
    }

    public boolean xoa(String cccd) throws SQLException {
        String sql = "DELETE FROM NguoiThue WHERE CCCD=?";
        try (Connection ketNoi = DBConnect.getConnection();
             PreparedStatement lenhSQL = ketNoi.prepareStatement(sql)) {
            lenhSQL.setString(1, cccd);
            return lenhSQL.executeUpdate() > 0;
        }
    }
}
