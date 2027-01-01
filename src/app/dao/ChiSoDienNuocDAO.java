package app.dao;

// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.db.DBConnect;
import app.model.ChiSoDienNuoc;
// Dùng các lớp thư viện chuẩn của Java.
import java.time.LocalDate;
import java.sql.Date;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// DAO thực hiện các thao tác SQL cho chỉ số điện nước.
public class ChiSoDienNuocDAO {

    // Chuyển một dòng kết quả SQL thành một đối tượng chỉ số điện nước.
    private ChiSoDienNuoc docDong(ResultSet rs) throws SQLException {
        // Tạo đối tượng để nhận dữ liệu của dòng hiện tại.
        ChiSoDienNuoc duLieu = new ChiSoDienNuoc();
        // Đọc mã chỉ số từ dòng SQL vào đối tượng Java.
        duLieu.setMaChiSo(rs.getInt("MaChiSo"));
        // Đọc số phòng từ dòng SQL vào đối tượng Java.
        duLieu.setTenPhong(rs.getInt("TenPhong"));
        // Đọc kỳ tháng từ SQL rồi đổi sang LocalDate.
        duLieu.setKyGhi(rs.getDate("KyGhi").toLocalDate());
        // Đọc chỉ số điện cũ từ dòng SQL vào đối tượng Java.
        duLieu.setChiSoDienCu(rs.getBigDecimal("ChiSoDienCu"));
        // Đọc chỉ số điện mới từ dòng SQL vào đối tượng Java.
        duLieu.setChiSoDienMoi(rs.getBigDecimal("ChiSoDienMoi"));
        // Đọc chỉ số nước cũ từ dòng SQL vào đối tượng Java.
        duLieu.setChiSoNuocCu(rs.getBigDecimal("ChiSoNuocCu"));
        // Đọc chỉ số nước mới từ dòng SQL vào đối tượng Java.
        duLieu.setChiSoNuocMoi(rs.getBigDecimal("ChiSoNuocMoi"));
        // Đọc ghi chú từ dòng SQL vào đối tượng Java.
        duLieu.setGhiChu(rs.getString("GhiChu"));
        // Đọc giá điện từ dòng SQL vào đối tượng Java.
        duLieu.setDonGiaDien(rs.getBigDecimal("DonGiaDien"));
        // Đọc giá nước từ dòng SQL vào đối tượng Java.
        duLieu.setDonGiaNuoc(rs.getBigDecimal("DonGiaNuoc"));
        return duLieu;
    }

    // Tìm chỉ số điện nước theo từ khóa rồi trả về danh sách.
    public List<ChiSoDienNuoc> timKiem(String tuKhoa) throws SQLException {
        // Chuẩn bị câu SELECT để lấy dữ liệu.
        String sql = "SELECT t.* FROM ChiSoDienNuoc t"
                // Tìm từ khóa trong các cột được nối bằng điều kiện OR.
                + " WHERE CAST(t.TenPhong AS CHAR) LIKE ? OR DATE_FORMAT(t.KyGhi, '%m/%Y') LIKE ? OR t.GhiChu LIKE ?"
                // Sắp xếp kết quả trước khi hiển thị.
                + " ORDER BY t.KyGhi DESC";
        // Khởi tạo danh sách sẽ chứa kết quả truy vấn.
        List<ChiSoDienNuoc> danhSach = new ArrayList<>();

        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Hai dấu phần trăm cho phép từ khóa xuất hiện ở bất kỳ vị trí nào.
            String tuKhoaTim = "%" + tuKhoa + "%";
            // Dùng từ khóa để tìm theo số phòng.
            ps.setString(1, tuKhoaTim);
            // Dùng từ khóa để tìm theo kỳ tháng.
            ps.setString(2, tuKhoaTim);
            // Dùng từ khóa để tìm theo ghi chú.
            ps.setString(3, tuKhoaTim);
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

    // Tra bản chốt bằng cặp số phòng và kỳ tháng.
    public ChiSoDienNuoc layTheoKy(int tenPhong, LocalDate kyGhi) throws SQLException {
        // Chuẩn bị câu SELECT để lấy dữ liệu.
        String sql = "SELECT * FROM ChiSoDienNuoc WHERE TenPhong=? AND KyGhi=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận số phòng.
            ps.setInt(1, tenPhong);
            // Tham số 2 nhận kỳ tháng.
            ps.setDate(2, Date.valueOf(kyGhi));
            // Thực thi SELECT và nhận các dòng trong ResultSet.
            try (ResultSet rs = ps.executeQuery()) {
                // Có dòng thì đọc thành đối tượng, không có thì trả null.
                return rs.next() ? docDong(rs) : null;
            }
        }
    }

