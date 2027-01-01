package app.model;

// Dùng các lớp thư viện chuẩn của Java.
import java.time.LocalDate;

// Mỗi đối tượng của lớp này lưu dữ liệu của một nội quy.
public class NoiQuy {
    // Mã nội quy dùng để nhận diện bản ghi.
    private int maNoiQuy;
    // Lưu tên nội quy của bản ghi.
    private String tenNoiQuy;
    // Lưu nội dung của bản ghi.
    private String noiDung;
    // Ngày ban hành của bản ghi.
    private LocalDate ngayBanHanh;
    // Lưu trạng thái của bản ghi.
    private String trangThai;

    // Getter trả về mã nội quy đang lưu trong đối tượng.
    public int getMaNoiQuy() {
        return maNoiQuy;
    }

    // Setter cập nhật mã nội quy của đối tượng.
    public void setMaNoiQuy(int maNoiQuy) {
        this.maNoiQuy = maNoiQuy;
    }

    // Getter trả về tên nội quy đang lưu trong đối tượng.
    public String getTenNoiQuy() {
        return tenNoiQuy;
    }

    // Setter cập nhật tên nội quy của đối tượng.
    public void setTenNoiQuy(String tenNoiQuy) {
        this.tenNoiQuy = tenNoiQuy;
    }

    // Getter trả về nội dung đang lưu trong đối tượng.
    public String getNoiDung() {
        return noiDung;
    }

    // Setter cập nhật nội dung của đối tượng.
    public void setNoiDung(String noiDung) {
        this.noiDung = noiDung;
    }

    // Getter trả về ngày ban hành đang lưu trong đối tượng.
    public LocalDate getNgayBanHanh() {
        return ngayBanHanh;
    }

    // Setter cập nhật ngày ban hành của đối tượng.
    public void setNgayBanHanh(LocalDate ngayBanHanh) {
        this.ngayBanHanh = ngayBanHanh;
    }

    // Getter trả về trạng thái đang lưu trong đối tượng.
    public String getTrangThai() {
        return trangThai;
    }

    // Setter cập nhật trạng thái của đối tượng.
    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    // Trả về tên nội quy để hiển thị đối tượng trong giao diện.
    @Override
    public String toString() {
        return tenNoiQuy;
    }
}
