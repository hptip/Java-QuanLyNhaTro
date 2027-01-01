package app.dao;

// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.db.DBConnect;
// Dùng các lớp thư viện chuẩn của Java.
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HexFormat;

// DAO thực hiện các thao tác SQL cho tài khoản.
public class TaiKhoanDAO {

    // Tìm tài khoản và đối chiếu thông tin đăng nhập.
    public String dangNhap(String tenDangNhap, char[] matKhau) throws SQLException {
        // Chuẩn bị câu SELECT để lấy dữ liệu.
        String sql = "SELECT salt, mat_khau, ho_ten"
                + " FROM taikhoan WHERE ten_dn = ?";

        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận tên đăng nhập.
            ps.setString(1, tenDangNhap);

            // Thực thi SELECT và nhận các dòng trong ResultSet.
            try (ResultSet rs = ps.executeQuery()) {
                // Xử lý trường hợp truy vấn không có dòng.
                if (!rs.next()) {
                    // Trả null để form báo thông tin đăng nhập không hợp lệ.
                    return null;
                }

                // Đọc salt đã lưu của tài khoản tìm được.
                String salt = rs.getString("salt");
                // Tạo giá trị đối chiếu từ salt của tài khoản và mật khẩu đã nhập.
                String matKhauDaBam = bamMatKhau(salt + new String(matKhau));
                // Chỉ xác nhận đăng nhập khi hai giá trị đối chiếu khớp nhau.
                if (matKhauDaBam.equals(rs.getString("mat_khau"))) {
                    return rs.getString("ho_ten");
                }
                // Trả null để form báo thông tin đăng nhập không hợp lệ.
                return null;
            }
        }
    }

    // Tính giá trị đối chiếu theo cách lưu trong bảng tài khoản.
    private String bamMatKhau(String chuoiCanBam) {
        try {
            // Lấy bộ tính SHA-256 dùng cho giá trị đối chiếu.
            MessageDigest boBam = MessageDigest.getInstance("SHA-256");
            // Tính giá trị băm từ dữ liệu đã chuyển sang byte UTF-8.
            byte[] ketQua = boBam.digest(
                    chuoiCanBam.getBytes(StandardCharsets.UTF_8));
            // Đổi các byte thành chuỗi hex để đối chiếu giá trị trong bảng.
            return HexFormat.of().formatHex(ketQua);
        } catch (NoSuchAlgorithmException loi) {
            throw new IllegalStateException(loi);
        }
    }
}
