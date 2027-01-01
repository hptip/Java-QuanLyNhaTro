package app.model;
// Dùng các lớp thư viện chuẩn của Java.
import java.math.BigDecimal;
// Mỗi đối tượng của lớp này lưu dữ liệu của một phòng.
public class Phong {
    // Số nguyên nhận diện phòng trong cơ sở dữ liệu.
    private int tenPhong;
    // Lưu giá thuê của bản ghi.
    private BigDecimal giaThue,
    // Lưu diện tích của bản ghi.
    dienTich;
    // Lưu trạng thái của bản ghi.
    private String trangThai;
    // Hàm khởi tạo rỗng để có thể gán từng thuộc tính sau.
    public Phong() {
    }
    // Hàm khởi tạo nhận sẵn các giá trị để tạo đối tượng.
    public Phong(int tenPhong, BigDecimal giaThue, BigDecimal dienTich, String trangThai) {
        // Gán số phòng nhận từ tham số vào thuộc tính.
        this.tenPhong=tenPhong;
        // Gán giá thuê nhận từ tham số vào thuộc tính.
        this.giaThue=giaThue;
        // Gán diện tích nhận từ tham số vào thuộc tính.
        this.dienTich=dienTich;
        // Gán trạng thái nhận từ tham số vào thuộc tính.
        this.trangThai=trangThai;
    }
    // Getter trả về số phòng đang lưu trong đối tượng.
    public int getTenPhong() {
        return tenPhong;
    }
    // Setter cập nhật số phòng của đối tượng.
    public void setTenPhong(int giaTri) {
        tenPhong=giaTri;
    }
    // Getter trả về giá thuê đang lưu trong đối tượng.
    public BigDecimal getGiaThue() {
        return giaThue;
    }
    // Setter cập nhật giá thuê của đối tượng.
    public void setGiaThue(BigDecimal giaTri) {
        giaThue=giaTri;
    }
    // Getter trả về diện tích đang lưu trong đối tượng.
    public BigDecimal getDienTich() {
        return dienTich;
    }
    // Setter cập nhật diện tích của đối tượng.
    public void setDienTich(BigDecimal giaTri) {
        dienTich=giaTri;
    }
    // Getter trả về trạng thái đang lưu trong đối tượng.
    public String getTrangThai() {
        return trangThai;
    }
    // Setter cập nhật trạng thái của đối tượng.
    public void setTrangThai(String giaTri) {
        trangThai=giaTri;
    }
    // Trả về số phòng để hiển thị đối tượng trong giao diện.
    @Override public String toString() {
        return String.valueOf(tenPhong);
    }
}