    // Ghi một bản ghi chỉ số điện nước mới vào cơ sở dữ liệu.
    public boolean them(ChiSoDienNuoc duLieu) throws SQLException {
        // Chuẩn bị INSERT để thêm một dòng.
        String sql = "INSERT INTO ChiSoDienNuoc"
                + " (TenPhong, KyGhi, ChiSoDienCu, ChiSoDienMoi, ChiSoNuocCu, ChiSoNuocMoi, GhiChu, DonGiaDien, DonGiaNuoc)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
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

    // Ghi dữ liệu mới vào đúng bản ghi chỉ số điện nước đã chọn.
    public boolean sua(ChiSoDienNuoc duLieu) throws SQLException {
        // Chuẩn bị UPDATE để ghi giá trị mới.
        String sql = "UPDATE ChiSoDienNuoc SET TenPhong=?, KyGhi=?, ChiSoDienCu=?, ChiSoDienMoi=?, ChiSoNuocCu=?"
                + ", ChiSoNuocMoi=?, GhiChu=?, DonGiaDien=?, DonGiaNuoc=? WHERE MaChiSo=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Gắn các trường của đối tượng vào câu SQL.
            ghiDuLieu(ps, duLieu);
            // Tham số 10 nhận mã chỉ số.
            ps.setInt(10, duLieu.getMaChiSo());
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }

    // Gắn các giá trị của đối tượng vào tham số SQL theo đúng thứ tự.
    private void ghiDuLieu(PreparedStatement ps, ChiSoDienNuoc duLieu) throws SQLException {
        // Tham số 1 nhận số phòng.
        ps.setInt(1, duLieu.getTenPhong());
        // Tham số 2 nhận kỳ tháng.
        ps.setDate(2, Date.valueOf(duLieu.getKyGhi()));
        // Tham số 3 nhận chỉ số điện cũ.
        ps.setBigDecimal(3, duLieu.getChiSoDienCu());
        // Tham số 4 nhận chỉ số điện mới.
        ps.setBigDecimal(4, duLieu.getChiSoDienMoi());
        // Tham số 5 nhận chỉ số nước cũ.
        ps.setBigDecimal(5, duLieu.getChiSoNuocCu());
        // Tham số 6 nhận chỉ số nước mới.
        ps.setBigDecimal(6, duLieu.getChiSoNuocMoi());
        // Tham số 7 nhận ghi chú.
        ps.setString(7, duLieu.getGhiChu());
        // Tham số 8 nhận giá điện.
        ps.setBigDecimal(8, duLieu.getDonGiaDien());
        // Tham số 9 nhận giá nước.
        ps.setBigDecimal(9, duLieu.getDonGiaNuoc());
    }

    // Xóa bản ghi chỉ số điện nước theo khóa.
    public boolean xoa(int maChiSo) throws SQLException {
        // Chuẩn bị DELETE với điều kiện nhận diện đúng bản ghi.
        String sql = "DELETE FROM ChiSoDienNuoc WHERE MaChiSo=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận mã chỉ số.
            ps.setInt(1, maChiSo);
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }
}
