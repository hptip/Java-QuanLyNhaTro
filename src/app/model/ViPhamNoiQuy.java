package app.model;

// Dùng các lớp thư viện chuẩn của Java.
import java.time.LocalDate;

// Mỗi đối tượng của lớp này lưu dữ liệu của một vi phạm nội quy.
public class ViPhamNoiQuy {
    // Mã vi phạm dùng để nhận diện bản ghi.
    private int maViPham;
    // CCCD dạng chuỗi để giữ đủ chữ số, kể cả số 0 đầu.
    private String cccd;
    // Mã nội quy dùng để nhận diện bản ghi.
    private int maNoiQuy;
    // Ngày vi phạm của bản ghi.
    private LocalDate ngayViPham;
    // Lưu mô tả của bản ghi.
    private String moTa;

    // Getter trả về mã vi phạm đang lưu trong đối tượng.
    public int getMaViPham() {
        return maViPham;
    }

    // Setter cập nhật mã vi phạm của đối tượng.
    public void setMaViPham(int maViPham) {
        this.maViPham = maViPham;
    }

    // Getter trả về số CCCD đang lưu trong đối tượng.
    public String getCCCD() {
        return cccd;
    }

    // Setter cập nhật số CCCD của đối tượng.
    public void setCCCD(String cccd) {
        this.cccd = cccd;
    }

    // Getter trả về mã nội quy đang lưu trong đối tượng.
    public int getMaNoiQuy() {
        return maNoiQuy;
    }

    // Setter cập nhật mã nội quy của đối tượng.
    public void setMaNoiQuy(int maNoiQuy) {
        this.maNoiQuy = maNoiQuy;
    }

    // Getter trả về ngày vi phạm đang lưu trong đối tượng.
    public LocalDate getNgayViPham() {
        return ngayViPham;
    }

    // Setter cập nhật ngày vi phạm của đối tượng.
    public void setNgayViPham(LocalDate ngayViPham) {
        this.ngayViPham = ngayViPham;
    }

    // Getter trả về mô tả đang lưu trong đối tượng.
    public String getMoTa() {
        return moTa;
    }

    // Setter cập nhật mô tả của đối tượng.
    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }
}
