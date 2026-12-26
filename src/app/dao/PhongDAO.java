package app.dao;
import app.db.DBConnect;
import app.model.Phong;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PhongDAO {
    public List<Phong> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT * FROM Phong"
                + " WHERE CAST(TenPhong AS CHAR) LIKE ? ORDER BY TenPhong";
        List<Phong> danhSachPhong = new ArrayList<>();

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + tuKhoa + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    danhSachPhong.add(new Phong(
                            rs.getInt("TenPhong"),
                            rs.getBigDecimal("GiaThue"),
                            rs.getBigDecimal("DienTich"),
                            rs.getString("TrangThai")));
                }
            }
        }
        return danhSachPhong;
    }

    public List<Phong> layTatCa() throws SQLException {
        return timKiem("");
    }

    public boolean them(Phong phong) throws SQLException {
        String sql = "INSERT INTO Phong VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, phong.getTenPhong());
            ps.setBigDecimal(2, phong.getGiaThue());
            ps.setBigDecimal(3, phong.getDienTich());
            ps.setString(4, phong.getTrangThai());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean sua(Phong phong) throws SQLException {
        String sql = "UPDATE Phong SET GiaThue=?, DienTich=?, TrangThai=?"
                + " WHERE TenPhong=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, phong.getGiaThue());
            ps.setBigDecimal(2, phong.getDienTich());
            ps.setString(3, phong.getTrangThai());
            ps.setInt(4, phong.getTenPhong());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean xoa(int soPhong) throws SQLException {
        String sql = "DELETE FROM Phong WHERE TenPhong=?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, soPhong);
            return ps.executeUpdate() > 0;
        }
    }
}
