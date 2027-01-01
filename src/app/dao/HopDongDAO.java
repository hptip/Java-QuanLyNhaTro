package app.dao;

// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.db.DBConnect;
import app.model.HopDong;
// Dùng các lớp thư viện chuẩn của Java.
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// DAO thực hiện các thao tác SQL cho hợp đồng.
public class HopDongDAO {

    // Chuyển một dòng kết quả SQL thành một đối tượng hợp đồng.
    private HopDong docDong(ResultSet rs) throws SQLException {
        // Tạo đối tượng để nhận dữ liệu của dòng hiện tại.
        HopDong hopDong = new HopDong();
        // Đọc số phòng từ dòng SQL vào đối tượng Java.
        hopDong.setTenPhong(rs.getInt("TenPhong"));
        // Đọc số CCCD từ dòng SQL vào đối tượng Java.
        hopDong.setCCCD(rs.getString("CCCD"));
        // Đọc ngày bắt đầu từ SQL rồi đổi sang LocalDate.
        hopDong.setNgayBatDau(rs.getDate("NgayBatDau").toLocalDate());
        // Đọc ngày kết thúc từ SQL rồi đổi sang LocalDate.
        hopDong.setNgayKetThuc(rs.getDate("NgayKetThuc").toLocalDate());
        // Đọc tiền đặt cọc từ dòng SQL vào đối tượng Java.
        hopDong.setTienDatCoc(rs.getBigDecimal("TienDatCoc"));
        // Đọc giá thuê từ dòng SQL vào đối tượng Java.
        hopDong.setGiaThue(rs.getBigDecimal("GiaThue"));
        // Đọc trạng thái từ dòng SQL vào đối tượng Java.
        hopDong.setTrangThai(rs.getString("TrangThai"));
        return hopDong;
    }

