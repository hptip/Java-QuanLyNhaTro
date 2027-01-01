package app.dao;

// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.db.DBConnect;
import app.model.DonGiaDienNuoc;
// Dùng các lớp thư viện chuẩn của Java.
import java.time.LocalDate;
import java.sql.Date;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// DAO thực hiện các thao tác SQL cho đơn giá điện nước.
public class DonGiaDienNuocDAO {

    // Chuyển một dòng kết quả SQL thành một đối tượng đơn giá điện nước.
    private DonGiaDienNuoc docDong(ResultSet rs) throws SQLException {
        // Tạo đối tượng để nhận dữ liệu của dòng hiện tại.
        DonGiaDienNuoc duLieu = new DonGiaDienNuoc();
        // Đọc mã đơn giá từ dòng SQL vào đối tượng Java.
        duLieu.setMaDonGia(rs.getInt("MaDonGia"));
        // Đọc kỳ tháng từ SQL rồi đổi sang LocalDate.
        duLieu.setKyGhi(rs.getDate("KyGhi").toLocalDate());
        // Đọc giá điện từ dòng SQL vào đối tượng Java.
        duLieu.setDonGiaDien(rs.getBigDecimal("DonGiaDien"));
        // Đọc giá nước từ dòng SQL vào đối tượng Java.
        duLieu.setDonGiaNuoc(rs.getBigDecimal("DonGiaNuoc"));
        return duLieu;
    }

    // Tìm đơn giá điện nước theo từ khóa rồi trả về danh sách.
    public List<DonGiaDienNuoc> timKiem(String tuKhoa) throws SQLException {
        // Chuẩn bị câu SELECT để lấy dữ liệu.
        String sql = "SELECT t.* FROM DonGiaDienNuoc t"
                // Tìm từ khóa trong các cột được nối bằng điều kiện OR.
                + " WHERE DATE_FORMAT(t.KyGhi, '%m/%Y') LIKE ?"
                // Sắp xếp kết quả trước khi hiển thị.
                + " ORDER BY t.KyGhi DESC";
        // Khởi tạo danh sách sẽ chứa kết quả truy vấn.
        List<DonGiaDienNuoc> danhSach = new ArrayList<>();

        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Hai dấu phần trăm cho phép từ khóa xuất hiện ở bất kỳ vị trí nào.
            String tuKhoaTim = "%" + tuKhoa + "%";
            // Dùng từ khóa để tìm theo kỳ tháng.
            ps.setString(1, tuKhoaTim);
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

    // Lấy đơn giá của đúng tháng để áp dụng cho bản chốt.
    public DonGiaDienNuoc layTheoKy(LocalDate kyGhi) throws SQLException {
        // Chuẩn bị câu SELECT để lấy dữ liệu.
        String sql = "SELECT * FROM DonGiaDienNuoc WHERE KyGhi=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận kỳ tháng.
            ps.setDate(1, Date.valueOf(kyGhi));
            // Thực thi SELECT và nhận các dòng trong ResultSet.
            try (ResultSet rs = ps.executeQuery()) {
                // Có dòng thì đọc thành đối tượng, không có thì trả null.
                return rs.next() ? docDong(rs) : null;
            }
        }
    }

    // Ghi một bản ghi đơn giá điện nước mới vào cơ sở dữ liệu.
    public boolean them(DonGiaDienNuoc duLieu) throws SQLException {
        // Chuẩn bị INSERT để thêm một dòng.
        String sql = "INSERT INTO DonGiaDienNuoc"
                + " (KyGhi, DonGiaDien, DonGiaNuoc)"
                + " VALUES (?, ?, ?)";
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

    // Ghi dữ liệu mới vào đúng bản ghi đơn giá điện nước đã chọn.
    public boolean sua(DonGiaDienNuoc duLieu) throws SQLException {
        // Chuẩn bị UPDATE để ghi giá trị mới.
        String sql = "UPDATE DonGiaDienNuoc SET KyGhi=?, DonGiaDien=?"
                + ", DonGiaNuoc=? WHERE MaDonGia=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Gắn các trường của đối tượng vào câu SQL.
            ghiDuLieu(ps, duLieu);
            // Tham số 4 nhận mã đơn giá.
            ps.setInt(4, duLieu.getMaDonGia());
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }

    // Gắn các giá trị của đối tượng vào tham số SQL theo đúng thứ tự.
    private void ghiDuLieu(PreparedStatement ps, DonGiaDienNuoc duLieu) throws SQLException {
        // Tham số 1 nhận kỳ tháng.
        ps.setDate(1, Date.valueOf(duLieu.getKyGhi()));
        // Tham số 2 nhận giá điện.
        ps.setBigDecimal(2, duLieu.getDonGiaDien());
        // Tham số 3 nhận giá nước.
        ps.setBigDecimal(3, duLieu.getDonGiaNuoc());
    }

    // Xóa bản ghi đơn giá điện nước theo khóa.
    public boolean xoa(int maDonGia) throws SQLException {
        // Chuẩn bị DELETE với điều kiện nhận diện đúng bản ghi.
        String sql = "DELETE FROM DonGiaDienNuoc WHERE MaDonGia=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận mã đơn giá.
            ps.setInt(1, maDonGia);
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }
}
