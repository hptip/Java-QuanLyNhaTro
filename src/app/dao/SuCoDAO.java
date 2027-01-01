package app.dao;

// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.db.DBConnect;
import app.model.SuCo;
// Dùng các lớp thư viện chuẩn của Java.
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// DAO thực hiện các thao tác SQL cho sự cố.
public class SuCoDAO {

    // Chuyển một dòng kết quả SQL thành một đối tượng sự cố.
    private SuCo docDong(ResultSet rs) throws SQLException {
        // Tạo đối tượng để nhận dữ liệu của dòng hiện tại.
        SuCo suCo = new SuCo();
        // Đọc mã sự cố từ dòng SQL vào đối tượng Java.
        suCo.setMaSuCo(rs.getInt("MaSuCo"));
        // Đọc số phòng từ dòng SQL vào đối tượng Java.
        suCo.setTenPhong(rs.getInt("TenPhong"));
        // Đọc loại sự cố từ dòng SQL vào đối tượng Java.
        suCo.setLoaiSuCo(rs.getString("LoaiSuCo"));
        // Đọc ngày ghi nhận từ SQL rồi đổi sang LocalDate.
        suCo.setNgayGhiNhan(rs.getDate("NgayGhiNhan").toLocalDate());
        // Đọc trạng thái từ dòng SQL vào đối tượng Java.
        suCo.setTrangThai(rs.getString("TrangThai"));
        // Đọc mô tả từ dòng SQL vào đối tượng Java.
        suCo.setMoTa(rs.getString("MoTa"));
        return suCo;
    }

    // Tìm sự cố theo từ khóa rồi trả về danh sách.
    public List<SuCo> timKiem(String tuKhoa) throws SQLException {
        // Chuẩn bị câu SELECT để lấy dữ liệu.
        String sql = "SELECT * FROM SuCo"
                // Tìm từ khóa trong các cột được nối bằng điều kiện OR.
                + " WHERE CAST(TenPhong AS CHAR) LIKE ?"
                + " OR LoaiSuCo LIKE ? OR TrangThai LIKE ?"
                // Sắp xếp kết quả trước khi hiển thị.
                + " ORDER BY NgayGhiNhan DESC";
        // Khởi tạo danh sách sẽ chứa kết quả truy vấn.
        List<SuCo> danhSachSuCo = new ArrayList<>();

        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Hai dấu phần trăm cho phép từ khóa xuất hiện ở bất kỳ vị trí nào.
            String tuKhoaTim = "%" + tuKhoa + "%";
            // Dùng từ khóa để tìm theo số phòng.
            ps.setString(1, tuKhoaTim);
            // Dùng từ khóa để tìm theo loại sự cố.
            ps.setString(2, tuKhoaTim);
            // Dùng từ khóa để tìm theo trạng thái.
            ps.setString(3, tuKhoaTim);

            // Thực thi SELECT và nhận các dòng trong ResultSet.
            try (ResultSet rs = ps.executeQuery()) {
                // Chuyển sang từng dòng và dừng khi hết kết quả.
                while (rs.next()) {
                    // Thêm đối tượng của dòng vừa đọc vào danh sách kết quả.
                    danhSachSuCo.add(docDong(rs));
                }
            }
        }
        // Trả danh sách đã đọc để form đưa lên bảng.
        return danhSachSuCo;
    }

    // Dùng lại cách tìm kiếm với từ khóa rỗng để lấy toàn bộ.
    public List<SuCo> layTatCa() throws SQLException {
        // Từ khóa rỗng khớp mọi bản ghi có trường tìm kiếm.
        return timKiem("");
    }

    // Ghi một bản ghi sự cố mới vào cơ sở dữ liệu.
    public boolean them(SuCo suCo) throws SQLException {
        // Chuẩn bị INSERT để thêm một dòng.
        String sql = "INSERT INTO SuCo"
                + " (TenPhong, LoaiSuCo, NgayGhiNhan, TrangThai, MoTa)"
                + " VALUES (?, ?, ?, ?, ?)";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Gắn các trường của đối tượng vào câu SQL.
            ghiDuLieu(ps, suCo);
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }

    // Ghi dữ liệu mới vào đúng bản ghi sự cố đã chọn.
    public boolean sua(SuCo suCo) throws SQLException {
        // Chuẩn bị UPDATE để ghi giá trị mới.
        String sql = "UPDATE SuCo SET TenPhong=?, LoaiSuCo=?, NgayGhiNhan=?,"
                + " TrangThai=?, MoTa=? WHERE MaSuCo=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Gắn các trường của đối tượng vào câu SQL.
            ghiDuLieu(ps, suCo);
            // Tham số 6 nhận mã sự cố.
            ps.setInt(6, suCo.getMaSuCo());
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }

    // Gắn các giá trị của đối tượng vào tham số SQL theo đúng thứ tự.
    private void ghiDuLieu(PreparedStatement ps, SuCo suCo)
            throws SQLException {
        // Tham số 1 nhận số phòng.
        ps.setInt(1, suCo.getTenPhong());
        // Tham số 2 nhận loại sự cố.
        ps.setString(2, suCo.getLoaiSuCo());
        // Tham số 3 nhận ngày ghi nhận.
        ps.setDate(3, java.sql.Date.valueOf(suCo.getNgayGhiNhan()));
        // Tham số 4 nhận trạng thái.
        ps.setString(4, suCo.getTrangThai());
        // Tham số 5 nhận mô tả.
        ps.setString(5, suCo.getMoTa());
    }

    // Xóa bản ghi sự cố theo khóa.
    public boolean xoa(int maSuCo) throws SQLException {
        // Chuẩn bị DELETE với điều kiện nhận diện đúng bản ghi.
        String sql = "DELETE FROM SuCo WHERE MaSuCo=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận mã sự cố.
            ps.setInt(1, maSuCo);
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }
}
