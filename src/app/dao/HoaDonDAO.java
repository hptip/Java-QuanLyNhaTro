package app.dao;

// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.db.DBConnect;
import app.model.ChiSoDienNuoc;
import app.model.HoaDon;
// Dùng các lớp thư viện chuẩn của Java.
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// DAO thực hiện các thao tác SQL cho hóa đơn.
public class HoaDonDAO {
    // Đối tượng DAO để làm việc với dữ liệu chỉ số điện nước.
    private final ChiSoDienNuocDAO chiSoDienNuocDAO = new ChiSoDienNuocDAO();

    // Cộng chi phí các lượt sử dụng đúng phòng và đúng tháng.
    public BigDecimal tinhTienDichVu(int tenPhong, LocalDate kyGhi)
            throws SQLException {
        // Cộng số lượng nhân đơn giá đã áp dụng. Tổng rỗng được đổi thành 0.
        String sql = "SELECT COALESCE(SUM(SoLuong * DonGiaApDung), 0) AS TongTien"
                // Lọc đúng phòng, từ đầu kỳ đến trước ngày đầu tháng sau.
                + " FROM SuDungDichVu WHERE TenPhong=? AND NgaySuDung>=? AND NgaySuDung<?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận số phòng.
            ps.setInt(1, tenPhong);
            // Tham số 2 nhận kỳ tháng.
            ps.setDate(2, java.sql.Date.valueOf(kyGhi));
            // Tham số 3 nhận ngày đầu tháng kế tiếp.
            ps.setDate(3, java.sql.Date.valueOf(kyGhi.plusMonths(1)));
            // Thực thi SELECT và nhận các dòng trong ResultSet.
            try (ResultSet rs = ps.executeQuery()) {
                // Chuyển đến dòng kết quả của phép tính tổng hoặc đếm.
                rs.next();
                // Trả về tổng tiền dịch vụ lấy từ kết quả SQL.
                return rs.getBigDecimal("TongTien");
            }
        }
    }

    // Chuyển một dòng kết quả SQL thành một đối tượng hóa đơn.
    private HoaDon docDong(ResultSet rs) throws SQLException {
        // Tạo đối tượng để nhận dữ liệu của dòng hiện tại.
        HoaDon hoaDon = new HoaDon();
        // Đọc kỳ tháng từ SQL rồi đổi sang LocalDate.
        hoaDon.setKyGhi(rs.getDate("KyGhi").toLocalDate());
        // Đọc số phòng từ dòng SQL vào đối tượng Java.
        hoaDon.setTenPhong(rs.getInt("TenPhong"));
        // Đọc tiền phòng từ dòng SQL vào đối tượng Java.
        hoaDon.setTienPhong(rs.getBigDecimal("TienPhong"));
        // Đọc tiền điện từ dòng SQL vào đối tượng Java.
        hoaDon.setTienDien(rs.getBigDecimal("TienDien"));
        // Đọc tiền nước từ dòng SQL vào đối tượng Java.
        hoaDon.setTienNuoc(rs.getBigDecimal("TienNuoc"));
        // Đọc tiền dịch vụ từ dòng SQL vào đối tượng Java.
        hoaDon.setTienDichVu(rs.getBigDecimal("TienDichVu"));
        // Đọc trạng thái từ dòng SQL vào đối tượng Java.
        hoaDon.setTrangThai(rs.getString("TrangThai"));
        return hoaDon;
    }

    // Tìm hóa đơn theo từ khóa rồi trả về danh sách.
    public List<HoaDon> timKiem(String tuKhoa) throws SQLException {
        // Chuẩn bị câu SELECT để lấy dữ liệu.
        String sql = "SELECT * FROM HoaDon"
                // Tìm từ khóa trong các cột được nối bằng điều kiện OR.
                + " WHERE CAST(TenPhong AS CHAR) LIKE ?"
                + " OR CAST(KyGhi AS CHAR) LIKE ? ORDER BY KyGhi DESC, TenPhong";
        // Khởi tạo danh sách sẽ chứa kết quả truy vấn.
        List<HoaDon> danhSachHoaDon = new ArrayList<>();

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

            // Thực thi SELECT và nhận các dòng trong ResultSet.
            try (ResultSet rs = ps.executeQuery()) {
                // Chuyển sang từng dòng và dừng khi hết kết quả.
                while (rs.next()) {
                    // Thêm đối tượng của dòng vừa đọc vào danh sách kết quả.
                    danhSachHoaDon.add(docDong(rs));
                }
            }
        }
        // Trả danh sách đã đọc để form đưa lên bảng.
        return danhSachHoaDon;
    }

    // Dùng lại cách tìm kiếm với từ khóa rỗng để lấy toàn bộ.
    public List<HoaDon> layTatCa() throws SQLException {
        // Từ khóa rỗng khớp mọi bản ghi có trường tìm kiếm.
        return timKiem("");
    }

    // Kiểm tra chỉ số của phòng và kỳ rồi ghi hóa đơn mới.
    public boolean them(HoaDon hoaDon) throws SQLException {
        // Tính các khoản tự động trước khi ghi hóa đơn.
        capNhatTienTuDong(hoaDon, null, 0);
        // Chuẩn bị INSERT để thêm một dòng.
        String sql = "INSERT INTO HoaDon VALUES (?, ?, ?, ?, ?, ?, ?)";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Gắn các trường của đối tượng vào câu SQL.
            ghiDuLieu(ps, hoaDon);
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }

    // Tính lại các khoản tự động rồi sửa hóa đơn theo khóa cũ.
    public boolean sua(HoaDon hoaDon, LocalDate kyGhiBanDau, int soPhongBanDau)
            throws SQLException {
        // Tính các khoản tự động trước khi ghi hóa đơn.
        capNhatTienTuDong(hoaDon, kyGhiBanDau, soPhongBanDau);
        // Chuẩn bị UPDATE để ghi giá trị mới.
        String sql = "UPDATE HoaDon SET KyGhi=?, TenPhong=?, TienPhong=?,"
                + " TienDien=?, TienNuoc=?, TienDichVu=?, TrangThai=?"
                // Giới hạn các dòng được xử lý bằng điều kiện sau WHERE.
                + " WHERE KyGhi=? AND TenPhong=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Gắn các trường của đối tượng vào câu SQL.
            ghiDuLieu(ps, hoaDon);
            // Tham số 8 nhận kỳ tháng trước khi sửa.
            ps.setDate(8, java.sql.Date.valueOf(kyGhiBanDau));
            // Tham số 9 nhận số phòng trước khi sửa.
            ps.setInt(9, soPhongBanDau);
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }

    // Tính lại điện, nước và dịch vụ từ dữ liệu thực tế trước khi lưu hóa đơn.
    private void capNhatTienTuDong(HoaDon hoaDon, LocalDate kyGhiBanDau, int soPhongBanDau)
            throws SQLException {
        LocalDate kyGhi = hoaDon.getKyGhi();
        int tenPhong = hoaDon.getTenPhong();
        // Lấy bản chốt bằng đúng số phòng và kỳ tháng.
        ChiSoDienNuoc chiSo = chiSoDienNuocDAO.layTheoKy(tenPhong, kyGhi);
        if (chiSo != null) {
            // Lấy số tiền từ bản chốt đã có đơn giá áp dụng.
            hoaDon.setTienDien(chiSo.getTienDien());
            // Lấy số tiền từ bản chốt đã có đơn giá áp dụng.
            hoaDon.setTienNuoc(chiSo.getTienNuoc());
        // Chỉ đọc lại số tiền cũ khi phòng và kỳ của hóa đơn giữ nguyên.
        } else if (kyGhi.equals(kyGhiBanDau) && tenPhong == soPhongBanDau) {
            // Hóa đơn cũ có thể được lập trước khi có bảng chỉ số.
            giuTienDienNuocCu(hoaDon);
        } else {
            throw new SQLException("Chưa có chỉ số điện nước của phòng " + tenPhong
                    + " trong kỳ " + kyGhi.getMonthValue() + "/" + kyGhi.getYear() + ".");
        }
        // Tính tổng lượt sử dụng của đúng phòng trong kỳ.
        hoaDon.setTienDichVu(tinhTienDichVu(tenPhong, kyGhi));
    }

    // Đọc lại tiền điện nước đã lưu của hóa đơn cũ cùng phòng và kỳ.
    private void giuTienDienNuocCu(HoaDon hoaDon) throws SQLException {
        // Chuẩn bị câu SELECT để lấy dữ liệu.
        String sql = "SELECT TienDien, TienNuoc FROM HoaDon WHERE KyGhi=? AND TenPhong=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận kỳ tháng.
            ps.setDate(1, java.sql.Date.valueOf(hoaDon.getKyGhi()));
            // Tham số 2 nhận số phòng.
            ps.setInt(2, hoaDon.getTenPhong());
            // Thực thi SELECT và nhận các dòng trong ResultSet.
            try (ResultSet rs = ps.executeQuery()) {
                // Xử lý trường hợp truy vấn không có dòng.
                if (!rs.next()) {
                    throw new SQLException("Không tìm thấy hóa đơn cần sửa.");
                }
                // Đọc tiền điện từ dòng SQL vào đối tượng Java.
                hoaDon.setTienDien(rs.getBigDecimal("TienDien"));
                // Đọc tiền nước từ dòng SQL vào đối tượng Java.
                hoaDon.setTienNuoc(rs.getBigDecimal("TienNuoc"));
            }
        }
    }

    // Gắn các giá trị của đối tượng vào tham số SQL theo đúng thứ tự.
    private void ghiDuLieu(PreparedStatement ps, HoaDon hoaDon)
            throws SQLException {
        // Tham số 1 nhận kỳ tháng.
        ps.setDate(1, java.sql.Date.valueOf(hoaDon.getKyGhi()));
        // Tham số 2 nhận số phòng.
        ps.setInt(2, hoaDon.getTenPhong());
        // Tham số 3 nhận tiền phòng.
        ps.setBigDecimal(3, hoaDon.getTienPhong());
        // Tham số 4 nhận tiền điện.
        ps.setBigDecimal(4, hoaDon.getTienDien());
        // Tham số 5 nhận tiền nước.
        ps.setBigDecimal(5, hoaDon.getTienNuoc());
        // Tham số 6 nhận tiền dịch vụ.
        ps.setBigDecimal(6, hoaDon.getTienDichVu());
        // Tham số 7 nhận trạng thái.
        ps.setString(7, hoaDon.getTrangThai());
    }

    // Xóa bản ghi hóa đơn theo khóa.
    public boolean xoa(LocalDate kyGhi, int soPhong) throws SQLException {
        // Chuẩn bị DELETE với điều kiện nhận diện đúng bản ghi.
        String sql = "DELETE FROM HoaDon WHERE KyGhi=? AND TenPhong=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận kỳ tháng.
            ps.setDate(1, java.sql.Date.valueOf(kyGhi));
            // Tham số 2 nhận số phòng.
            ps.setInt(2, soPhong);
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }
}
