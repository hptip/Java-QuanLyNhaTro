package app.dao;

// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.db.DBConnect;
import app.model.ViPhamNoiQuy;
// Dùng các lớp thư viện chuẩn của Java.
import java.sql.Date;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// DAO thực hiện các thao tác SQL cho vi phạm nội quy.
public class ViPhamNoiQuyDAO {

    // Chuyển một dòng kết quả SQL thành một đối tượng vi phạm nội quy.
    private ViPhamNoiQuy docDong(ResultSet rs) throws SQLException {
        // Tạo đối tượng để nhận dữ liệu của dòng hiện tại.
        ViPhamNoiQuy duLieu = new ViPhamNoiQuy();
        // Đọc mã vi phạm từ dòng SQL vào đối tượng Java.
        duLieu.setMaViPham(rs.getInt("MaViPham"));
        // Đọc số CCCD từ dòng SQL vào đối tượng Java.
        duLieu.setCCCD(rs.getString("CCCD"));
        // Đọc mã nội quy từ dòng SQL vào đối tượng Java.
        duLieu.setMaNoiQuy(rs.getInt("MaNoiQuy"));
        // Đọc ngày vi phạm từ SQL rồi đổi sang LocalDate.
        duLieu.setNgayViPham(rs.getDate("NgayViPham").toLocalDate());
        // Đọc mô tả từ dòng SQL vào đối tượng Java.
        duLieu.setMoTa(rs.getString("MoTa"));
        return duLieu;
    }

    // Tìm vi phạm nội quy theo từ khóa rồi trả về danh sách.
    public List<ViPhamNoiQuy> timKiem(String tuKhoa) throws SQLException {
        // Chuẩn bị câu SELECT để lấy dữ liệu.
        String sql = "SELECT t.* FROM ViPhamNoiQuy t JOIN NguoiThue n ON n.CCCD=t.CCCD JOIN NoiQuy q ON q.MaNoiQuy=t.MaNoiQuy"
                // Tìm từ khóa trong các cột được nối bằng điều kiện OR.
                + " WHERE t.CCCD LIKE ? OR n.HoTen LIKE ? OR q.TenNoiQuy LIKE ? OR t.MoTa LIKE ?"
                // Sắp xếp kết quả trước khi hiển thị.
                + " ORDER BY t.NgayViPham DESC";
        // Khởi tạo danh sách sẽ chứa kết quả truy vấn.
        List<ViPhamNoiQuy> danhSach = new ArrayList<>();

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
            // Dùng từ khóa để tìm theo tên nội quy.
            ps.setString(3, tuKhoaTim);
            // Dùng từ khóa để tìm theo mô tả.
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

    // Ghi một bản ghi vi phạm nội quy mới vào cơ sở dữ liệu.
    public boolean them(ViPhamNoiQuy duLieu) throws SQLException {
        // Chuẩn bị INSERT để thêm một dòng.
        String sql = "INSERT INTO ViPhamNoiQuy"
                + " (CCCD, MaNoiQuy, NgayViPham, MoTa)"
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

    // Ghi dữ liệu mới vào đúng bản ghi vi phạm nội quy đã chọn.
    public boolean sua(ViPhamNoiQuy duLieu) throws SQLException {
        // Chuẩn bị UPDATE để ghi giá trị mới.
        String sql = "UPDATE ViPhamNoiQuy SET CCCD=?, MaNoiQuy=?"
                + ", NgayViPham=?, MoTa=? WHERE MaViPham=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Gắn các trường của đối tượng vào câu SQL.
            ghiDuLieu(ps, duLieu);
            // Tham số 5 nhận mã vi phạm.
            ps.setInt(5, duLieu.getMaViPham());
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }

    // Gắn các giá trị của đối tượng vào tham số SQL theo đúng thứ tự.
    private void ghiDuLieu(PreparedStatement ps, ViPhamNoiQuy duLieu) throws SQLException {
        // Tham số 1 nhận số CCCD.
        ps.setString(1, duLieu.getCCCD());
        // Tham số 2 nhận mã nội quy.
        ps.setInt(2, duLieu.getMaNoiQuy());
        // Tham số 3 nhận ngày vi phạm.
        ps.setDate(3, Date.valueOf(duLieu.getNgayViPham()));
        // Tham số 4 nhận mô tả.
        ps.setString(4, duLieu.getMoTa());
    }

    // Xóa bản ghi vi phạm nội quy theo khóa.
    public boolean xoa(int maViPham) throws SQLException {
        // Chuẩn bị DELETE với điều kiện nhận diện đúng bản ghi.
        String sql = "DELETE FROM ViPhamNoiQuy WHERE MaViPham=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận mã vi phạm.
            ps.setInt(1, maViPham);
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }
}
