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

    private SuCo docDong(ResultSet dongDuLieu) throws SQLException {
        SuCo suCo = new SuCo();
        suCo.setMaSuCo(dongDuLieu.getInt("MaSuCo"));
        suCo.setTenPhong(dongDuLieu.getInt("TenPhong"));
        suCo.setLoaiSuCo(dongDuLieu.getString("LoaiSuCo"));
        suCo.setNgayGhiNhan(dongDuLieu.getDate("NgayGhiNhan").toLocalDate());
        suCo.setTrangThai(dongDuLieu.getString("TrangThai"));
        suCo.setMoTa(dongDuLieu.getString("MoTa"));
        return suCo;
    }

    public List<SuCo> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT * FROM SuCo"
                + " WHERE CAST(TenPhong AS CHAR) LIKE ?"
                + " OR LoaiSuCo LIKE ? OR TrangThai LIKE ?"
                + " ORDER BY NgayGhiNhan DESC";
        List<SuCo> danhSachSuCo = new ArrayList<>();

        try (Connection ketNoi = DBConnect.getConnection();
             PreparedStatement lenhSQL = ketNoi.prepareStatement(sql)) {
            String tuKhoaTim = "%" + tuKhoa + "%";
            lenhSQL.setString(1, tuKhoaTim);
            lenhSQL.setString(2, tuKhoaTim);
            lenhSQL.setString(3, tuKhoaTim);

            try (ResultSet dongDuLieu = lenhSQL.executeQuery()) {
                while (dongDuLieu.next()) {
                    danhSachSuCo.add(docDong(dongDuLieu));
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
        try (Connection ketNoi = DBConnect.getConnection();
             PreparedStatement lenhSQL = ketNoi.prepareStatement(sql)) {
            ghiDuLieu(lenhSQL, suCo);
            return lenhSQL.executeUpdate() > 0;
        }
    }

    public boolean sua(SuCo suCo) throws SQLException {
        String sql = "UPDATE SuCo SET TenPhong=?, LoaiSuCo=?, NgayGhiNhan=?,"
                + " TrangThai=?, MoTa=? WHERE MaSuCo=?";
        try (Connection ketNoi = DBConnect.getConnection();
             PreparedStatement lenhSQL = ketNoi.prepareStatement(sql)) {
            ghiDuLieu(lenhSQL, suCo);
            lenhSQL.setInt(6, suCo.getMaSuCo());
            return lenhSQL.executeUpdate() > 0;
        }
    }

    private void ghiDuLieu(PreparedStatement lenhSQL, SuCo suCo)
            throws SQLException {
        lenhSQL.setInt(1, suCo.getTenPhong());
        lenhSQL.setString(2, suCo.getLoaiSuCo());
        lenhSQL.setDate(3, java.sql.Date.valueOf(suCo.getNgayGhiNhan()));
        lenhSQL.setString(4, suCo.getTrangThai());
        lenhSQL.setString(5, suCo.getMoTa());
    }

    public boolean xoa(int maSuCo) throws SQLException {
        String sql = "DELETE FROM SuCo WHERE MaSuCo=?";
        try (Connection ketNoi = DBConnect.getConnection();
             PreparedStatement lenhSQL = ketNoi.prepareStatement(sql)) {
            lenhSQL.setInt(1, maSuCo);
            return lenhSQL.executeUpdate() > 0;
        }
    }
}
