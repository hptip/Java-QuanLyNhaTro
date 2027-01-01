package app.model;

// Dùng các lớp thư viện chuẩn của Java.
import java.time.LocalDate;

// Mỗi đối tượng của lớp này lưu dữ liệu của một lịch xem trọ.
public class LichXemTro {
    // Mã lịch hẹn dùng để nhận diện bản ghi.
    private int maLichHen;
    // Ngày hẹn, dùng LocalDate vì chỉ cần ngày.
    private LocalDate ngayHen;
    // Lưu tên người hẹn của bản ghi.
    private String tenNguoiHen;
    // Điện thoại lưu bằng chuỗi để giữ số 0 ở đầu.
    private String soDienThoai;
    // Lưu mô tả yêu cầu của bản ghi.
    private String moTaYeuCau;

    // Getter trả về mã lịch hẹn đang lưu trong đối tượng.
    public int getMaLichHen() {
        return maLichHen;
    }

    // Setter cập nhật mã lịch hẹn của đối tượng.
    public void setMaLichHen(int maLichHen) {
        this.maLichHen = maLichHen;
    }

    // Getter trả về ngày hẹn đang lưu trong đối tượng.
    public LocalDate getNgayHen() {
        return ngayHen;
    }

    // Setter cập nhật ngày hẹn của đối tượng.
    public void setNgayHen(LocalDate ngayHen) {
        this.ngayHen = ngayHen;
    }

    // Getter trả về tên người hẹn đang lưu trong đối tượng.
    public String getTenNguoiHen() {
        return tenNguoiHen;
    }

    // Setter cập nhật tên người hẹn của đối tượng.
    public void setTenNguoiHen(String tenNguoiHen) {
        this.tenNguoiHen = tenNguoiHen;
    }

    // Getter trả về số điện thoại đang lưu trong đối tượng.
    public String getSoDienThoai() {
        return soDienThoai;
    }

    // Setter cập nhật số điện thoại của đối tượng.
    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    // Getter trả về mô tả yêu cầu đang lưu trong đối tượng.
    public String getMoTaYeuCau() {
        return moTaYeuCau;
    }

    // Setter cập nhật mô tả yêu cầu của đối tượng.
    public void setMoTaYeuCau(String moTaYeuCau) {
        this.moTaYeuCau = moTaYeuCau;
    }
}
