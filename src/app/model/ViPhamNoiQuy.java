package app.model;

import java.time.LocalDate;

public class ViPhamNoiQuy {
    private int maViPham;
    private String cccd;
    private int maNoiQuy;
    private LocalDate ngayViPham;
    private String moTa;

    public int getMaViPham() {
        return maViPham;
    }

    public void setMaViPham(int maViPham) {
        this.maViPham = maViPham;
    }

    public String getCCCD() {
        return cccd;
    }

    public void setCCCD(String cccd) {
        this.cccd = cccd;
    }

    public int getMaNoiQuy() {
        return maNoiQuy;
    }

    public void setMaNoiQuy(int maNoiQuy) {
        this.maNoiQuy = maNoiQuy;
    }

    public LocalDate getNgayViPham() {
        return ngayViPham;
    }

    public void setNgayViPham(LocalDate ngayViPham) {
        this.ngayViPham = ngayViPham;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }
}
