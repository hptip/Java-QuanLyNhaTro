package app.dao;

// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.db.DBConnect;
import app.model.Xe;
// Dùng các lớp thư viện chuẩn của Java.
import java.sql.Date;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// DAO thực hiện các thao tác SQL cho xe.
public class XeDAO {

    // Chuyển một dòng kết quả SQL thành một đối tượng xe.
    private Xe docDong(ResultSet rs) throws SQLException {
        // Tạo đối tượng để nhận dữ liệu của dòng hiện tại.
        Xe duLieu = new Xe();
        // Đọc mã xe từ dòng SQL vào đối tượng Java.
        duLieu.setMaXe(rs.getInt("MaXe"));
        // Đọc số CCCD từ dòng SQL vào đối tượng Java.
        duLieu.setCCCD(rs.getString("CCCD"));
        // Đọc biển số từ dòng SQL vào đối tượng Java.
        duLieu.setBienSo(rs.getString("BienSo"));
        // Đọc loại xe từ dòng SQL vào đối tượng Java.
        duLieu.setLoaiXe(rs.getString("LoaiXe"));
        // Đọc ngày đăng ký từ SQL rồi đổi sang LocalDate.
        duLieu.setNgayDangKy(rs.getDate("NgayDangKy").toLocalDate());
        // Đọc ghi chú từ dòng SQL vào đối tượng Java.
        duLieu.setGhiChu(rs.getString("GhiChu"));
        return duLieu;
    }

    // Tìm xe theo từ khóa rồi trả về danh sách.
    public List<Xe> timKiem(String tuKhoa) throws SQLException {
        // Chuẩn bị câu SELECT để lấy dữ liệu.
        String sql = "SELECT t.* FROM Xe t JOIN NguoiThue n ON n.CCCD=t.CCCD"
                // Tìm từ khóa trong các cột được nối bằng điều kiện OR.
                + " WHERE t.BienSo LIKE ? OR t.LoaiXe LIKE ? OR t.CCCD LIKE ? OR n.HoTen LIKE ?"
                // Sắp xếp kết quả trước khi hiển thị.
                + " ORDER BY t.NgayDangKy DESC";
        // Khởi tạo danh sách sẽ chứa kết quả truy vấn.
        List<Xe> danhSach = new ArrayList<>();

        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Hai dấu phần trăm cho phép từ khóa xuất hiện ở bất kỳ vị trí nào.
            String tuKhoaTim = "%" + tuKhoa + "%";
            // Dùng từ khóa để tìm theo biển số.
            ps.setString(1, tuKhoaTim);
            // Dùng từ khóa để tìm theo loại xe.
            ps.setString(2, tuKhoaTim);
            // Dùng từ khóa để tìm theo số CCCD.
            ps.setString(3, tuKhoaTim);
            // Dùng từ khóa để tìm theo họ tên.
            ps.setString(4, tuKhoaTim);
            // Thực thi SELECT và nhận các dòng trong ResultSet.
            try (ResultSet rs = ps.executeQuery()) {
                // Chuyển sang từng dòng và dừng khi hết kết quả.
                while (rs.next()) {
                    // Thêm đối tượng của dòng vừa đọc vào danh sách kết quả.
                    danhSach.add(docDong(rs));
                }
            }
        }
        // Trả danh sách đã đọc để form đưa lên bảng.
        return danhSach;
    }

    // Ghi một bản ghi xe mới vào cơ sở dữ liệu.
    public boolean them(Xe duLieu) throws SQLException {
        // Chuẩn bị INSERT để thêm một dòng.
        String sql = "INSERT INTO Xe"
                + " (CCCD, BienSo, LoaiXe, NgayDangKy, GhiChu)"
                + " VALUES (?, ?, ?, ?, ?)";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Gắn các trường của đối tượng vào câu SQL.
            ghiDuLieu(ps, duLieu);
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }

    // Ghi dữ liệu mới vào đúng bản ghi xe đã chọn.
    public boolean sua(Xe duLieu) throws SQLException {
        // Chuẩn bị UPDATE để ghi giá trị mới.
        String sql = "UPDATE Xe SET CCCD=?, BienSo=?, LoaiXe=?"
                + ", NgayDangKy=?, GhiChu=? WHERE MaXe=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Gắn các trường của đối tượng vào câu SQL.
            ghiDuLieu(ps, duLieu);
            // Tham số 6 nhận mã xe.
            ps.setInt(6, duLieu.getMaXe());
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }

    // Gắn các giá trị của đối tượng vào tham số SQL theo đúng thứ tự.
    private void ghiDuLieu(PreparedStatement ps, Xe duLieu) throws SQLException {
        // Tham số 1 nhận số CCCD.
        ps.setString(1, duLieu.getCCCD());
        // Tham số 2 nhận biển số.
        ps.setString(2, duLieu.getBienSo());
        // Tham số 3 nhận loại xe.
        ps.setString(3, duLieu.getLoaiXe());
        // Tham số 4 nhận ngày đăng ký.
        ps.setDate(4, Date.valueOf(duLieu.getNgayDangKy()));
        // Tham số 5 nhận ghi chú.
        ps.setString(5, duLieu.getGhiChu());
    }

    // Xóa bản ghi xe theo khóa.
    public boolean xoa(int maXe) throws SQLException {
        // Chuẩn bị DELETE với điều kiện nhận diện đúng bản ghi.
        String sql = "DELETE FROM Xe WHERE MaXe=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận mã xe.
            ps.setInt(1, maXe);
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }
}