    // Cập nhật hợp đồng hết hạn trước khi tải danh sách theo từ khóa.
    public List<HopDong> timKiem(String tuKhoa) throws SQLException {
        // Chuẩn bị câu SELECT để lấy dữ liệu.
        String sql = "SELECT * FROM HopDong"
                // Tìm từ khóa trong các cột được nối bằng điều kiện OR.
                + " WHERE CAST(TenPhong AS CHAR) LIKE ? OR CCCD LIKE ?"
                + " OR TrangThai LIKE ? ORDER BY NgayBatDau DESC";
        // Khởi tạo danh sách sẽ chứa kết quả truy vấn.
        List<HopDong> danhSachHopDong = new ArrayList<>();

        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Dùng Statement cho câu SQL cố định, không nhận tham số.
             Statement stmt = conn.createStatement()) {
            // Chuyển hợp đồng đã qua ngày kết thúc sang hết hiệu lực.
            String capNhatTrangThai = "UPDATE HopDong"
                    + " SET TrangThai='Hết hiệu lực'"
                    // Giới hạn các dòng được xử lý bằng điều kiện sau WHERE.
                    + " WHERE TrangThai='Có hiệu lực'"
                    + " AND NgayKetThuc<CURRENT_DATE";
            // Ghi trạng thái hết hiệu lực trước khi đọc danh sách.
            stmt.executeUpdate(capNhatTrangThai);

            // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                // Hai dấu phần trăm cho phép từ khóa xuất hiện ở bất kỳ vị trí nào.
                String tuKhoaTim = "%" + tuKhoa + "%";
                // Dùng từ khóa để tìm theo số phòng.
                ps.setString(1, tuKhoaTim);
                // Dùng từ khóa để tìm theo số CCCD.
                ps.setString(2, tuKhoaTim);
                // Dùng từ khóa để tìm theo trạng thái.
                ps.setString(3, tuKhoaTim);

                // Thực thi SELECT và nhận các dòng trong ResultSet.
                try (ResultSet rs = ps.executeQuery()) {
                    // Chuyển sang từng dòng và dừng khi hết kết quả.
                    while (rs.next()) {
                        // Thêm đối tượng của dòng vừa đọc vào danh sách kết quả.
                        danhSachHopDong.add(docDong(rs));
                    }
                }
            }
        }
        // Trả danh sách đã đọc để form đưa lên bảng.
        return danhSachHopDong;
    }

    // Dùng lại cách tìm kiếm với từ khóa rỗng để lấy toàn bộ.
    public List<HopDong> layTatCa() throws SQLException {
        // Từ khóa rỗng khớp mọi bản ghi có trường tìm kiếm.
        return timKiem("");
    }

    // Ghi một bản ghi hợp đồng mới vào cơ sở dữ liệu.
    public boolean them(HopDong hopDong) throws SQLException {
        // Kiểm tra điều kiện chồng thời gian trước khi ghi hợp đồng.
        kiemTraChong(hopDong, false, 0, null, null);
        // Chuẩn bị INSERT để thêm một dòng.
        String sql = "INSERT INTO HopDong VALUES (?, ?, ?, ?, ?, ?, ?)";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Gắn các trường của đối tượng vào câu SQL.
            ghiDuLieu(ps, hopDong);
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }

    // Ghi dữ liệu mới vào đúng bản ghi hợp đồng đã chọn.
    public boolean sua(HopDong hopDong, int phongCu, String cccdCu,
            LocalDate batDauCu) throws SQLException {
        // Kiểm tra điều kiện chồng thời gian trước khi ghi hợp đồng.
        kiemTraChong(hopDong, true, phongCu, cccdCu, batDauCu);
        // Chuẩn bị UPDATE để ghi giá trị mới.
        String sql = "UPDATE HopDong SET TenPhong=?, CCCD=?, NgayBatDau=?,"
                + " NgayKetThuc=?, TienDatCoc=?, GiaThue=?, TrangThai=?"
                // Giới hạn các dòng được xử lý bằng điều kiện sau WHERE.
                + " WHERE TenPhong=? AND CCCD=? AND NgayBatDau=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Gắn các trường của đối tượng vào câu SQL.
            ghiDuLieu(ps, hopDong);
            // Tham số 8 nhận số phòng trước khi sửa.
            ps.setInt(8, phongCu);
            // Tham số 9 nhận CCCD trước khi sửa.
            ps.setString(9, cccdCu);
            // Tham số 10 nhận ngày bắt đầu trước khi sửa.
            ps.setDate(10, java.sql.Date.valueOf(batDauCu));
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }

    // Gắn các giá trị của đối tượng vào tham số SQL theo đúng thứ tự.
    private void ghiDuLieu(PreparedStatement ps, HopDong hopDong)
            throws SQLException {
        // Tham số 1 nhận số phòng.
        ps.setInt(1, hopDong.getTenPhong());
        // Tham số 2 nhận số CCCD.
        ps.setString(2, hopDong.getCCCD());
        // Tham số 3 nhận ngày bắt đầu.
        ps.setDate(3, java.sql.Date.valueOf(hopDong.getNgayBatDau()));
        // Tham số 4 nhận ngày kết thúc.
        ps.setDate(4, java.sql.Date.valueOf(hopDong.getNgayKetThuc()));
        // Tham số 5 nhận tiền đặt cọc.
        ps.setBigDecimal(5, hopDong.getTienDatCoc());
        // Tham số 6 nhận giá thuê.
        ps.setBigDecimal(6, hopDong.getGiaThue());
        // Tham số 7 nhận trạng thái.
        ps.setString(7, hopDong.getTrangThai());
    }

    // Chặn hợp đồng trùng khoảng thời gian của cùng người trong cùng phòng.
    private void kiemTraChong(HopDong hopDong, boolean dangSua, int phongCu,
            String cccdCu, LocalDate batDauCu) throws SQLException {
        // Đếm các bản ghi thỏa điều kiện để kiểm tra có bị trùng.
        String sql = "SELECT COUNT(*) FROM HopDong"
                // Giới hạn các dòng được xử lý bằng điều kiện sau WHERE.
                + " WHERE TenPhong=? AND CCCD=?"
                // Ngày đầu cũ không sau ngày cuối mới và ngày cuối cũ không trước ngày đầu mới.
                + " AND NgayBatDau<=? AND NgayKetThuc>=?";
        // Nếu đang sửa, dùng các giá trị khóa cũ để loại dòng hiện tại.
        if (dangSua) {
            // Loại hợp đồng đang sửa khỏi phép so trùng.
            sql += " AND NOT (TenPhong=? AND CCCD=? AND NgayBatDau=?)";
        }

        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận số phòng.
            ps.setInt(1, hopDong.getTenPhong());
            // Tham số 2 nhận số CCCD.
            ps.setString(2, hopDong.getCCCD());
            // Tham số 3 nhận ngày kết thúc.
            ps.setDate(3, java.sql.Date.valueOf(hopDong.getNgayKetThuc()));
            // Tham số 4 nhận ngày bắt đầu.
            ps.setDate(4, java.sql.Date.valueOf(hopDong.getNgayBatDau()));
            // Nếu đang sửa, dùng các giá trị khóa cũ để loại dòng hiện tại.
            if (dangSua) {
                // Tham số 5 nhận số phòng trước khi sửa.
                ps.setInt(5, phongCu);
                // Tham số 6 nhận CCCD trước khi sửa.
                ps.setString(6, cccdCu);
                // Tham số 7 nhận ngày bắt đầu trước khi sửa.
                ps.setDate(7, java.sql.Date.valueOf(batDauCu));
            }

            // Thực thi SELECT và nhận các dòng trong ResultSet.
            try (ResultSet rs = ps.executeQuery()) {
                // Chuyển đến dòng kết quả của phép tính tổng hoặc đếm.
                rs.next();
                // Có ít nhất một hợp đồng chồng ngày thì từ chối lưu.
                if (rs.getInt(1) > 0) {
                    throw new SQLException(
                            "Người thuê đã có hợp đồng chồng thời gian trong phòng này.");
                }
            }
        }
    }

    // Xóa bản ghi hợp đồng theo khóa.
    public boolean xoa(int soPhong, String cccd, LocalDate ngayBatDau)
            throws SQLException {
        // Chuẩn bị DELETE với điều kiện nhận diện đúng bản ghi.
        String sql = "DELETE FROM HopDong"
                // Giới hạn các dòng được xử lý bằng điều kiện sau WHERE.
                + " WHERE TenPhong=? AND CCCD=? AND NgayBatDau=?";
        // Mở kết nối trong try-with-resources để tự đóng sau khi dùng.
        try (Connection conn = DBConnect.getConnection();
             // Tạo câu lệnh ràng buộc tham số thay vì ghép dữ liệu nhập vào SQL.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tham số 1 nhận số phòng.
            ps.setInt(1, soPhong);
            // Tham số 2 nhận số CCCD.
            ps.setString(2, cccd);
            // Tham số 3 nhận ngày bắt đầu.
            ps.setDate(3, java.sql.Date.valueOf(ngayBatDau));
            // Báo thành công khi cơ sở dữ liệu có ít nhất một dòng bị tác động.
            return ps.executeUpdate() > 0;
        }
    }
}
