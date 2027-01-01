package app.model;
// Dùng các lớp thư viện chuẩn của Java.
import java.math.BigDecimal;
import java.time.LocalDate;
// Mỗi đối tượng của lớp này lưu dữ liệu của một hợp đồng.
public class HopDong {
    // Số nguyên nhận diện phòng trong cơ sở dữ liệu.
    private int tenPhong;
    // CCCD dạng chuỗi để giữ đủ chữ số, kể cả số 0 đầu.
    private String cccd,
    // Lưu trạng thái của bản ghi.
    trangThai;
    // Ngày bắt đầu của bản ghi.
    private LocalDate ngayBatDau,
    // Ngày kết thúc của bản ghi.
    ngayKetThuc;
    // Tiền đặt cọc dùng BigDecimal để giữ phần tiền chính xác.
    private BigDecimal tienDatCoc,
    // Lưu giá thuê của bản ghi.
    giaThue;
    // Hàm khởi tạo rỗng để có thể gán từng thuộc tính sau.
    public HopDong() {
    }
    // Getter trả về số phòng đang lưu trong đối tượng.
    public int getTenPhong() {
        return tenPhong;
    }
    // Setter cập nhật số phòng của đối tượng.
    public void setTenPhong(int giaTri) {
        tenPhong=giaTri;
    }
    // Getter trả về số CCCD đang lưu trong đối tượng.
    public String getCCCD() {
        return cccd;
    }
    // Setter cập nhật số CCCD của đối tượng.
    public void setCCCD(String giaTri) {
        cccd=giaTri;
    }
    // Getter trả về ngày bắt đầu đang lưu trong đối tượng.
    public LocalDate getNgayBatDau() {
        return ngayBatDau;
    }
    // Setter cập nhật ngày bắt đầu của đối tượng.
    public void setNgayBatDau(LocalDate giaTri) {
        ngayBatDau=giaTri;
    }
    // Getter trả về ngày kết thúc đang lưu trong đối tượng.
    public LocalDate getNgayKetThuc() {
        return ngayKetThuc;
    }
    // Setter cập nhật ngày kết thúc của đối tượng.
    public void setNgayKetThuc(LocalDate giaTri) {
        ngayKetThuc=giaTri;
    }
    // Getter trả về tiền đặt cọc đang lưu trong đối tượng.
    public BigDecimal getTienDatCoc() {
        return tienDatCoc;
    }
    // Setter cập nhật tiền đặt cọc của đối tượng.
    public void setTienDatCoc(BigDecimal giaTri) {
        tienDatCoc=giaTri;
    }
    // Getter trả về giá thuê đang lưu trong đối tượng.
    public BigDecimal getGiaThue() {
        return giaThue;
    }
    // Setter cập nhật giá thuê của đối tượng.
    public void setGiaThue(BigDecimal giaTri) {
        giaThue=giaTri;
    }
    // Getter trả về trạng thái đang lưu trong đối tượng.
    public String getTrangThai() {
        return trangThai;
    }
    // Setter cập nhật trạng thái của đối tượng.
    public void setTrangThai(String giaTri) {
        trangThai=giaTri;
    }
}
