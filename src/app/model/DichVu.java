package app.model;

import java.math.BigDecimal;

public class DichVu {
    private int maDichVu;
    private String tenDichVu;
    private String donViTinh;
    private BigDecimal donGia;
    private String trangThai;

    public DichVu() {
    }

    public DichVu(int maDichVu, String tenDichVu, String donViTinh,
            BigDecimal donGia, String trangThai) {
        this.maDichVu = maDichVu;
        this.tenDichVu = tenDichVu;
        this.donViTinh = donViTinh;
        this.donGia = donGia;
        this.trangThai = trangThai;
    }

    public int getMaDichVu() {
        return maDichVu;
    }

    public void setMaDichVu(int maDichVu) {
        this.maDichVu = maDichVu;
    }

    public String getTenDichVu() {
        return tenDichVu;
    }

    public void setTenDichVu(String tenDichVu) {
        this.tenDichVu = tenDichVu;
    }

    public String getDonViTinh() {
        return donViTinh;
    }

    public void setDonViTinh(String donViTinh) {
        this.donViTinh = donViTinh;
    }

    public BigDecimal getDonGia() {
        return donGia;
    }

    public void setDonGia(BigDecimal donGia) {
        this.donGia = donGia;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    @Override
    public String toString() {
        return tenDichVu + " (" + donViTinh + ")";
    }
}
