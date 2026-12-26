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

    private HopDong docDong(ResultSet rs) throws SQLException {
        HopDong hopDong = new HopDong();
        hopDong.setTenPhong(rs.getInt("TenPhong"));
        hopDong.setCCCD(rs.getString("CCCD"));
        hopDong.setNgayBatDau(rs.getDate("NgayBatDau").toLocalDate());
        hopDong.setNgayKetThuc(rs.getDate("NgayKetThuc").toLocalDate());
        hopDong.setTienDatCoc(rs.getBigDecimal("TienDatCoc"));
        hopDong.setGiaThue(rs.getBigDecimal("GiaThue"));
        hopDong.setTrangThai(rs.getString("TrangThai"));
        return hopDong;
    }

    public List<HopDong> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT * FROM HopDong"
                + " WHERE CAST(TenPhong AS CHAR) LIKE ? OR CCCD LIKE ?"
                + " OR TrangThai LIKE ? ORDER BY NgayBatDau DESC";
        List<HopDong> danhSachHopDong = new ArrayList<>();

        try (Connection conn = DBConnect.getConnection();
             Statement stmt = conn.createStatement()) {
            String capNhatTrangThai = "UPDATE HopDong"
                    + " SET TrangThai='Hết hiệu lực'"
                    + " WHERE TrangThai='Có hiệu lực'"
                    + " AND NgayKetThuc<CURRENT_DATE";
            stmt.executeUpdate(capNhatTrangThai);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                String tuKhoaTim = "%" + tuKhoa + "%";
                ps.setString(1, tuKhoaTim);
                ps.setString(2, tuKhoaTim);
                ps.setString(3, tuKhoaTim);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        danhSachHopDong.add(docDong(rs));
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
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ghiDuLieu(ps, hopDong);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean sua(HopDong hopDong, int phongCu, String cccdCu,
            LocalDate batDauCu) throws SQLException {
        kiemTraChong(hopDong, true, phongCu, cccdCu, batDauCu);
        String sql = "UPDATE HopDong SET TenPhong=?, CCCD=?, NgayBatDau=?,"
                + " NgayKetThuc=?, TienDatCoc=?, GiaThue=?, TrangThai=?"
                + " WHERE TenPhong=? AND CCCD=? AND NgayBatDau=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ghiDuLieu(ps, hopDong);
            ps.setInt(8, phongCu);
            ps.setString(9, cccdCu);
            ps.setDate(10, java.sql.Date.valueOf(batDauCu));
            return ps.executeUpdate() > 0;
        }
    }

    private void ghiDuLieu(PreparedStatement ps, HopDong hopDong)
            throws SQLException {
        ps.setInt(1, hopDong.getTenPhong());
        ps.setString(2, hopDong.getCCCD());
        ps.setDate(3, java.sql.Date.valueOf(hopDong.getNgayBatDau()));
        ps.setDate(4, java.sql.Date.valueOf(hopDong.getNgayKetThuc()));
        ps.setBigDecimal(5, hopDong.getTienDatCoc());
        ps.setBigDecimal(6, hopDong.getGiaThue());
        ps.setString(7, hopDong.getTrangThai());
    }

    private void kiemTraChong(HopDong hopDong, boolean dangSua, int phongCu,
            String cccdCu, LocalDate batDauCu) throws SQLException {
        String sql = "SELECT COUNT(*) FROM HopDong"
                + " WHERE TenPhong=? AND CCCD=?"
                + " AND NgayBatDau<=? AND NgayKetThuc>=?";
        if (dangSua) {
            sql += " AND NOT (TenPhong=? AND CCCD=? AND NgayBatDau=?)";
        }

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, hopDong.getTenPhong());
            ps.setString(2, hopDong.getCCCD());
            ps.setDate(3, java.sql.Date.valueOf(hopDong.getNgayKetThuc()));
            ps.setDate(4, java.sql.Date.valueOf(hopDong.getNgayBatDau()));
            if (dangSua) {
                ps.setInt(5, phongCu);
                ps.setString(6, cccdCu);
                ps.setDate(7, java.sql.Date.valueOf(batDauCu));
            }

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                if (rs.getInt(1) > 0) {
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
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, soPhong);
            ps.setString(2, cccd);
            ps.setDate(3, java.sql.Date.valueOf(ngayBatDau));
            return ps.executeUpdate() > 0;
        }
    }
}
