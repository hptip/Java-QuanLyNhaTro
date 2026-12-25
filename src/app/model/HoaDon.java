package app.model;
import java.math.BigDecimal;
import java.time.LocalDate;
public class HoaDon {
    private LocalDate kyGhi;
    private int tenPhong;
    private BigDecimal tienPhong,
    tienDien,
    tienNuoc,
    tienDichVu;
    private String trangThai;
    public HoaDon() {
    }
    public LocalDate getKyGhi() {
        return kyGhi;
    }
    public void setKyGhi(LocalDate giaTri) {
        kyGhi=giaTri;
    }
    public int getTenPhong() {
        return tenPhong;
    }
    public void setTenPhong(int giaTri) {
        tenPhong=giaTri;
    }
    public BigDecimal getTienPhong() {
        return tienPhong;
    }
    public void setTienPhong(BigDecimal giaTri) {
        tienPhong=giaTri;
    }
    public BigDecimal getTienDien() {
        return tienDien;
    }
    public void setTienDien(BigDecimal giaTri) {
        tienDien=giaTri;
    }
    public BigDecimal getTienNuoc() {
        return tienNuoc;
    }
    public void setTienNuoc(BigDecimal giaTri) {
        tienNuoc=giaTri;
    }
    public BigDecimal getTienDichVu() {
        return tienDichVu;
    }
    public void setTienDichVu(BigDecimal giaTri) {
        tienDichVu=giaTri;
    }
    public String getTrangThai() {
        return trangThai;
    }
    public void setTrangThai(String giaTri) {
        trangThai=giaTri;
    }
}
