package app.model;

// Dùng các lớp thư viện chuẩn của Java.
import java.math.BigDecimal;
import java.time.LocalDate;

// Mỗi đối tượng của lớp này lưu dữ liệu của một lượt sử dụng dịch vụ.
public class SuDungDichVu {
    // Mã lượt sử dụng dùng để nhận diện bản ghi.
    private int maSuDung;
    // Số nguyên nhận diện phòng trong cơ sở dữ liệu.
    private int tenPhong;
    // Mã dịch vụ dùng để nhận diện bản ghi.
    private int maDichVu;
    // Lưu tên dịch vụ của bản ghi.
    private String tenDichVu;
    // Đơn vị tính dùng khi nhập và hiển thị số lượng.
    private String donViTinh;
    // Ngày sử dụng của bản ghi.
    private LocalDate ngaySuDung;
    // Lưu số lượng của bản ghi.
    private BigDecimal soLuong;
    // Đơn giá được lưu tại thời điểm ghi lượt sử dụng.
    private BigDecimal donGiaApDung;

    // Hàm khởi tạo rỗng để có thể gán từng thuộc tính sau.
    public SuDungDichVu() {
    }

    // Getter trả về mã lượt sử dụng đang lưu trong đối tượng.
    public int getMaSuDung() {
        return maSuDung;
    }

    // Setter cập nhật mã lượt sử dụng của đối tượng.
    public void setMaSuDung(int maSuDung) {
        this.maSuDung = maSuDung;
    }

    // Getter trả về số phòng đang lưu trong đối tượng.
    public int getTenPhong() {
        return tenPhong;
    }

    // Setter cập nhật số phòng của đối tượng.
    public void setTenPhong(int tenPhong) {
        this.tenPhong = tenPhong;
    }

    // Getter trả về mã dịch vụ đang lưu trong đối tượng.
    public int getMaDichVu() {
        return maDichVu;
    }

    // Setter cập nhật mã dịch vụ của đối tượng.
    public void setMaDichVu(int maDichVu) {
        this.maDichVu = maDichVu;
    }

    // Getter trả về tên dịch vụ đang lưu trong đối tượng.
    public String getTenDichVu() {
        return tenDichVu;
    }

    // Setter cập nhật tên dịch vụ của đối tượng.
    public void setTenDichVu(String tenDichVu) {
        this.tenDichVu = tenDichVu;
    }

    // Getter trả về đơn vị tính đang lưu trong đối tượng.
    public String getDonViTinh() {
        return donViTinh;
    }

    // Setter cập nhật đơn vị tính của đối tượng.
    public void setDonViTinh(String donViTinh) {
        this.donViTinh = donViTinh;
    }

    // Getter trả về ngày sử dụng đang lưu trong đối tượng.
    public LocalDate getNgaySuDung() {
        return ngaySuDung;
    }

    // Setter cập nhật ngày sử dụng của đối tượng.
    public void setNgaySuDung(LocalDate ngaySuDung) {
        this.ngaySuDung = ngaySuDung;
    }

    // Getter trả về số lượng đang lưu trong đối tượng.
    public BigDecimal getSoLuong() {
        return soLuong;
    }

    // Setter cập nhật số lượng của đối tượng.
    public void setSoLuong(BigDecimal soLuong) {
        this.soLuong = soLuong;
    }

    // Getter trả về đơn giá đã áp dụng đang lưu trong đối tượng.
    public BigDecimal getDonGiaApDung() {
        return donGiaApDung;
    }

    // Setter cập nhật đơn giá đã áp dụng của đối tượng.
    public void setDonGiaApDung(BigDecimal donGiaApDung) {
        this.donGiaApDung = donGiaApDung;
    }
}
