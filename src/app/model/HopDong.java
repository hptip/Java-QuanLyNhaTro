package app.model;
import java.math.BigDecimal;
import java.time.LocalDate;
public class HopDong {
    private int tenPhong;
    private String cccd,
    trangThai;
    private LocalDate ngayBatDau,
    ngayKetThuc;
    private BigDecimal tienDatCoc,
    giaThue;
    public HopDong() {
    }
    public int getTenPhong() {
        return tenPhong;
    }
    public void setTenPhong(int giaTri) {
        tenPhong=giaTri;
    }
    public String getCCCD() {
        return cccd;
    }
    public void setCCCD(String giaTri) {
        cccd=giaTri;
    }
    public LocalDate getNgayBatDau() {
        return ngayBatDau;
    }
    public void setNgayBatDau(LocalDate giaTri) {
        ngayBatDau=giaTri;
    }
    public LocalDate getNgayKetThuc() {
        return ngayKetThuc;
    }
    public void setNgayKetThuc(LocalDate giaTri) {
        ngayKetThuc=giaTri;
    }
    public BigDecimal getTienDatCoc() {
        return tienDatCoc;
    }
    public void setTienDatCoc(BigDecimal giaTri) {
        tienDatCoc=giaTri;
    }
    public BigDecimal getGiaThue() {
        return giaThue;
    }
    public void setGiaThue(BigDecimal giaTri) {
        giaThue=giaTri;
    }
    public String getTrangThai() {
        return trangThai;
    }
    public void setTrangThai(String giaTri) {
        trangThai=giaTri;
    }
}
