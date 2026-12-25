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

        try (Connection ketNoi = DBConnect.getConnection();
             PreparedStatement lenhSQL = ketNoi.prepareStatement(sql)) {
            lenhSQL.setString(1, "%" + tuKhoa + "%");

            try (ResultSet dongDuLieu = lenhSQL.executeQuery()) {
                while (dongDuLieu.next()) {
                    danhSachPhong.add(new Phong(
                            dongDuLieu.getInt("TenPhong"),
                            dongDuLieu.getBigDecimal("GiaThue"),
                            dongDuLieu.getBigDecimal("DienTich"),
                            dongDuLieu.getString("TrangThai")));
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
        try (Connection ketNoi = DBConnect.getConnection();
             PreparedStatement lenhSQL = ketNoi.prepareStatement(sql)) {
            lenhSQL.setInt(1, phong.getTenPhong());
            lenhSQL.setBigDecimal(2, phong.getGiaThue());
            lenhSQL.setBigDecimal(3, phong.getDienTich());
            lenhSQL.setString(4, phong.getTrangThai());
            return lenhSQL.executeUpdate() > 0;
        }
    }

    public boolean sua(Phong phong) throws SQLException {
        String sql = "UPDATE Phong SET GiaThue=?, DienTich=?, TrangThai=?"
                + " WHERE TenPhong=?";
        try (Connection ketNoi = DBConnect.getConnection();
             PreparedStatement lenhSQL = ketNoi.prepareStatement(sql)) {
            lenhSQL.setBigDecimal(1, phong.getGiaThue());
            lenhSQL.setBigDecimal(2, phong.getDienTich());
            lenhSQL.setString(3, phong.getTrangThai());
            lenhSQL.setInt(4, phong.getTenPhong());
            return lenhSQL.executeUpdate() > 0;
        }
    }

    public boolean xoa(int soPhong) throws SQLException {
        String sql = "DELETE FROM Phong WHERE TenPhong=?";
        try (Connection ketNoi = DBConnect.getConnection();
             PreparedStatement lenhSQL = ketNoi.prepareStatement(sql)) {
            lenhSQL.setInt(1, soPhong);
            return lenhSQL.executeUpdate() > 0;
        }
    }
}
