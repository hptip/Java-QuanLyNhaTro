package app.model;

// Dùng các lớp thư viện chuẩn của Java.
import java.time.LocalDate;

// Mỗi đối tượng của lớp này lưu dữ liệu của một xe.
public class Xe {
    // Mã xe dùng để nhận diện bản ghi.
    private int maXe;
    // CCCD dạng chuỗi để giữ đủ chữ số, kể cả số 0 đầu.
    private String cccd;
    // Lưu biển số của bản ghi.
    private String bienSo;
    // Lưu loại xe của bản ghi.
    private String loaiXe;
    // Ngày đăng ký của bản ghi.
    private LocalDate ngayDangKy;
    // Lưu ghi chú của bản ghi.
    private String ghiChu;

    // Getter trả về mã xe đang lưu trong đối tượng.
    public int getMaXe() {
        return maXe;
    }

    // Setter cập nhật mã xe của đối tượng.
    public void setMaXe(int maXe) {
        this.maXe = maXe;
    }

    // Getter trả về số CCCD đang lưu trong đối tượng.
    public String getCCCD() {
        return cccd;
    }

    // Setter cập nhật số CCCD của đối tượng.
    public void setCCCD(String cccd) {
        this.cccd = cccd;
    }

    // Getter trả về biển số đang lưu trong đối tượng.
    public String getBienSo() {
        return bienSo;
    }

    // Setter cập nhật biển số của đối tượng.
    public void setBienSo(String bienSo) {
        this.bienSo = bienSo;
    }

    // Getter trả về loại xe đang lưu trong đối tượng.
    public String getLoaiXe() {
        return loaiXe;
    }

    // Setter cập nhật loại xe của đối tượng.
    public void setLoaiXe(String loaiXe) {
        this.loaiXe = loaiXe;
    }

    // Getter trả về ngày đăng ký đang lưu trong đối tượng.
    public LocalDate getNgayDangKy() {
        return ngayDangKy;
    }

    // Setter cập nhật ngày đăng ký của đối tượng.
    public void setNgayDangKy(LocalDate ngayDangKy) {
        this.ngayDangKy = ngayDangKy;
    }

    // Getter trả về ghi chú đang lưu trong đối tượng.
    public String getGhiChu() {
        return ghiChu;
    }

    // Setter cập nhật ghi chú của đối tượng.
    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }
}
