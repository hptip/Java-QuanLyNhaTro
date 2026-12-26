package app.dao;

import app.db.DBConnect;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HexFormat;

public class TaiKhoanDAO {

    public String dangNhap(String tenDangNhap, char[] matKhau) throws SQLException {
        String sql = "SELECT salt, mat_khau, ho_ten"
                + " FROM taikhoan WHERE ten_dn = ?";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                String salt = rs.getString("salt");
                String matKhauDaBam = bamMatKhau(salt + new String(matKhau));
                if (matKhauDaBam.equals(rs.getString("mat_khau"))) {
                    return rs.getString("ho_ten");
                }
                return null;
            }
        }
    }

    private String bamMatKhau(String chuoiCanBam) {
        try {
            MessageDigest boBam = MessageDigest.getInstance("SHA-256");
            byte[] ketQua = boBam.digest(
                    chuoiCanBam.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(ketQua);
        } catch (NoSuchAlgorithmException loi) {
            throw new IllegalStateException(loi);
        }
    }
}
