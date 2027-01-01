package app.dao;

// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.db.DBConnect;
import app.model.LichXemTro;
// Dùng các lớp thư viện chuẩn của Java.
import java.sql.Date;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// DAO thực hiện các thao tác SQL cho lịch xem trọ.
public class LichXemTroDAO {

    // Chuyển một dòng kết quả SQL thành một đối tượng lịch xem trọ.
    private LichXemTro docDong(ResultSet rs) throws SQLException {
        // Tạo đối tượng để nhận dữ liệu của dòng hiện tại.
        LichXemTro duLieu = new LichXemTro();
        // Đọc mã lịch hẹn từ dòng SQL vào đối tượng Java.
        duLieu.setMaLichHen(rs.getInt("MaLichHen"));
        // Đọc ngày hẹn từ SQL rồi đổi sang LocalDate.
        duLieu.setNgayHen(rs.getDate("NgayHen").toLocalDate());
        // Đọc tên người hẹn từ dòng SQL vào đối tượng Java.
        duLieu.setTenNguoiHen(rs.getString("TenNguoiHen"));
        // Đọc số điện thoại từ dòng SQL vào đối tượng Java.
        duLieu.setSoDienThoai(rs.getString("SoDienThoai"));
        // Đọc mô tả yêu cầu từ dòng SQL vào đối tượng Java.
        duLieu.setMoTaYeuCau(rs.getString("MoTaYeuCau"));
        return duLieu;
    }

    // Tìm lịch xem trọ theo từ khóa rồi trả về danh sách.
    public List<LichXemTro> timKiem(String tuKhoa) throws SQLException {
        // Chuẩn bị câu SELECT để lấy dữ liệu.
        String sql = "SELECT t.* FROM LichXemTro t"
                // Tìm từ khóa trong các cột được nối bằng điều kiện OR.
                + " WHERE DATE_FORMAT(t.NgayHen, '%d/%m/%Y') LIKE ? OR t.TenNguoiHen LIKE ? OR t.SoDienThoai LIKE ? OR t.MoTaYeuCau LIKE ?"
                // Sắp xếp kết quả trước khi hiển thị.
                + " ORDER BY t.NgayHen DESC";
        // Khởi tạo danh sách sẽ chứa kết quả truy vấn.
        List<LichXemTro> danhSach = new ArrayList<>();

        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Hai dấu phần trăm cho phép từ khóa xuất hiện ở bất kỳ vị trí nào.
            String tuKhoaTim = "%" + tuKhoa + "%";
            // Dùng từ khóa để tìm theo ngày hẹn.
            ps.setString(1, tuKhoaTim);
            // Dùng từ khóa để tìm theo tên người hẹn.
            ps.setString(2, tuKhoaTim);
            // Dùng từ khóa để tìm theo số điện thoại.
            ps.setString(3, tuKhoaTim);
            // Dùng từ khóa để tìm theo mô tả yêu cầu.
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

    // Ghi một bản ghi lịch xem trọ mới vào cơ sở dữ liệu.
    public boolean them(LichXemTro duLieu) throws SQLException {
        // Chuẩn bị INSERT để thêm một dòng.
        String sql = "INSERT INTO LichXemTro"
                + " (NgayHen, TenNguoiHen, SoDienThoai, MoTaYeuCau)"
                + " VALUES (?, ?, ?, ?)";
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

    // Ghi dữ liệu mới vào đúng bản ghi lịch xem trọ đã chọn.
    public boolean sua(LichXemTro duLieu) throws SQLException {
        // Chuẩn bị UPDATE để ghi giá trị mới.
        String sql = "UPDATE LichXemTro SET NgayHen=?, TenNguoiHen=?"
                + ", SoDienThoai=?, MoTaYeuCau=? WHERE MaLichHen=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Gắn các trường của đối tượng vào câu SQL.
            ghiDuLieu(ps, duLieu);
            // Tham số 5 nhận mã lịch hẹn.
            ps.setInt(5, duLieu.getMaLichHen());
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }

    // Gắn các giá trị của đối tượng vào tham số SQL theo đúng thứ tự.
    private void ghiDuLieu(PreparedStatement ps, LichXemTro duLieu) throws SQLException {
        // Tham số 1 nhận ngày hẹn.
        ps.setDate(1, Date.valueOf(duLieu.getNgayHen()));
        // Tham số 2 nhận tên người hẹn.
        ps.setString(2, duLieu.getTenNguoiHen());
        // Tham số 3 nhận số điện thoại.
        ps.setString(3, duLieu.getSoDienThoai());
        // Tham số 4 nhận mô tả yêu cầu.
        ps.setString(4, duLieu.getMoTaYeuCau());
    }

    // Xóa bản ghi lịch xem trọ theo khóa.
    public boolean xoa(int maLichHen) throws SQLException {
        // Chuẩn bị DELETE với điều kiện nhận diện đúng bản ghi.
        String sql = "DELETE FROM LichXemTro WHERE MaLichHen=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận mã lịch hẹn.
            ps.setInt(1, maLichHen);
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }
}
