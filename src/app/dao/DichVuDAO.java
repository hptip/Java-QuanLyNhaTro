package app.dao;

import app.db.DBConnect;
import app.model.DichVu;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DichVuDAO {

    public List<DichVu> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT * FROM DichVu"
                + " WHERE TenDichVu LIKE ? OR DonViTinh LIKE ? OR TrangThai LIKE ?"
                + " ORDER BY TenDichVu";
        List<DichVu> danhSachDichVu = new ArrayList<>();

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String tuKhoaTim = "%" + tuKhoa + "%";
            ps.setString(1, tuKhoaTim);
            ps.setString(2, tuKhoaTim);
            ps.setString(3, tuKhoaTim);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    danhSachDichVu.add(new DichVu(
                            rs.getInt("MaDichVu"),
                            rs.getString("TenDichVu"),
                            rs.getString("DonViTinh"),
                            rs.getBigDecimal("DonGia"),
                            rs.getString("TrangThai")));
                }
            }
        }
        return danhSachDichVu;
    }

    public List<DichVu> layTatCa() throws SQLException {
        return timKiem("");
    }

    public boolean them(DichVu dichVu) throws SQLException {
        String sql = "INSERT INTO DichVu (TenDichVu, DonViTinh, DonGia, TrangThai)"
                + " VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dichVu.getTenDichVu());
            ps.setString(2, dichVu.getDonViTinh());
            ps.setBigDecimal(3, dichVu.getDonGia());
            ps.setString(4, dichVu.getTrangThai());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean sua(DichVu dichVu) throws SQLException {
        String sql = "UPDATE DichVu SET TenDichVu=?, DonViTinh=?, DonGia=?, TrangThai=?"
                + " WHERE MaDichVu=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dichVu.getTenDichVu());
            ps.setString(2, dichVu.getDonViTinh());
            ps.setBigDecimal(3, dichVu.getDonGia());
            ps.setString(4, dichVu.getTrangThai());
            ps.setInt(5, dichVu.getMaDichVu());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean xoa(int maDichVu) throws SQLException {
        String sql = "DELETE FROM DichVu WHERE MaDichVu=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maDichVu);
            return ps.executeUpdate() > 0;
        }
    }
}
