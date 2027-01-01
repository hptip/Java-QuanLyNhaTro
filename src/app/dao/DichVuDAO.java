package app.dao;

// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.db.DBConnect;
import app.model.DichVu;
// Dùng các lớp thư viện chuẩn của Java.
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// DAO thực hiện các thao tác SQL cho dịch vụ.
public class DichVuDAO {

    // Tìm dịch vụ theo từ khóa rồi trả về danh sách.
    public List<DichVu> timKiem(String tuKhoa) throws SQLException {
        // Chuẩn bị câu SELECT để lấy dữ liệu.
        String sql = "SELECT * FROM DichVu"
                // Tìm từ khóa trong các cột được nối bằng điều kiện OR.
                + " WHERE TenDichVu LIKE ? OR DonViTinh LIKE ? OR TrangThai LIKE ?"
                // Sắp xếp kết quả trước khi hiển thị.
                + " ORDER BY TenDichVu";
        // Khởi tạo danh sách sẽ chứa kết quả truy vấn.
        List<DichVu> danhSachDichVu = new ArrayList<>();

        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Hai dấu phần trăm cho phép từ khóa xuất hiện ở bất kỳ vị trí nào.
            String tuKhoaTim = "%" + tuKhoa + "%";
            // Dùng từ khóa để tìm theo tên dịch vụ.
            ps.setString(1, tuKhoaTim);
            // Dùng từ khóa để tìm theo đơn vị tính.
            ps.setString(2, tuKhoaTim);
            // Dùng từ khóa để tìm theo trạng thái.
            ps.setString(3, tuKhoaTim);

            // Thực thi SELECT và nhận các dòng trong ResultSet.
            try (ResultSet rs = ps.executeQuery()) {
                // Chuyển sang từng dòng và dừng khi hết kết quả.
                while (rs.next()) {
                    // Thêm đối tượng của dòng vừa đọc vào danh sách kết quả.
                    danhSachDichVu.add(new DichVu(
                            rs.getInt("MaDichVu"),
                            rs.getString("TenDichVu"),
                            rs.getString("DonViTinh"),
                            rs.getBigDecimal("DonGia"),
                            rs.getString("TrangThai")));
                }
            }
        }
        // Trả danh sách đã đọc để form đưa lên bảng.
        return danhSachDichVu;
    }

    // Dùng lại cách tìm kiếm với từ khóa rỗng để lấy toàn bộ.
    public List<DichVu> layTatCa() throws SQLException {
        // Từ khóa rỗng khớp mọi bản ghi có trường tìm kiếm.
        return timKiem("");
    }

    // Ghi một bản ghi dịch vụ mới vào cơ sở dữ liệu.
    public boolean them(DichVu dichVu) throws SQLException {
        // Chuẩn bị INSERT để thêm một dòng.
        String sql = "INSERT INTO DichVu (TenDichVu, DonViTinh, DonGia, TrangThai)"
                + " VALUES (?, ?, ?, ?)";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận tên dịch vụ.
            ps.setString(1, dichVu.getTenDichVu());
            // Tham số 2 nhận đơn vị tính.
            ps.setString(2, dichVu.getDonViTinh());
            // Tham số 3 nhận đơn giá.
            ps.setBigDecimal(3, dichVu.getDonGia());
            // Tham số 4 nhận trạng thái.
            ps.setString(4, dichVu.getTrangThai());
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }

    // Ghi dữ liệu mới vào đúng bản ghi dịch vụ đã chọn.
    public boolean sua(DichVu dichVu) throws SQLException {
        // Chuẩn bị UPDATE để ghi giá trị mới.
        String sql = "UPDATE DichVu SET TenDichVu=?, DonViTinh=?, DonGia=?, TrangThai=?"
                // Giới hạn các dòng được xử lý bằng điều kiện sau WHERE.
                + " WHERE MaDichVu=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận tên dịch vụ.
            ps.setString(1, dichVu.getTenDichVu());
            // Tham số 2 nhận đơn vị tính.
            ps.setString(2, dichVu.getDonViTinh());
            // Tham số 3 nhận đơn giá.
            ps.setBigDecimal(3, dichVu.getDonGia());
            // Tham số 4 nhận trạng thái.
            ps.setString(4, dichVu.getTrangThai());
            // Tham số 5 nhận mã dịch vụ.
            ps.setInt(5, dichVu.getMaDichVu());
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }

    // Xóa bản ghi dịch vụ theo khóa.
    public boolean xoa(int maDichVu) throws SQLException {
        // Chuẩn bị DELETE với điều kiện nhận diện đúng bản ghi.
        String sql = "DELETE FROM DichVu WHERE MaDichVu=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận mã dịch vụ.
            ps.setInt(1, maDichVu);
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }
}
