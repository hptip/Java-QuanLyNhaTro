package app.model;
import java.time.LocalDate;
public class SuCo {
    private int maSuCo,
    tenPhong;
    private String loaiSuCo,
    trangThai,
    moTa;
    private LocalDate ngayGhiNhan;
    public SuCo() {
    }
    public int getMaSuCo() {
        return maSuCo;
    }
    public void setMaSuCo(int giaTri) {
        maSuCo=giaTri;
    }
    public int getTenPhong() {
        return tenPhong;
    }
    public void setTenPhong(int giaTri) {
        tenPhong=giaTri;
    }
    public String getLoaiSuCo() {
        return loaiSuCo;
    }
    public void setLoaiSuCo(String giaTri) {
        loaiSuCo=giaTri;
    }
    public String getTrangThai() {
        return trangThai;
    }
    public void setTrangThai(String giaTri) {
        trangThai=giaTri;
    }
    public String getMoTa() {
        return moTa;
    }
    public void setMoTa(String giaTri) {
        moTa=giaTri;
    }
    public LocalDate getNgayGhiNhan() {
        return ngayGhiNhan;
    }
    public void setNgayGhiNhan(LocalDate giaTri) {
        ngayGhiNhan=giaTri;
    }
}
