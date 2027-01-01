package app.dao;

import app.db.DBConnect;
import app.model.DonGiaDienNuoc;
import java.time.LocalDate;
import java.sql.Date;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DonGiaDienNuocDAO {

    private DonGiaDienNuoc docDong(ResultSet rs) throws SQLException {
        DonGiaDienNuoc duLieu = new DonGiaDienNuoc();
        duLieu.setMaDonGia(rs.getInt("MaDonGia"));
        duLieu.setKyGhi(rs.getDate("KyGhi").toLocalDate());
        duLieu.setDonGiaDien(rs.getBigDecimal("DonGiaDien"));
        duLieu.setDonGiaNuoc(rs.getBigDecimal("DonGiaNuoc"));
        return duLieu;
    }

    public List<DonGiaDienNuoc> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT t.* FROM DonGiaDienNuoc t"
                + " WHERE DATE_FORMAT(t.KyGhi, '%m/%Y') LIKE ?"
                + " ORDER BY t.KyGhi DESC";
        List<DonGiaDienNuoc> danhSach = new ArrayList<>();

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String tuKhoaTim = "%" + tuKhoa + "%";
            ps.setString(1, tuKhoaTim);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(docDong(rs));
                }
            }
        }
        return danhSach;
    }

    public DonGiaDienNuoc layTheoKy(LocalDate kyGhi) throws SQLException {
        String sql = "SELECT * FROM DonGiaDienNuoc WHERE KyGhi=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(kyGhi));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? docDong(rs) : null;
            }
        }
    }

    public boolean them(DonGiaDienNuoc duLieu) throws SQLException {
        String sql = "INSERT INTO DonGiaDienNuoc"
                + " (KyGhi, DonGiaDien, DonGiaNuoc)"
                + " VALUES (?, ?, ?)";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ghiDuLieu(ps, duLieu);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean sua(DonGiaDienNuoc duLieu) throws SQLException {
        String sql = "UPDATE DonGiaDienNuoc SET KyGhi=?, DonGiaDien=?"
                + ", DonGiaNuoc=? WHERE MaDonGia=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ghiDuLieu(ps, duLieu);
            ps.setInt(4, duLieu.getMaDonGia());
            return ps.executeUpdate() > 0;
        }
    }

    private void ghiDuLieu(PreparedStatement ps, DonGiaDienNuoc duLieu) throws SQLException {
        ps.setDate(1, Date.valueOf(duLieu.getKyGhi()));
        ps.setBigDecimal(2, duLieu.getDonGiaDien());
        ps.setBigDecimal(3, duLieu.getDonGiaNuoc());
    }

    public boolean xoa(int maDonGia) throws SQLException {
        String sql = "DELETE FROM DonGiaDienNuoc WHERE MaDonGia=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maDonGia);
            return ps.executeUpdate() > 0;
        }
    }
}
