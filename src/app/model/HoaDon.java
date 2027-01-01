package app.model;
// Dùng các lớp thư viện chuẩn của Java.
import java.math.BigDecimal;
import java.time.LocalDate;
// Mỗi đối tượng của lớp này lưu dữ liệu của một hóa đơn.
public class HoaDon {
    // Ngày đầu tháng biểu diễn kỳ ghi điện nước hoặc hóa đơn.
    private LocalDate kyGhi;
    // Số nguyên nhận diện phòng trong cơ sở dữ liệu.
    private int tenPhong;
    // Tiền phòng dùng BigDecimal để giữ phần tiền chính xác.
    private BigDecimal tienPhong,
    // Tiền điện dùng BigDecimal để giữ phần tiền chính xác.
    tienDien,
    // Tiền nước dùng BigDecimal để giữ phần tiền chính xác.
    tienNuoc,
    // Tiền dịch vụ dùng BigDecimal để giữ phần tiền chính xác.
    tienDichVu;
    // Lưu trạng thái của bản ghi.
    private String trangThai;
    // Hàm khởi tạo rỗng để có thể gán từng thuộc tính sau.
    public HoaDon() {
    }
    // Getter trả về kỳ tháng đang lưu trong đối tượng.
    public LocalDate getKyGhi() {
        return kyGhi;
    }
    // Setter cập nhật kỳ tháng của đối tượng.
    public void setKyGhi(LocalDate giaTri) {
        kyGhi=giaTri;
    }
    // Getter trả về số phòng đang lưu trong đối tượng.
    public int getTenPhong() {
        return tenPhong;
    }
    // Setter cập nhật số phòng của đối tượng.
    public void setTenPhong(int giaTri) {
        tenPhong=giaTri;
    }
    // Getter trả về tiền phòng đang lưu trong đối tượng.
    public BigDecimal getTienPhong() {
        return tienPhong;
    }
    // Setter cập nhật tiền phòng của đối tượng.
    public void setTienPhong(BigDecimal giaTri) {
        tienPhong=giaTri;
    }
    // Getter trả về tiền điện đang lưu trong đối tượng.
    public BigDecimal getTienDien() {
        return tienDien;
    }
    // Setter cập nhật tiền điện của đối tượng.
    public void setTienDien(BigDecimal giaTri) {
        tienDien=giaTri;
    }
    // Getter trả về tiền nước đang lưu trong đối tượng.
    public BigDecimal getTienNuoc() {
        return tienNuoc;
    }
    // Setter cập nhật tiền nước của đối tượng.
    public void setTienNuoc(BigDecimal giaTri) {
        tienNuoc=giaTri;
    }
    // Getter trả về tiền dịch vụ đang lưu trong đối tượng.
    public BigDecimal getTienDichVu() {
        return tienDichVu;
    }
    // Setter cập nhật tiền dịch vụ của đối tượng.
    public void setTienDichVu(BigDecimal giaTri) {
        tienDichVu=giaTri;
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
