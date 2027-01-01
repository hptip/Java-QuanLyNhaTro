package app.model;

// Dùng các lớp thư viện chuẩn của Java.
import java.math.BigDecimal;
import java.time.LocalDate;

// Mỗi đối tượng của lớp này lưu dữ liệu của một đơn giá điện nước.
public class DonGiaDienNuoc {
    // Mã đơn giá dùng để nhận diện bản ghi.
    private int maDonGia;
    // Ngày đầu tháng biểu diễn kỳ ghi điện nước hoặc hóa đơn.
    private LocalDate kyGhi;
    // Lưu giá điện của bản ghi.
    private BigDecimal donGiaDien;
    // Lưu giá nước của bản ghi.
    private BigDecimal donGiaNuoc;

    // Getter trả về mã đơn giá đang lưu trong đối tượng.
    public int getMaDonGia() {
        return maDonGia;
    }

    // Setter cập nhật mã đơn giá của đối tượng.
    public void setMaDonGia(int maDonGia) {
        this.maDonGia = maDonGia;
    }

    // Getter trả về kỳ tháng đang lưu trong đối tượng.
    public LocalDate getKyGhi() {
        return kyGhi;
    }

    // Setter cập nhật kỳ tháng của đối tượng.
    public void setKyGhi(LocalDate kyGhi) {
        this.kyGhi = kyGhi;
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
}
