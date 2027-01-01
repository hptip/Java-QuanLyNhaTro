package app.dao;

// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.db.DBConnect;
import app.model.NhaCungCap;
// Dùng các lớp thư viện chuẩn của Java.
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// DAO thực hiện các thao tác SQL cho nhà cung cấp.
public class NhaCungCapDAO {

    // Chuyển một dòng kết quả SQL thành một đối tượng nhà cung cấp.
    private NhaCungCap docDong(ResultSet rs) throws SQLException {
        // Tạo đối tượng để nhận dữ liệu của dòng hiện tại.
        NhaCungCap duLieu = new NhaCungCap();
        // Đọc mã nhà cung cấp từ dòng SQL vào đối tượng Java.
        duLieu.setMaNhaCungCap(rs.getInt("MaNhaCungCap"));
        // Đọc tên nhà cung cấp từ dòng SQL vào đối tượng Java.
        duLieu.setTenNhaCungCap(rs.getString("TenNhaCungCap"));
        // Đọc loại dịch vụ từ dòng SQL vào đối tượng Java.
        duLieu.setLoaiDichVu(rs.getString("LoaiDichVu"));
        // Đọc số điện thoại từ dòng SQL vào đối tượng Java.
        duLieu.setSoDienThoai(rs.getString("SoDienThoai"));
        // Đọc địa chỉ từ dòng SQL vào đối tượng Java.
        duLieu.setDiaChi(rs.getString("DiaChi"));
        // Đọc trạng thái từ dòng SQL vào đối tượng Java.
        duLieu.setTrangThai(rs.getString("TrangThai"));
        // Đọc ghi chú từ dòng SQL vào đối tượng Java.
        duLieu.setGhiChu(rs.getString("GhiChu"));
        return duLieu;
    }

    // Tìm nhà cung cấp theo từ khóa rồi trả về danh sách.
    public List<NhaCungCap> timKiem(String tuKhoa) throws SQLException {
        // Chuẩn bị câu SELECT để lấy dữ liệu.
        String sql = "SELECT t.* FROM NhaCungCap t"
                // Tìm từ khóa trong các cột được nối bằng điều kiện OR.
                + " WHERE t.TenNhaCungCap LIKE ? OR t.LoaiDichVu LIKE ? OR t.SoDienThoai LIKE ? OR t.TrangThai LIKE ?"
                // Sắp xếp kết quả trước khi hiển thị.
                + " ORDER BY t.MaNhaCungCap DESC";
        // Khởi tạo danh sách sẽ chứa kết quả truy vấn.
        List<NhaCungCap> danhSach = new ArrayList<>();

        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Hai dấu phần trăm cho phép từ khóa xuất hiện ở bất kỳ vị trí nào.
            String tuKhoaTim = "%" + tuKhoa + "%";
            // Dùng từ khóa để tìm theo tên nhà cung cấp.
            ps.setString(1, tuKhoaTim);
            // Dùng từ khóa để tìm theo loại dịch vụ.
            ps.setString(2, tuKhoaTim);
            // Dùng từ khóa để tìm theo số điện thoại.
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
    public List<NhaCungCap> layTatCa() throws SQLException {
        // Từ khóa rỗng khớp mọi bản ghi có trường tìm kiếm.
        return timKiem("");
    }

    // Ghi một bản ghi nhà cung cấp mới vào cơ sở dữ liệu.
    public boolean them(NhaCungCap duLieu) throws SQLException {
        // Chuẩn bị INSERT để thêm một dòng.
        String sql = "INSERT INTO NhaCungCap"
                + " (TenNhaCungCap, LoaiDichVu, SoDienThoai, DiaChi, TrangThai, GhiChu)"
                + " VALUES (?, ?, ?, ?, ?, ?)";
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

    // Ghi dữ liệu mới vào đúng bản ghi nhà cung cấp đã chọn.
    public boolean sua(NhaCungCap duLieu) throws SQLException {
        // Chuẩn bị UPDATE để ghi giá trị mới.
        String sql = "UPDATE NhaCungCap SET TenNhaCungCap=?, LoaiDichVu=?, SoDienThoai=?"
                + ", DiaChi=?, TrangThai=?, GhiChu=? WHERE MaNhaCungCap=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Gắn các trường của đối tượng vào câu SQL.
            ghiDuLieu(ps, duLieu);
            // Tham số 7 nhận mã nhà cung cấp.
            ps.setInt(7, duLieu.getMaNhaCungCap());
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }

    // Gắn các giá trị của đối tượng vào tham số SQL theo đúng thứ tự.
    private void ghiDuLieu(PreparedStatement ps, NhaCungCap duLieu) throws SQLException {
        // Tham số 1 nhận tên nhà cung cấp.
        ps.setString(1, duLieu.getTenNhaCungCap());
        // Tham số 2 nhận loại dịch vụ.
        ps.setString(2, duLieu.getLoaiDichVu());
        // Tham số 3 nhận số điện thoại.
        ps.setString(3, duLieu.getSoDienThoai());
        // Tham số 4 nhận địa chỉ.
        ps.setString(4, duLieu.getDiaChi());
        // Tham số 5 nhận trạng thái.
        ps.setString(5, duLieu.getTrangThai());
        // Tham số 6 nhận ghi chú.
        ps.setString(6, duLieu.getGhiChu());
    }

    // Xóa bản ghi nhà cung cấp theo khóa.
    public boolean xoa(int maNhaCungCap) throws SQLException {
        // Chuẩn bị DELETE với điều kiện nhận diện đúng bản ghi.
        String sql = "DELETE FROM NhaCungCap WHERE MaNhaCungCap=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận mã nhà cung cấp.
            ps.setInt(1, maNhaCungCap);
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }
}
