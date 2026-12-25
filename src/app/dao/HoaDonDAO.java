package app.dao;

import app.db.DBConnect;
import app.model.HoaDon;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HoaDonDAO {

    private HoaDon docDong(ResultSet dongDuLieu) throws SQLException {
        HoaDon hoaDon = new HoaDon();
        hoaDon.setKyGhi(dongDuLieu.getDate("KyGhi").toLocalDate());
        hoaDon.setTenPhong(dongDuLieu.getInt("TenPhong"));
        hoaDon.setTienPhong(dongDuLieu.getBigDecimal("TienPhong"));
        hoaDon.setTienDien(dongDuLieu.getBigDecimal("TienDien"));
        hoaDon.setTienNuoc(dongDuLieu.getBigDecimal("TienNuoc"));
        hoaDon.setTienDichVu(dongDuLieu.getBigDecimal("TienDichVu"));
        hoaDon.setTrangThai(dongDuLieu.getString("TrangThai"));
        return hoaDon;
    }

    public List<HoaDon> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT * FROM HoaDon"
                + " WHERE CAST(TenPhong AS CHAR) LIKE ?"
                + " OR CAST(KyGhi AS CHAR) LIKE ? ORDER BY KyGhi DESC, TenPhong";
        List<HoaDon> danhSachHoaDon = new ArrayList<>();

        try (Connection ketNoi = DBConnect.getConnection();
             PreparedStatement lenhSQL = ketNoi.prepareStatement(sql)) {
            String tuKhoaTim = "%" + tuKhoa + "%";
            lenhSQL.setString(1, tuKhoaTim);
            lenhSQL.setString(2, tuKhoaTim);

            try (ResultSet dongDuLieu = lenhSQL.executeQuery()) {
                while (dongDuLieu.next()) {
                    danhSachHoaDon.add(docDong(dongDuLieu));
                }
            }
        }
        return danhSachHoaDon;
    }

    public List<HoaDon> layTatCa() throws SQLException {
        return timKiem("");
    }

    public boolean them(HoaDon hoaDon) throws SQLException {
        String sql = "INSERT INTO HoaDon VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection ketNoi = DBConnect.getConnection();
             PreparedStatement lenhSQL = ketNoi.prepareStatement(sql)) {
            ghiDuLieu(lenhSQL, hoaDon);
            return lenhSQL.executeUpdate() > 0;
        }
    }

    public boolean sua(HoaDon hoaDon, LocalDate kyGhiBanDau, int soPhongBanDau)
            throws SQLException {
        String sql = "UPDATE HoaDon SET KyGhi=?, TenPhong=?, TienPhong=?,"
                + " TienDien=?, TienNuoc=?, TienDichVu=?, TrangThai=?"
                + " WHERE KyGhi=? AND TenPhong=?";
        try (Connection ketNoi = DBConnect.getConnection();
             PreparedStatement lenhSQL = ketNoi.prepareStatement(sql)) {
            ghiDuLieu(lenhSQL, hoaDon);
            lenhSQL.setDate(8, java.sql.Date.valueOf(kyGhiBanDau));
            lenhSQL.setInt(9, soPhongBanDau);
            return lenhSQL.executeUpdate() > 0;
        }
    }

    private void ghiDuLieu(PreparedStatement lenhSQL, HoaDon hoaDon)
            throws SQLException {
        lenhSQL.setDate(1, java.sql.Date.valueOf(hoaDon.getKyGhi()));
        lenhSQL.setInt(2, hoaDon.getTenPhong());
        lenhSQL.setBigDecimal(3, hoaDon.getTienPhong());
        lenhSQL.setBigDecimal(4, hoaDon.getTienDien());
        lenhSQL.setBigDecimal(5, hoaDon.getTienNuoc());
        lenhSQL.setBigDecimal(6, hoaDon.getTienDichVu());
        lenhSQL.setString(7, hoaDon.getTrangThai());
    }

    public boolean xoa(LocalDate kyGhi, int soPhong) throws SQLException {
        String sql = "DELETE FROM HoaDon WHERE KyGhi=? AND TenPhong=?";
        try (Connection ketNoi = DBConnect.getConnection();
             PreparedStatement lenhSQL = ketNoi.prepareStatement(sql)) {
            lenhSQL.setDate(1, java.sql.Date.valueOf(kyGhi));
            lenhSQL.setInt(2, soPhong);
            return lenhSQL.executeUpdate() > 0;
        }
    }
}
