package app.dao;

// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.db.DBConnect;
import app.model.NoiQuy;
// Dùng các lớp thư viện chuẩn của Java.
import java.sql.Date;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// DAO thực hiện các thao tác SQL cho nội quy.
public class NoiQuyDAO {

    // Chuyển một dòng kết quả SQL thành một đối tượng nội quy.
    private NoiQuy docDong(ResultSet rs) throws SQLException {
        // Tạo đối tượng để nhận dữ liệu của dòng hiện tại.
        NoiQuy duLieu = new NoiQuy();
        // Đọc mã nội quy từ dòng SQL vào đối tượng Java.
        duLieu.setMaNoiQuy(rs.getInt("MaNoiQuy"));
        // Đọc tên nội quy từ dòng SQL vào đối tượng Java.
        duLieu.setTenNoiQuy(rs.getString("TenNoiQuy"));
        // Đọc nội dung từ dòng SQL vào đối tượng Java.
        duLieu.setNoiDung(rs.getString("NoiDung"));
        // Đọc ngày ban hành từ SQL rồi đổi sang LocalDate.
        duLieu.setNgayBanHanh(rs.getDate("NgayBanHanh").toLocalDate());
        // Đọc trạng thái từ dòng SQL vào đối tượng Java.
        duLieu.setTrangThai(rs.getString("TrangThai"));
        return duLieu;
    }

    // Tìm nội quy theo từ khóa rồi trả về danh sách.
    public List<NoiQuy> timKiem(String tuKhoa) throws SQLException {
        // Chuẩn bị câu SELECT để lấy dữ liệu.
        String sql = "SELECT t.* FROM NoiQuy t"
                // Tìm từ khóa trong các cột được nối bằng điều kiện OR.
                + " WHERE t.TenNoiQuy LIKE ? OR t.NoiDung LIKE ? OR DATE_FORMAT(t.NgayBanHanh, '%d/%m/%Y') LIKE ? OR t.TrangThai LIKE ?"
                // Sắp xếp kết quả trước khi hiển thị.
                + " ORDER BY t.NgayBanHanh DESC";
        // Khởi tạo danh sách sẽ chứa kết quả truy vấn.
        List<NoiQuy> danhSach = new ArrayList<>();

        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Hai dấu phần trăm cho phép từ khóa xuất hiện ở bất kỳ vị trí nào.
            String tuKhoaTim = "%" + tuKhoa + "%";
            // Dùng từ khóa để tìm theo tên nội quy.
            ps.setString(1, tuKhoaTim);
            // Dùng từ khóa để tìm theo nội dung.
            ps.setString(2, tuKhoaTim);
            // Dùng từ khóa để tìm theo ngày ban hành.
            ps.setString(3, tuKhoaTim);
            // Dùng từ khóa để tìm theo trạng thái.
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

    // Dùng lại cách tìm kiếm với từ khóa rỗng để lấy toàn bộ.
    public List<NoiQuy> layTatCa() throws SQLException {
        // Từ khóa rỗng khớp mọi bản ghi có trường tìm kiếm.
        return timKiem("");
    }

    // Ghi một bản ghi nội quy mới vào cơ sở dữ liệu.
    public boolean them(NoiQuy duLieu) throws SQLException {
        // Chuẩn bị INSERT để thêm một dòng.
        String sql = "INSERT INTO NoiQuy"
                + " (TenNoiQuy, NoiDung, NgayBanHanh, TrangThai)"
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

    // Ghi dữ liệu mới vào đúng bản ghi nội quy đã chọn.
    public boolean sua(NoiQuy duLieu) throws SQLException {
        // Chuẩn bị UPDATE để ghi giá trị mới.
        String sql = "UPDATE NoiQuy SET TenNoiQuy=?, NoiDung=?"
                + ", NgayBanHanh=?, TrangThai=? WHERE MaNoiQuy=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Gắn các trường của đối tượng vào câu SQL.
            ghiDuLieu(ps, duLieu);
            // Tham số 5 nhận mã nội quy.
            ps.setInt(5, duLieu.getMaNoiQuy());
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }

    // Gắn các giá trị của đối tượng vào tham số SQL theo đúng thứ tự.
    private void ghiDuLieu(PreparedStatement ps, NoiQuy duLieu) throws SQLException {
        // Tham số 1 nhận tên nội quy.
        ps.setString(1, duLieu.getTenNoiQuy());
        // Tham số 2 nhận nội dung.
        ps.setString(2, duLieu.getNoiDung());
        // Tham số 3 nhận ngày ban hành.
        ps.setDate(3, Date.valueOf(duLieu.getNgayBanHanh()));
        // Tham số 4 nhận trạng thái.
        ps.setString(4, duLieu.getTrangThai());
    }

    // Xóa bản ghi nội quy theo khóa.
    public boolean xoa(int maNoiQuy) throws SQLException {
        // Chuẩn bị DELETE với điều kiện nhận diện đúng bản ghi.
        String sql = "DELETE FROM NoiQuy WHERE MaNoiQuy=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận mã nội quy.
            ps.setInt(1, maNoiQuy);
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }
}
