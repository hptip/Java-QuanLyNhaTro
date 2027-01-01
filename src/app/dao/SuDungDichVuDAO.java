package app.dao;

// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.db.DBConnect;
import app.model.SuDungDichVu;
// Dùng các lớp thư viện chuẩn của Java.
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// DAO thực hiện các thao tác SQL cho lượt sử dụng dịch vụ.
public class SuDungDichVuDAO {

    // Tìm lượt sử dụng dịch vụ theo từ khóa rồi trả về danh sách.
    public List<SuDungDichVu> timKiem(String tuKhoa) throws SQLException {
        // Chuẩn bị câu SELECT để lấy dữ liệu.
        String sql = "SELECT sd.*, dv.TenDichVu, sd.DonViTinhApDung AS DonViTinh FROM SuDungDichVu sd"
                // Nối bảng liên quan để lấy thêm thông tin cần hiển thị.
                + " JOIN DichVu dv ON dv.MaDichVu=sd.MaDichVu"
                // Tìm từ khóa trong các cột được nối bằng điều kiện OR.
                + " WHERE CAST(sd.TenPhong AS CHAR) LIKE ? OR dv.TenDichVu LIKE ?"
                + " OR CAST(sd.NgaySuDung AS CHAR) LIKE ?"
                // Sắp xếp kết quả trước khi hiển thị.
                + " ORDER BY sd.NgaySuDung DESC, sd.MaSuDung DESC";
        // Khởi tạo danh sách sẽ chứa kết quả truy vấn.
        List<SuDungDichVu> danhSachSuDung = new ArrayList<>();

        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Hai dấu phần trăm cho phép từ khóa xuất hiện ở bất kỳ vị trí nào.
            String tuKhoaTim = "%" + tuKhoa + "%";
            // Dùng từ khóa để tìm theo số phòng.
            ps.setString(1, tuKhoaTim);
            // Dùng từ khóa để tìm theo tên dịch vụ.
            ps.setString(2, tuKhoaTim);
            // Dùng từ khóa để tìm theo ngày sử dụng.
            ps.setString(3, tuKhoaTim);

            // Thực thi SELECT và nhận các dòng trong ResultSet.
            try (ResultSet rs = ps.executeQuery()) {
                // Chuyển sang từng dòng và dừng khi hết kết quả.
                while (rs.next()) {
                    // Tạo đối tượng để nhận dữ liệu của dòng hiện tại.
                    SuDungDichVu suDung = new SuDungDichVu();
                    // Đọc mã lượt sử dụng từ dòng SQL vào đối tượng Java.
                    suDung.setMaSuDung(rs.getInt("MaSuDung"));
                    // Đọc số phòng từ dòng SQL vào đối tượng Java.
                    suDung.setTenPhong(rs.getInt("TenPhong"));
                    // Đọc mã dịch vụ từ dòng SQL vào đối tượng Java.
                    suDung.setMaDichVu(rs.getInt("MaDichVu"));
                    // Đọc tên dịch vụ từ dòng SQL vào đối tượng Java.
                    suDung.setTenDichVu(rs.getString("TenDichVu"));
                    // Đọc đơn vị tính từ dòng SQL vào đối tượng Java.
                    suDung.setDonViTinh(rs.getString("DonViTinh"));
                    // Đọc ngày sử dụng từ SQL rồi đổi sang LocalDate.
                    suDung.setNgaySuDung(rs.getDate("NgaySuDung").toLocalDate());
                    // Đọc số lượng từ dòng SQL vào đối tượng Java.
                    suDung.setSoLuong(rs.getBigDecimal("SoLuong"));
                    // Đọc đơn giá đã áp dụng từ dòng SQL vào đối tượng Java.
                    suDung.setDonGiaApDung(rs.getBigDecimal("DonGiaApDung"));
                    // Thêm đối tượng của dòng vừa đọc vào danh sách kết quả.
                    danhSachSuDung.add(suDung);
                }
            }
        }
        // Trả danh sách đã đọc để form đưa lên bảng.
        return danhSachSuDung;
    }

    // Dùng lại cách tìm kiếm với từ khóa rỗng để lấy toàn bộ.
    public List<SuDungDichVu> layTatCa() throws SQLException {
        // Từ khóa rỗng khớp mọi bản ghi có trường tìm kiếm.
        return timKiem("");
    }

    // Lấy giá và đơn vị hiện tại của dịch vụ đang phục vụ rồi lưu vào lượt mới.
    public boolean them(SuDungDichVu suDung) throws SQLException {
        // Chuẩn bị câu SELECT để lấy dữ liệu.
        String sqlGia = "SELECT DonGia, DonViTinh FROM DichVu"
                // Giới hạn các dòng được xử lý bằng điều kiện sau WHERE.
                + " WHERE MaDichVu=? AND TrangThai='Đang phục vụ'";
        // Chuẩn bị INSERT để thêm một dòng.
        String sqlThem = "INSERT INTO SuDungDichVu"
                + " (TenPhong, MaDichVu, NgaySuDung, SoLuong, DonGiaApDung, DonViTinhApDung)"
                + " VALUES (?, ?, ?, ?, ?, ?)";

        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement psGia = conn.prepareStatement(sqlGia)) {
            // Tham số 1 nhận mã dịch vụ.
            psGia.setInt(1, suDung.getMaDichVu());
            BigDecimal donGia;
            String donViTinh;
            // Thực thi SELECT và nhận các dòng trong ResultSet.
            try (ResultSet rs = psGia.executeQuery()) {
                // Xử lý trường hợp truy vấn không có dòng.
                if (!rs.next()) {
                    throw new SQLException("Dịch vụ không tồn tại hoặc đã ngừng phục vụ.");
                }
                donGia = rs.getBigDecimal("DonGia");
                donViTinh = rs.getString("DonViTinh");
            }

            // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
            try (PreparedStatement psThem = conn.prepareStatement(sqlThem)) {
                // Tham số 1 nhận số phòng.
                psThem.setInt(1, suDung.getTenPhong());
                // Tham số 2 nhận mã dịch vụ.
                psThem.setInt(2, suDung.getMaDichVu());
                // Tham số 3 nhận ngày sử dụng.
                psThem.setDate(3, java.sql.Date.valueOf(suDung.getNgaySuDung()));
                // Tham số 4 nhận số lượng.
                psThem.setBigDecimal(4, suDung.getSoLuong());
                // Tham số 5 nhận đơn giá.
                psThem.setBigDecimal(5, donGia);
                // Tham số 6 nhận đơn vị tính.
                psThem.setString(6, donViTinh);
                // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
                return psThem.executeUpdate() > 0;
            }
        }
    }

    // Cập nhật lượt sử dụng theo mã lượt, gồm cả giá và đơn vị áp dụng.
    public boolean sua(SuDungDichVu suDung) throws SQLException {
        // Chuẩn bị UPDATE để ghi giá trị mới.
        String sql = "UPDATE SuDungDichVu SET TenPhong=?, MaDichVu=?, NgaySuDung=?,"
                + " SoLuong=?, DonGiaApDung=?, DonViTinhApDung=? WHERE MaSuDung=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận số phòng.
            ps.setInt(1, suDung.getTenPhong());
            // Tham số 2 nhận mã dịch vụ.
            ps.setInt(2, suDung.getMaDichVu());
            // Tham số 3 nhận ngày sử dụng.
            ps.setDate(3, java.sql.Date.valueOf(suDung.getNgaySuDung()));
            // Tham số 4 nhận số lượng.
            ps.setBigDecimal(4, suDung.getSoLuong());
            // Tham số 5 nhận đơn giá đã áp dụng.
            ps.setBigDecimal(5, suDung.getDonGiaApDung());
            // Tham số 6 nhận đơn vị tính.
            ps.setString(6, suDung.getDonViTinh());
            // Tham số 7 nhận mã lượt sử dụng.
            ps.setInt(7, suDung.getMaSuDung());
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }

    // Xóa bản ghi lượt sử dụng dịch vụ theo khóa.
    public boolean xoa(int maSuDung) throws SQLException {
        // Chuẩn bị DELETE với điều kiện nhận diện đúng bản ghi.
        String sql = "DELETE FROM SuDungDichVu WHERE MaSuDung=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận mã lượt sử dụng.
            ps.setInt(1, maSuDung);
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }

}
