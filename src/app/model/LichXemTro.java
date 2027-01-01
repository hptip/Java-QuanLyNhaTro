package app.model;

import java.time.LocalDate;

public class LichXemTro {
    private int maLichHen;
    private LocalDate ngayHen;
    private String tenNguoiHen;
    private String soDienThoai;
    private String moTaYeuCau;

    public int getMaLichHen() {
        return maLichHen;
    }

    public void setMaLichHen(int maLichHen) {
        this.maLichHen = maLichHen;
    }

    public LocalDate getNgayHen() {
        return ngayHen;
    }

    public void setNgayHen(LocalDate ngayHen) {
        this.ngayHen = ngayHen;
    }

    public String getTenNguoiHen() {
        return tenNguoiHen;
    }

    public void setTenNguoiHen(String tenNguoiHen) {
        this.tenNguoiHen = tenNguoiHen;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getMoTaYeuCau() {
        return moTaYeuCau;
    }

    public void setMoTaYeuCau(String moTaYeuCau) {
        this.moTaYeuCau = moTaYeuCau;
    }
}
