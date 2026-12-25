package app.model;
import java.time.LocalDate;
public class NguoiThue {
    private String cccd,
    hoTen,
    soDienThoai,
    gioiTinh;
    private LocalDate ngaySinh;
    public NguoiThue() {
    }
    public NguoiThue(String cccd,String hoTen,String soDienThoai,String gioiTinh,LocalDate ngaySinh) {
        this.cccd=cccd;
        this.hoTen=hoTen;
        this.soDienThoai=soDienThoai;
        this.gioiTinh=gioiTinh;
        this.ngaySinh=ngaySinh;
    }
    public String getCCCD() {
        return cccd;
    }
    public void setCCCD(String giaTri) {
        cccd=giaTri;
    }
    public String getHoTen() {
        return hoTen;
    }
    public void setHoTen(String giaTri) {
        hoTen=giaTri;
    }
    public String getSoDienThoai() {
        return soDienThoai;
    }
    public void setSoDienThoai(String giaTri) {
        soDienThoai=giaTri;
    }
    public String getGioiTinh() {
        return gioiTinh;
    }
    public void setGioiTinh(String giaTri) {
        gioiTinh=giaTri;
    }
    public LocalDate getNgaySinh() {
        return ngaySinh;
    }
    public void setNgaySinh(LocalDate giaTri) {
        ngaySinh=giaTri;
    }
    @Override public String toString() {
        return cccd+" - "+hoTen;
    }
}
