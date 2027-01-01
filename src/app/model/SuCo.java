package app.model;
// Dùng các lớp thư viện chuẩn của Java.
import java.time.LocalDate;
// Mỗi đối tượng của lớp này lưu dữ liệu của một sự cố.
public class SuCo {
    // Mã sự cố dùng để nhận diện bản ghi.
    private int maSuCo,
    // Số nguyên nhận diện phòng trong cơ sở dữ liệu.
    tenPhong;
    // Lưu loại sự cố của bản ghi.
    private String loaiSuCo,
    // Lưu trạng thái của bản ghi.
    trangThai,
    // Lưu mô tả của bản ghi.
    moTa;
    // Ngày ghi nhận của bản ghi.
    private LocalDate ngayGhiNhan;
    // Hàm khởi tạo rỗng để có thể gán từng thuộc tính sau.
    public SuCo() {
    }
    // Getter trả về mã sự cố đang lưu trong đối tượng.
    public int getMaSuCo() {
        return maSuCo;
    }
    // Setter cập nhật mã sự cố của đối tượng.
    public void setMaSuCo(int giaTri) {
        maSuCo=giaTri;
    }
    // Getter trả về số phòng đang lưu trong đối tượng.
    public int getTenPhong() {
        return tenPhong;
    }
    // Setter cập nhật số phòng của đối tượng.
    public void setTenPhong(int giaTri) {
        tenPhong=giaTri;
    }
    // Getter trả về loại sự cố đang lưu trong đối tượng.
    public String getLoaiSuCo() {
        return loaiSuCo;
    }
    // Setter cập nhật loại sự cố của đối tượng.
    public void setLoaiSuCo(String giaTri) {
        loaiSuCo=giaTri;
    }
    // Getter trả về trạng thái đang lưu trong đối tượng.
    public String getTrangThai() {
        return trangThai;
    }
    // Setter cập nhật trạng thái của đối tượng.
    public void setTrangThai(String giaTri) {
        trangThai=giaTri;
    }
    // Getter trả về mô tả đang lưu trong đối tượng.
    public String getMoTa() {
        return moTa;
    }
    // Setter cập nhật mô tả của đối tượng.
    public void setMoTa(String giaTri) {
        moTa=giaTri;
    }
    // Getter trả về ngày ghi nhận đang lưu trong đối tượng.
    public LocalDate getNgayGhiNhan() {
        return ngayGhiNhan;
    }
    // Setter cập nhật ngày ghi nhận của đối tượng.
    public void setNgayGhiNhan(LocalDate giaTri) {
        ngayGhiNhan=giaTri;
    }
}
