package app.dao;

// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.db.DBConnect;
import app.model.TaiSan;
// Dùng các lớp thư viện chuẩn của Java.
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// DAO thực hiện các thao tác SQL cho tài sản chung.
public class TaiSanDAO {

    // Chuyển một dòng kết quả SQL thành một đối tượng tài sản chung.
    private TaiSan docDong(ResultSet rs) throws SQLException {
        // Tạo đối tượng để nhận dữ liệu của dòng hiện tại.
        TaiSan duLieu = new TaiSan();
        // Đọc mã tài sản từ dòng SQL vào đối tượng Java.
        duLieu.setMaTaiSan(rs.getInt("MaTaiSan"));
        // Đọc tên tài sản từ dòng SQL vào đối tượng Java.
        duLieu.setTenTaiSan(rs.getString("TenTaiSan"));
        // Đọc vị trí từ dòng SQL vào đối tượng Java.
        duLieu.setViTri(rs.getString("ViTri"));
        // Đọc số lượng từ dòng SQL vào đối tượng Java.
        duLieu.setSoLuong(rs.getInt("SoLuong"));
        // Đọc tình trạng từ dòng SQL vào đối tượng Java.
        duLieu.setTinhTrang(rs.getString("TinhTrang"));
        // Đọc ghi chú từ dòng SQL vào đối tượng Java.
        duLieu.setGhiChu(rs.getString("GhiChu"));
        return duLieu;
    }

    // Tìm tài sản chung theo từ khóa rồi trả về danh sách.
    public List<TaiSan> timKiem(String tuKhoa) throws SQLException {
        // Chuẩn bị câu SELECT để lấy dữ liệu.
        String sql = "SELECT t.* FROM TaiSan t"
                // Tìm từ khóa trong các cột được nối bằng điều kiện OR.
                + " WHERE t.TenTaiSan LIKE ? OR t.ViTri LIKE ? OR t.TinhTrang LIKE ? OR t.GhiChu LIKE ?"
                // Sắp xếp kết quả trước khi hiển thị.
                + " ORDER BY t.MaTaiSan DESC";
        // Khởi tạo danh sách sẽ chứa kết quả truy vấn.
        List<TaiSan> danhSach = new ArrayList<>();

        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Hai dấu phần trăm cho phép từ khóa xuất hiện ở bất kỳ vị trí nào.
            String tuKhoaTim = "%" + tuKhoa + "%";
            // Dùng từ khóa để tìm theo tên tài sản.
            ps.setString(1, tuKhoaTim);
            // Dùng từ khóa để tìm theo vị trí.
            ps.setString(2, tuKhoaTim);
            // Dùng từ khóa để tìm theo tình trạng.
            ps.setString(3, tuKhoaTim);
            // Dùng từ khóa để tìm theo ghi chú.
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

    // Ghi một bản ghi tài sản chung mới vào cơ sở dữ liệu.
    public boolean them(TaiSan duLieu) throws SQLException {
        // Chuẩn bị INSERT để thêm một dòng.
        String sql = "INSERT INTO TaiSan"
                + " (TenTaiSan, ViTri, SoLuong, TinhTrang, GhiChu)"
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

    // Ghi dữ liệu mới vào đúng bản ghi tài sản chung đã chọn.
    public boolean sua(TaiSan duLieu) throws SQLException {
        // Chuẩn bị UPDATE để ghi giá trị mới.
        String sql = "UPDATE TaiSan SET TenTaiSan=?, ViTri=?, SoLuong=?"
                + ", TinhTrang=?, GhiChu=? WHERE MaTaiSan=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Gắn các trường của đối tượng vào câu SQL.
            ghiDuLieu(ps, duLieu);
            // Tham số 6 nhận mã tài sản.
            ps.setInt(6, duLieu.getMaTaiSan());
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }

    // Gắn các giá trị của đối tượng vào tham số SQL theo đúng thứ tự.
    private void ghiDuLieu(PreparedStatement ps, TaiSan duLieu) throws SQLException {
        // Tham số 1 nhận tên tài sản.
        ps.setString(1, duLieu.getTenTaiSan());
        // Tham số 2 nhận vị trí.
        ps.setString(2, duLieu.getViTri());
        // Tham số 3 nhận số lượng.
        ps.setInt(3, duLieu.getSoLuong());
        // Tham số 4 nhận tình trạng.
        ps.setString(4, duLieu.getTinhTrang());
        // Tham số 5 nhận ghi chú.
        ps.setString(5, duLieu.getGhiChu());
    }

    // Xóa bản ghi tài sản chung theo khóa.
    public boolean xoa(int maTaiSan) throws SQLException {
        // Chuẩn bị DELETE với điều kiện nhận diện đúng bản ghi.
        String sql = "DELETE FROM TaiSan WHERE MaTaiSan=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận mã tài sản.
            ps.setInt(1, maTaiSan);
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }
}
