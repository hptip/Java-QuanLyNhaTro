package app.model;
import java.math.BigDecimal;
public class Phong {
    private int tenPhong;
    private BigDecimal giaThue,
    dienTich;
    private String trangThai;
    public Phong() {
    }
    public Phong(int tenPhong, BigDecimal giaThue, BigDecimal dienTich, String trangThai) {
        this.tenPhong=tenPhong;
        this.giaThue=giaThue;
        this.dienTich=dienTich;
        this.trangThai=trangThai;
    }
    public int getTenPhong() {
        return tenPhong;
    }
    public void setTenPhong(int giaTri) {
        tenPhong=giaTri;
    }
    public BigDecimal getGiaThue() {
        return giaThue;
    }
    public void setGiaThue(BigDecimal giaTri) {
        giaThue=giaTri;
    }
    public BigDecimal getDienTich() {
        return dienTich;
    }
    public void setDienTich(BigDecimal giaTri) {
        dienTich=giaTri;
    }
    public String getTrangThai() {
        return trangThai;
    }
    public void setTrangThai(String giaTri) {
        trangThai=giaTri;
    }
    @Override public String toString() {
        return String.valueOf(tenPhong);
    }
}
