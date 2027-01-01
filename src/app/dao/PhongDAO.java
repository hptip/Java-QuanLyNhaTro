package app.dao;
// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.db.DBConnect;
import app.model.Phong;
// Dùng các lớp thư viện chuẩn của Java.
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// DAO thực hiện các thao tác SQL cho phòng.
public class PhongDAO {
    // Tìm phòng theo từ khóa rồi trả về danh sách.
    public List<Phong> timKiem(String tuKhoa) throws SQLException {
        // Chuẩn bị câu SELECT để lấy dữ liệu.
        String sql = "SELECT * FROM Phong"
                // Tìm từ khóa trong các cột được nối bằng điều kiện OR.
                + " WHERE CAST(TenPhong AS CHAR) LIKE ? ORDER BY TenPhong";
        // Khởi tạo danh sách sẽ chứa kết quả truy vấn.
        List<Phong> danhSachPhong = new ArrayList<>();

        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận mẫu chứa từ khóa.
            ps.setString(1, "%" + tuKhoa + "%");

            // Thực thi SELECT và nhận các dòng trong ResultSet.
            try (ResultSet rs = ps.executeQuery()) {
                // Chuyển sang từng dòng và dừng khi hết kết quả.
                while (rs.next()) {
                    // Thêm đối tượng của dòng vừa đọc vào danh sách kết quả.
                    danhSachPhong.add(new Phong(
                            rs.getInt("TenPhong"),
                            rs.getBigDecimal("GiaThue"),
                            rs.getBigDecimal("DienTich"),
                            rs.getString("TrangThai")));
                }
            }
        }
        // Trả danh sách đã đọc để form đưa lên bảng.
        return danhSachPhong;
    }

    // Dùng lại cách tìm kiếm với từ khóa rỗng để lấy toàn bộ.
    public List<Phong> layTatCa() throws SQLException {
        // Từ khóa rỗng khớp mọi bản ghi có trường tìm kiếm.
        return timKiem("");
    }

    // Ghi một bản ghi phòng mới vào cơ sở dữ liệu.
    public boolean them(Phong phong) throws SQLException {
        // Chuẩn bị INSERT để thêm một dòng.
        String sql = "INSERT INTO Phong VALUES (?, ?, ?, ?)";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận số phòng.
            ps.setInt(1, phong.getTenPhong());
            // Tham số 2 nhận giá thuê.
            ps.setBigDecimal(2, phong.getGiaThue());
            // Tham số 3 nhận diện tích.
            ps.setBigDecimal(3, phong.getDienTich());
            // Tham số 4 nhận trạng thái.
            ps.setString(4, phong.getTrangThai());
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }

    // Ghi dữ liệu mới vào đúng bản ghi phòng đã chọn.
    public boolean sua(Phong phong) throws SQLException {
        // Chuẩn bị UPDATE để ghi giá trị mới.
        String sql = "UPDATE Phong SET GiaThue=?, DienTich=?, TrangThai=?"
                // Giới hạn các dòng được xử lý bằng điều kiện sau WHERE.
                + " WHERE TenPhong=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận giá thuê.
            ps.setBigDecimal(1, phong.getGiaThue());
            // Tham số 2 nhận diện tích.
            ps.setBigDecimal(2, phong.getDienTich());
            // Tham số 3 nhận trạng thái.
            ps.setString(3, phong.getTrangThai());
            // Tham số 4 nhận số phòng.
            ps.setInt(4, phong.getTenPhong());
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }

    // Xóa bản ghi phòng theo khóa.
    public boolean xoa(int soPhong) throws SQLException {
        // Chuẩn bị DELETE với điều kiện nhận diện đúng bản ghi.
        String sql = "DELETE FROM Phong WHERE TenPhong=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận số phòng.
            ps.setInt(1, soPhong);
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }
}
