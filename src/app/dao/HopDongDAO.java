package app.dao;

import app.db.DBConnect;
import app.model.HopDong;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HopDongDAO {

    private HopDong docDong(ResultSet dongDuLieu) throws SQLException {
        HopDong hopDong = new HopDong();
        hopDong.setTenPhong(dongDuLieu.getInt("TenPhong"));
        hopDong.setCCCD(dongDuLieu.getString("CCCD"));
        hopDong.setNgayBatDau(dongDuLieu.getDate("NgayBatDau").toLocalDate());
        hopDong.setNgayKetThuc(dongDuLieu.getDate("NgayKetThuc").toLocalDate());
        hopDong.setTienDatCoc(dongDuLieu.getBigDecimal("TienDatCoc"));
        hopDong.setGiaThue(dongDuLieu.getBigDecimal("GiaThue"));
        hopDong.setTrangThai(dongDuLieu.getString("TrangThai"));
        return hopDong;
    }

    public List<HopDong> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT * FROM HopDong"
                + " WHERE CAST(TenPhong AS CHAR) LIKE ? OR CCCD LIKE ?"
                + " OR TrangThai LIKE ? ORDER BY NgayBatDau DESC";
        List<HopDong> danhSachHopDong = new ArrayList<>();

        try (Connection ketNoi = DBConnect.getConnection();
             Statement lenhCapNhat = ketNoi.createStatement()) {
            String capNhatTrangThai = "UPDATE HopDong"
                    + " SET TrangThai='Hết hiệu lực'"
                    + " WHERE TrangThai='Có hiệu lực'"
                    + " AND NgayKetThuc<CURRENT_DATE";
            lenhCapNhat.executeUpdate(capNhatTrangThai);

            try (PreparedStatement lenhSQL = ketNoi.prepareStatement(sql)) {
                String tuKhoaTim = "%" + tuKhoa + "%";
                lenhSQL.setString(1, tuKhoaTim);
                lenhSQL.setString(2, tuKhoaTim);
                lenhSQL.setString(3, tuKhoaTim);

                try (ResultSet dongDuLieu = lenhSQL.executeQuery()) {
                    while (dongDuLieu.next()) {
                        danhSachHopDong.add(docDong(dongDuLieu));
                    }
                }
            }
        }
        return danhSachHopDong;
    }

    public List<HopDong> layTatCa() throws SQLException {
        return timKiem("");
    }

    public boolean them(HopDong hopDong) throws SQLException {
        kiemTraChong(hopDong, false, 0, null, null);
        String sql = "INSERT INTO HopDong VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection ketNoi = DBConnect.getConnection();
             PreparedStatement lenhSQL = ketNoi.prepareStatement(sql)) {
            ghiDuLieu(lenhSQL, hopDong);
            return lenhSQL.executeUpdate() > 0;
        }
    }

    public boolean sua(HopDong hopDong, int phongCu, String cccdCu,
            LocalDate batDauCu) throws SQLException {
        kiemTraChong(hopDong, true, phongCu, cccdCu, batDauCu);
        String sql = "UPDATE HopDong SET TenPhong=?, CCCD=?, NgayBatDau=?,"
                + " NgayKetThuc=?, TienDatCoc=?, GiaThue=?, TrangThai=?"
                + " WHERE TenPhong=? AND CCCD=? AND NgayBatDau=?";
        try (Connection ketNoi = DBConnect.getConnection();
             PreparedStatement lenhSQL = ketNoi.prepareStatement(sql)) {
            ghiDuLieu(lenhSQL, hopDong);
            lenhSQL.setInt(8, phongCu);
            lenhSQL.setString(9, cccdCu);
            lenhSQL.setDate(10, java.sql.Date.valueOf(batDauCu));
            return lenhSQL.executeUpdate() > 0;
        }
    }

    private void ghiDuLieu(PreparedStatement lenhSQL, HopDong hopDong)
            throws SQLException {
        lenhSQL.setInt(1, hopDong.getTenPhong());
        lenhSQL.setString(2, hopDong.getCCCD());
        lenhSQL.setDate(3, java.sql.Date.valueOf(hopDong.getNgayBatDau()));
        lenhSQL.setDate(4, java.sql.Date.valueOf(hopDong.getNgayKetThuc()));
        lenhSQL.setBigDecimal(5, hopDong.getTienDatCoc());
        lenhSQL.setBigDecimal(6, hopDong.getGiaThue());
        lenhSQL.setString(7, hopDong.getTrangThai());
    }

    private void kiemTraChong(HopDong hopDong, boolean dangSua, int phongCu,
            String cccdCu, LocalDate batDauCu) throws SQLException {
        String sql = "SELECT COUNT(*) FROM HopDong"
                + " WHERE TenPhong=? AND CCCD=?"
                + " AND NgayBatDau<=? AND NgayKetThuc>=?";
        if (dangSua) {
            sql += " AND NOT (TenPhong=? AND CCCD=? AND NgayBatDau=?)";
        }

        try (Connection ketNoi = DBConnect.getConnection();
             PreparedStatement lenhSQL = ketNoi.prepareStatement(sql)) {
            lenhSQL.setInt(1, hopDong.getTenPhong());
            lenhSQL.setString(2, hopDong.getCCCD());
            lenhSQL.setDate(3, java.sql.Date.valueOf(hopDong.getNgayKetThuc()));
            lenhSQL.setDate(4, java.sql.Date.valueOf(hopDong.getNgayBatDau()));
            if (dangSua) {
                lenhSQL.setInt(5, phongCu);
                lenhSQL.setString(6, cccdCu);
                lenhSQL.setDate(7, java.sql.Date.valueOf(batDauCu));
            }

            try (ResultSet dongDuLieu = lenhSQL.executeQuery()) {
                dongDuLieu.next();
                if (dongDuLieu.getInt(1) > 0) {
                    throw new SQLException(
                            "Người thuê đã có hợp đồng chồng thời gian trong phòng này.");
                }
            }
        }
    }

    public boolean xoa(int soPhong, String cccd, LocalDate ngayBatDau)
            throws SQLException {
        String sql = "DELETE FROM HopDong"
                + " WHERE TenPhong=? AND CCCD=? AND NgayBatDau=?";
        try (Connection ketNoi = DBConnect.getConnection();
             PreparedStatement lenhSQL = ketNoi.prepareStatement(sql)) {
            lenhSQL.setInt(1, soPhong);
            lenhSQL.setString(2, cccd);
            lenhSQL.setDate(3, java.sql.Date.valueOf(ngayBatDau));
            return lenhSQL.executeUpdate() > 0;
        }
    }
}
