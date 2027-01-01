package app.model;

// Dùng các lớp thư viện chuẩn của Java.
import java.math.BigDecimal;
import java.time.LocalDate;

// Mỗi đối tượng của lớp này lưu dữ liệu của một chỉ số điện nước.
public class ChiSoDienNuoc {
    // Mã chỉ số dùng để nhận diện bản ghi.
    private int maChiSo;
    // Số nguyên nhận diện phòng trong cơ sở dữ liệu.
    private int tenPhong;
    // Ngày đầu tháng biểu diễn kỳ ghi điện nước hoặc hóa đơn.
    private LocalDate kyGhi;
    // Lưu chỉ số điện cũ của bản ghi.
    private BigDecimal chiSoDienCu;
    // Lưu chỉ số điện mới của bản ghi.
    private BigDecimal chiSoDienMoi;
    // Lưu chỉ số nước cũ của bản ghi.
    private BigDecimal chiSoNuocCu;
    // Lưu chỉ số nước mới của bản ghi.
    private BigDecimal chiSoNuocMoi;
    // Lưu ghi chú của bản ghi.
    private String ghiChu;
    // Lưu giá điện của bản ghi.
    private BigDecimal donGiaDien;
    // Lưu giá nước của bản ghi.
    private BigDecimal donGiaNuoc;

    // Getter trả về mã chỉ số đang lưu trong đối tượng.
    public int getMaChiSo() {
        return maChiSo;
    }

    // Setter cập nhật mã chỉ số của đối tượng.
    public void setMaChiSo(int maChiSo) {
        this.maChiSo = maChiSo;
    }

    // Getter trả về số phòng đang lưu trong đối tượng.
    public int getTenPhong() {
        return tenPhong;
    }

    // Setter cập nhật số phòng của đối tượng.
    public void setTenPhong(int tenPhong) {
        this.tenPhong = tenPhong;
    }

    // Getter trả về kỳ tháng đang lưu trong đối tượng.
    public LocalDate getKyGhi() {
        return kyGhi;
    }

    // Setter cập nhật kỳ tháng của đối tượng.
    public void setKyGhi(LocalDate kyGhi) {
        this.kyGhi = kyGhi;
    }

    // Getter trả về chỉ số điện cũ đang lưu trong đối tượng.
    public BigDecimal getChiSoDienCu() {
        return chiSoDienCu;
    }

    // Setter cập nhật chỉ số điện cũ của đối tượng.
    public void setChiSoDienCu(BigDecimal chiSoDienCu) {
        this.chiSoDienCu = chiSoDienCu;
    }

    // Getter trả về chỉ số điện mới đang lưu trong đối tượng.
    public BigDecimal getChiSoDienMoi() {
        return chiSoDienMoi;
    }

    // Setter cập nhật chỉ số điện mới của đối tượng.
    public void setChiSoDienMoi(BigDecimal chiSoDienMoi) {
        this.chiSoDienMoi = chiSoDienMoi;
    }

    // Getter trả về chỉ số nước cũ đang lưu trong đối tượng.
    public BigDecimal getChiSoNuocCu() {
        return chiSoNuocCu;
    }

    // Setter cập nhật chỉ số nước cũ của đối tượng.
    public void setChiSoNuocCu(BigDecimal chiSoNuocCu) {
        this.chiSoNuocCu = chiSoNuocCu;
    }

    // Getter trả về chỉ số nước mới đang lưu trong đối tượng.
    public BigDecimal getChiSoNuocMoi() {
        return chiSoNuocMoi;
    }

    // Setter cập nhật chỉ số nước mới của đối tượng.
    public void setChiSoNuocMoi(BigDecimal chiSoNuocMoi) {
        this.chiSoNuocMoi = chiSoNuocMoi;
    }

    // Getter trả về ghi chú đang lưu trong đối tượng.
    public String getGhiChu() {
        return ghiChu;
    }

    // Setter cập nhật ghi chú của đối tượng.
    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    // Getter trả về giá điện đang lưu trong đối tượng.
    public BigDecimal getDonGiaDien() {
        return donGiaDien;
    }

    // Setter cập nhật giá điện của đối tượng.
    public void setDonGiaDien(BigDecimal donGiaDien) {
        this.donGiaDien = donGiaDien;
    }

    // Getter trả về giá nước đang lưu trong đối tượng.
    public BigDecimal getDonGiaNuoc() {
        return donGiaNuoc;
    }

    // Setter cập nhật giá nước của đối tượng.
    public void setDonGiaNuoc(BigDecimal donGiaNuoc) {
        this.donGiaNuoc = donGiaNuoc;
    }

    // Tính tiền điện từ chênh lệch chỉ số nhân với đơn giá đã lưu.
    public BigDecimal getTienDien() {
        // Lấy chỉ số mới trừ chỉ số cũ để ra lượng sử dụng.
        return chiSoDienMoi.subtract(chiSoDienCu).multiply(donGiaDien)
                // Làm tròn kết quả đến đơn vị đồng.
                .setScale(0, java.math.RoundingMode.HALF_UP);
    }

    // Tính tiền nước từ chênh lệch chỉ số nhân với đơn giá đã lưu.
    public BigDecimal getTienNuoc() {
        // Lấy chỉ số mới trừ chỉ số cũ để ra lượng sử dụng.
        return chiSoNuocMoi.subtract(chiSoNuocCu).multiply(donGiaNuoc)
                // Làm tròn kết quả đến đơn vị đồng.
                .setScale(0, java.math.RoundingMode.HALF_UP);
    }
}
