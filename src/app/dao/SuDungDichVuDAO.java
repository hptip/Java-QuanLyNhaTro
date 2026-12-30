package app.dao;

import app.db.DBConnect;
import app.model.SuDungDichVu;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SuDungDichVuDAO {

    public List<SuDungDichVu> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT sd.*, dv.TenDichVu, sd.DonViTinhApDung AS DonViTinh FROM SuDungDichVu sd"
                + " JOIN DichVu dv ON dv.MaDichVu=sd.MaDichVu"
                + " WHERE CAST(sd.TenPhong AS CHAR) LIKE ? OR dv.TenDichVu LIKE ?"
                + " OR CAST(sd.NgaySuDung AS CHAR) LIKE ?"
                + " ORDER BY sd.NgaySuDung DESC, sd.MaSuDung DESC";
        List<SuDungDichVu> danhSachSuDung = new ArrayList<>();

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String tuKhoaTim = "%" + tuKhoa + "%";
            ps.setString(1, tuKhoaTim);
            ps.setString(2, tuKhoaTim);
            ps.setString(3, tuKhoaTim);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    SuDungDichVu suDung = new SuDungDichVu();
                    suDung.setMaSuDung(rs.getInt("MaSuDung"));
                    suDung.setTenPhong(rs.getInt("TenPhong"));
                    suDung.setMaDichVu(rs.getInt("MaDichVu"));
                    suDung.setTenDichVu(rs.getString("TenDichVu"));
                    suDung.setDonViTinh(rs.getString("DonViTinh"));
                    suDung.setNgaySuDung(rs.getDate("NgaySuDung").toLocalDate());
                    suDung.setSoLuong(rs.getBigDecimal("SoLuong"));
                    suDung.setDonGiaApDung(rs.getBigDecimal("DonGiaApDung"));
                    danhSachSuDung.add(suDung);
                }
            }
        }
        return danhSachSuDung;
    }

    public List<SuDungDichVu> layTatCa() throws SQLException {
        return timKiem("");
    }

    public boolean them(SuDungDichVu suDung) throws SQLException {
        String sqlGia = "SELECT DonGia, DonViTinh FROM DichVu"
                + " WHERE MaDichVu=? AND TrangThai='Đang phục vụ'";
        String sqlThem = "INSERT INTO SuDungDichVu"
                + " (TenPhong, MaDichVu, NgaySuDung, SoLuong, DonGiaApDung, DonViTinhApDung)"
                + " VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement psGia = conn.prepareStatement(sqlGia)) {
            psGia.setInt(1, suDung.getMaDichVu());
            BigDecimal donGia;
            String donViTinh;
            try (ResultSet rs = psGia.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Dịch vụ không tồn tại hoặc đã ngừng phục vụ.");
                }
                donGia = rs.getBigDecimal("DonGia");
                donViTinh = rs.getString("DonViTinh");
            }

            try (PreparedStatement psThem = conn.prepareStatement(sqlThem)) {
                psThem.setInt(1, suDung.getTenPhong());
                psThem.setInt(2, suDung.getMaDichVu());
                psThem.setDate(3, java.sql.Date.valueOf(suDung.getNgaySuDung()));
                psThem.setBigDecimal(4, suDung.getSoLuong());
                psThem.setBigDecimal(5, donGia);
                psThem.setString(6, donViTinh);
                return psThem.executeUpdate() > 0;
            }
        }
    }

    public boolean sua(SuDungDichVu suDung) throws SQLException {
        String sql = "UPDATE SuDungDichVu SET TenPhong=?, MaDichVu=?, NgaySuDung=?,"
                + " SoLuong=?, DonGiaApDung=?, DonViTinhApDung=? WHERE MaSuDung=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, suDung.getTenPhong());
            ps.setInt(2, suDung.getMaDichVu());
            ps.setDate(3, java.sql.Date.valueOf(suDung.getNgaySuDung()));
            ps.setBigDecimal(4, suDung.getSoLuong());
            ps.setBigDecimal(5, suDung.getDonGiaApDung());
            ps.setString(6, suDung.getDonViTinh());
            ps.setInt(7, suDung.getMaSuDung());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean xoa(int maSuDung) throws SQLException {
        String sql = "DELETE FROM SuDungDichVu WHERE MaSuDung=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maSuDung);
            return ps.executeUpdate() > 0;
        }
    }

}
