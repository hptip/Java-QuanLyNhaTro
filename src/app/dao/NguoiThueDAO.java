package app.dao;

// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.db.DBConnect;
import app.model.NguoiThue;
// Dùng các lớp thư viện chuẩn của Java.
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// DAO thực hiện các thao tác SQL cho người thuê.
public class NguoiThueDAO {

    // Chuyển một dòng kết quả SQL thành một đối tượng người thuê.
    private NguoiThue docDong(ResultSet rs) throws SQLException {
        return new NguoiThue(
                rs.getString("CCCD"),
                rs.getString("HoTen"),
                rs.getString("SoDienThoai"),
                rs.getString("GioiTinh"),
                rs.getDate("NgaySinh").toLocalDate());
    }

    // Tìm người thuê theo từ khóa rồi trả về danh sách.
    public List<NguoiThue> timKiem(String tuKhoa) throws SQLException {
        // Chuẩn bị câu SELECT để lấy dữ liệu.
        String sql = "SELECT * FROM NguoiThue"
                // Tìm từ khóa trong các cột được nối bằng điều kiện OR.
                + " WHERE CCCD LIKE ? OR HoTen LIKE ? OR SoDienThoai LIKE ?"
                // Sắp xếp kết quả trước khi hiển thị.
                + " ORDER BY HoTen";
        // Khởi tạo danh sách sẽ chứa kết quả truy vấn.
        List<NguoiThue> danhSachNguoiThue = new ArrayList<>();

        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Hai dấu phần trăm cho phép từ khóa xuất hiện ở bất kỳ vị trí nào.
            String tuKhoaTim = "%" + tuKhoa + "%";
            // Dùng từ khóa để tìm theo số CCCD.
            ps.setString(1, tuKhoaTim);
            // Dùng từ khóa để tìm theo họ tên.
            ps.setString(2, tuKhoaTim);
            // Dùng từ khóa để tìm theo số điện thoại.
            ps.setString(3, tuKhoaTim);

            // Thực thi SELECT và nhận các dòng trong ResultSet.
            try (ResultSet rs = ps.executeQuery()) {
                // Chuyển sang từng dòng và dừng khi hết kết quả.
                while (rs.next()) {
                    // Thêm đối tượng của dòng vừa đọc vào danh sách kết quả.
                    danhSachNguoiThue.add(docDong(rs));
                }
            }
        }
        // Trả danh sách đã đọc để form đưa lên bảng.
        return danhSachNguoiThue;
    }

    // Dùng lại cách tìm kiếm với từ khóa rỗng để lấy toàn bộ.
    public List<NguoiThue> layTatCa() throws SQLException {
        // Từ khóa rỗng khớp mọi bản ghi có trường tìm kiếm.
        return timKiem("");
    }

    // Ghi một bản ghi người thuê mới vào cơ sở dữ liệu.
    public boolean them(NguoiThue nguoiThue) throws SQLException {
        // Chuẩn bị INSERT để thêm một dòng.
        String sql = "INSERT INTO NguoiThue VALUES (?, ?, ?, ?, ?)";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Gắn các trường của đối tượng vào câu SQL.
            ghiDuLieu(ps, nguoiThue);
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }

    // Ghi dữ liệu mới vào đúng bản ghi người thuê đã chọn.
    public boolean sua(NguoiThue nguoiThue, String cccdBanDau) throws SQLException {
        // Chuẩn bị UPDATE để ghi giá trị mới.
        String sql = "UPDATE NguoiThue SET CCCD=?, HoTen=?, SoDienThoai=?,"
                + " GioiTinh=?, NgaySinh=? WHERE CCCD=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Gắn các trường của đối tượng vào câu SQL.
            ghiDuLieu(ps, nguoiThue);
            // Tham số 6 nhận CCCD trước khi sửa.
            ps.setString(6, cccdBanDau);
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }

    // Gắn các giá trị của đối tượng vào tham số SQL theo đúng thứ tự.
    private void ghiDuLieu(PreparedStatement ps, NguoiThue nguoiThue)
            throws SQLException {
        // Tham số 1 nhận số CCCD.
        ps.setString(1, nguoiThue.getCCCD());
        // Tham số 2 nhận họ tên.
        ps.setString(2, nguoiThue.getHoTen());
        // Tham số 3 nhận số điện thoại.
        ps.setString(3, nguoiThue.getSoDienThoai());
        // Tham số 4 nhận giới tính.
        ps.setString(4, nguoiThue.getGioiTinh());
        // Tham số 5 nhận ngày sinh.
        ps.setDate(5, java.sql.Date.valueOf(nguoiThue.getNgaySinh()));
    }

    // Xóa bản ghi người thuê theo khóa.
    public boolean xoa(String cccd) throws SQLException {
        // Chuẩn bị DELETE với điều kiện nhận diện đúng bản ghi.
        String sql = "DELETE FROM NguoiThue WHERE CCCD=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận số CCCD.
            ps.setString(1, cccd);
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }
}
