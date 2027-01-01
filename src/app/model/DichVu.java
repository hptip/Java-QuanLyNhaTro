package app.model;

// Dùng các lớp thư viện chuẩn của Java.
import java.math.BigDecimal;

// Mỗi đối tượng của lớp này lưu dữ liệu của một dịch vụ.
public class DichVu {
    // Mã dịch vụ dùng để nhận diện bản ghi.
    private int maDichVu;
    // Lưu tên dịch vụ của bản ghi.
    private String tenDichVu;
    // Đơn vị tính dùng khi nhập và hiển thị số lượng.
    private String donViTinh;
    // Lưu đơn giá của bản ghi.
    private BigDecimal donGia;
    // Lưu trạng thái của bản ghi.
    private String trangThai;

    // Hàm khởi tạo rỗng để có thể gán từng thuộc tính sau.
    public DichVu() {
    }

    // Hàm khởi tạo nhận sẵn các giá trị để tạo đối tượng.
    public DichVu(int maDichVu, String tenDichVu, String donViTinh,
            BigDecimal donGia, String trangThai) {
        // Gán mã dịch vụ nhận từ tham số vào thuộc tính.
        this.maDichVu = maDichVu;
        // Gán tên dịch vụ nhận từ tham số vào thuộc tính.
        this.tenDichVu = tenDichVu;
        // Gán đơn vị tính nhận từ tham số vào thuộc tính.
        this.donViTinh = donViTinh;
        // Gán đơn giá nhận từ tham số vào thuộc tính.
        this.donGia = donGia;
        // Gán trạng thái nhận từ tham số vào thuộc tính.
        this.trangThai = trangThai;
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

    // Getter trả về đơn giá đang lưu trong đối tượng.
    public BigDecimal getDonGia() {
        return donGia;
    }

    // Setter cập nhật đơn giá của đối tượng.
    public void setDonGia(BigDecimal donGia) {
        this.donGia = donGia;
    }

    // Getter trả về trạng thái đang lưu trong đối tượng.
    public String getTrangThai() {
        return trangThai;
    }

    // Setter cập nhật trạng thái của đối tượng.
    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    // Trả về tên dịch vụ và đơn vị để hiển thị đối tượng trong giao diện.
    @Override
    public String toString() {
        return tenDichVu + " (" + donViTinh + ")";
    }
}
