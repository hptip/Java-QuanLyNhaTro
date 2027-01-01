package app.dao;

import app.db.DBConnect;
import app.model.ChiSoDienNuoc;
import app.model.HoaDon;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HoaDonDAO {
    private final ChiSoDienNuocDAO chiSoDienNuocDAO = new ChiSoDienNuocDAO();

    public BigDecimal tinhTienDichVu(int tenPhong, LocalDate kyGhi)
            throws SQLException {
        String sql = "SELECT COALESCE(SUM(SoLuong * DonGiaApDung), 0) AS TongTien"
                + " FROM SuDungDichVu WHERE TenPhong=? AND NgaySuDung>=? AND NgaySuDung<?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tenPhong);
            ps.setDate(2, java.sql.Date.valueOf(kyGhi));
            ps.setDate(3, java.sql.Date.valueOf(kyGhi.plusMonths(1)));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal("TongTien");
            }
        }
    }

    private HoaDon docDong(ResultSet rs) throws SQLException {
        HoaDon hoaDon = new HoaDon();
        hoaDon.setKyGhi(rs.getDate("KyGhi").toLocalDate());
        hoaDon.setTenPhong(rs.getInt("TenPhong"));
        hoaDon.setTienPhong(rs.getBigDecimal("TienPhong"));
        hoaDon.setTienDien(rs.getBigDecimal("TienDien"));
        hoaDon.setTienNuoc(rs.getBigDecimal("TienNuoc"));
        hoaDon.setTienDichVu(rs.getBigDecimal("TienDichVu"));
        hoaDon.setTrangThai(rs.getString("TrangThai"));
        return hoaDon;
    }

    public List<HoaDon> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT * FROM HoaDon"
                + " WHERE CAST(TenPhong AS CHAR) LIKE ?"
                + " OR CAST(KyGhi AS CHAR) LIKE ? ORDER BY KyGhi DESC, TenPhong";
        List<HoaDon> danhSachHoaDon = new ArrayList<>();

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String tuKhoaTim = "%" + tuKhoa + "%";
            ps.setString(1, tuKhoaTim);
            ps.setString(2, tuKhoaTim);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    danhSachHoaDon.add(docDong(rs));
                }
            }
        }
        return danhSachHoaDon;
    }

    public List<HoaDon> layTatCa() throws SQLException {
        return timKiem("");
    }

    public boolean them(HoaDon hoaDon) throws SQLException {
        capNhatTienTuDong(hoaDon, null, 0);
        String sql = "INSERT INTO HoaDon VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ghiDuLieu(ps, hoaDon);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean sua(HoaDon hoaDon, LocalDate kyGhiBanDau, int soPhongBanDau)
            throws SQLException {
        capNhatTienTuDong(hoaDon, kyGhiBanDau, soPhongBanDau);
        String sql = "UPDATE HoaDon SET KyGhi=?, TenPhong=?, TienPhong=?,"
                + " TienDien=?, TienNuoc=?, TienDichVu=?, TrangThai=?"
                + " WHERE KyGhi=? AND TenPhong=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ghiDuLieu(ps, hoaDon);
            ps.setDate(8, java.sql.Date.valueOf(kyGhiBanDau));
            ps.setInt(9, soPhongBanDau);
            return ps.executeUpdate() > 0;
        }
    }

    private void capNhatTienTuDong(HoaDon hoaDon, LocalDate kyGhiBanDau, int soPhongBanDau)
            throws SQLException {
        LocalDate kyGhi = hoaDon.getKyGhi();
        int tenPhong = hoaDon.getTenPhong();
        ChiSoDienNuoc chiSo = chiSoDienNuocDAO.layTheoKy(tenPhong, kyGhi);
        if (chiSo != null) {
            hoaDon.setTienDien(chiSo.getTienDien());
            hoaDon.setTienNuoc(chiSo.getTienNuoc());
        } else if (kyGhi.equals(kyGhiBanDau) && tenPhong == soPhongBanDau) {
            // Hóa đơn cũ có thể được lập trước khi có bảng chỉ số.
            giuTienDienNuocCu(hoaDon);
        } else {
            throw new SQLException("Chưa có chỉ số điện nước của phòng " + tenPhong
                    + " trong kỳ " + kyGhi.getMonthValue() + "/" + kyGhi.getYear() + ".");
        }
        hoaDon.setTienDichVu(tinhTienDichVu(tenPhong, kyGhi));
    }

    private void giuTienDienNuocCu(HoaDon hoaDon) throws SQLException {
        String sql = "SELECT TienDien, TienNuoc FROM HoaDon WHERE KyGhi=? AND TenPhong=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(hoaDon.getKyGhi()));
            ps.setInt(2, hoaDon.getTenPhong());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Không tìm thấy hóa đơn cần sửa.");
                }
                hoaDon.setTienDien(rs.getBigDecimal("TienDien"));
                hoaDon.setTienNuoc(rs.getBigDecimal("TienNuoc"));
            }
        }
    }

    private void ghiDuLieu(PreparedStatement ps, HoaDon hoaDon)
            throws SQLException {
        ps.setDate(1, java.sql.Date.valueOf(hoaDon.getKyGhi()));
        ps.setInt(2, hoaDon.getTenPhong());
        ps.setBigDecimal(3, hoaDon.getTienPhong());
        ps.setBigDecimal(4, hoaDon.getTienDien());
        ps.setBigDecimal(5, hoaDon.getTienNuoc());
        ps.setBigDecimal(6, hoaDon.getTienDichVu());
        ps.setString(7, hoaDon.getTrangThai());
    }

    public boolean xoa(LocalDate kyGhi, int soPhong) throws SQLException {
        String sql = "DELETE FROM HoaDon WHERE KyGhi=? AND TenPhong=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(kyGhi));
            ps.setInt(2, soPhong);
            return ps.executeUpdate() > 0;
        }
    }
}
