package app.model;
// Dùng các lớp thư viện chuẩn của Java.
import java.time.LocalDate;
// Mỗi đối tượng của lớp này lưu dữ liệu của một người thuê.
public class NguoiThue {
    // CCCD dạng chuỗi để giữ đủ chữ số, kể cả số 0 đầu.
    private String cccd,
    // Lưu họ tên của bản ghi.
    hoTen,
    // Điện thoại lưu bằng chuỗi để giữ số 0 ở đầu.
    soDienThoai,
    // Lưu giới tính của bản ghi.
    gioiTinh;
    // Ngày sinh của bản ghi.
    private LocalDate ngaySinh;
    // Hàm khởi tạo rỗng để có thể gán từng thuộc tính sau.
    public NguoiThue() {
    }
    // Hàm khởi tạo nhận sẵn các giá trị để tạo đối tượng.
    public NguoiThue(String cccd,String hoTen,String soDienThoai,String gioiTinh,LocalDate ngaySinh) {
        // Gán số CCCD nhận từ tham số vào thuộc tính.
        this.cccd=cccd;
        // Gán họ tên nhận từ tham số vào thuộc tính.
        this.hoTen=hoTen;
        // Gán số điện thoại nhận từ tham số vào thuộc tính.
        this.soDienThoai=soDienThoai;
        // Gán giới tính nhận từ tham số vào thuộc tính.
        this.gioiTinh=gioiTinh;
        // Gán ngày sinh nhận từ tham số vào thuộc tính.
        this.ngaySinh=ngaySinh;
    }
    // Getter trả về số CCCD đang lưu trong đối tượng.
    public String getCCCD() {
        return cccd;
    }
    // Setter cập nhật số CCCD của đối tượng.
    public void setCCCD(String giaTri) {
        cccd=giaTri;
    }
    // Getter trả về họ tên đang lưu trong đối tượng.
    public String getHoTen() {
        return hoTen;
    }
    // Setter cập nhật họ tên của đối tượng.
    public void setHoTen(String giaTri) {
        hoTen=giaTri;
    }
    // Getter trả về số điện thoại đang lưu trong đối tượng.
    public String getSoDienThoai() {
        return soDienThoai;
    }
    // Setter cập nhật số điện thoại của đối tượng.
    public void setSoDienThoai(String giaTri) {
        soDienThoai=giaTri;
    }
    // Getter trả về giới tính đang lưu trong đối tượng.
    public String getGioiTinh() {
        return gioiTinh;
    }
    // Setter cập nhật giới tính của đối tượng.
    public void setGioiTinh(String giaTri) {
        gioiTinh=giaTri;
    }
    // Getter trả về ngày sinh đang lưu trong đối tượng.
    public LocalDate getNgaySinh() {
        return ngaySinh;
    }
    // Setter cập nhật ngày sinh của đối tượng.
    public void setNgaySinh(LocalDate giaTri) {
        ngaySinh=giaTri;
    }
    // Trả về họ tên và CCCD để hiển thị đối tượng trong giao diện.
    @Override public String toString() {
        return cccd+" - "+hoTen;
    }
}
