package app.model;

import java.time.LocalDate;

public class NoiQuy {
    private int maNoiQuy;
    private String tenNoiQuy;
    private String noiDung;
    private LocalDate ngayBanHanh;
    private String trangThai;

    public int getMaNoiQuy() {
        return maNoiQuy;
    }

    public void setMaNoiQuy(int maNoiQuy) {
        this.maNoiQuy = maNoiQuy;
    }

    public String getTenNoiQuy() {
        return tenNoiQuy;
    }

    public void setTenNoiQuy(String tenNoiQuy) {
        this.tenNoiQuy = tenNoiQuy;
    }

    public String getNoiDung() {
        return noiDung;
    }

    public void setNoiDung(String noiDung) {
        this.noiDung = noiDung;
    }

    public LocalDate getNgayBanHanh() {
        return ngayBanHanh;
    }

    public void setNgayBanHanh(LocalDate ngayBanHanh) {
        this.ngayBanHanh = ngayBanHanh;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    @Override
    public String toString() {
        return tenNoiQuy;
    }
}
