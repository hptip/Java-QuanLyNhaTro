package app.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ChiSoDienNuoc {
    private int maChiSo;
    private int tenPhong;
    private LocalDate kyGhi;
    private BigDecimal chiSoDienCu;
    private BigDecimal chiSoDienMoi;
    private BigDecimal chiSoNuocCu;
    private BigDecimal chiSoNuocMoi;
    private String ghiChu;
    private BigDecimal donGiaDien;
    private BigDecimal donGiaNuoc;

    public int getMaChiSo() {
        return maChiSo;
    }

    public void setMaChiSo(int maChiSo) {
        this.maChiSo = maChiSo;
    }

    public int getTenPhong() {
        return tenPhong;
    }

    public void setTenPhong(int tenPhong) {
        this.tenPhong = tenPhong;
    }

    public LocalDate getKyGhi() {
        return kyGhi;
    }

    public void setKyGhi(LocalDate kyGhi) {
        this.kyGhi = kyGhi;
    }

    public BigDecimal getChiSoDienCu() {
        return chiSoDienCu;
    }

    public void setChiSoDienCu(BigDecimal chiSoDienCu) {
        this.chiSoDienCu = chiSoDienCu;
    }

    public BigDecimal getChiSoDienMoi() {
        return chiSoDienMoi;
    }

    public void setChiSoDienMoi(BigDecimal chiSoDienMoi) {
        this.chiSoDienMoi = chiSoDienMoi;
    }

    public BigDecimal getChiSoNuocCu() {
        return chiSoNuocCu;
    }

    public void setChiSoNuocCu(BigDecimal chiSoNuocCu) {
        this.chiSoNuocCu = chiSoNuocCu;
    }

    public BigDecimal getChiSoNuocMoi() {
        return chiSoNuocMoi;
    }

    public void setChiSoNuocMoi(BigDecimal chiSoNuocMoi) {
        this.chiSoNuocMoi = chiSoNuocMoi;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public BigDecimal getDonGiaDien() {
        return donGiaDien;
    }

    public void setDonGiaDien(BigDecimal donGiaDien) {
        this.donGiaDien = donGiaDien;
    }

    public BigDecimal getDonGiaNuoc() {
        return donGiaNuoc;
    }

    public void setDonGiaNuoc(BigDecimal donGiaNuoc) {
        this.donGiaNuoc = donGiaNuoc;
    }

    public BigDecimal getTienDien() {
        return chiSoDienMoi.subtract(chiSoDienCu).multiply(donGiaDien)
                .setScale(0, java.math.RoundingMode.HALF_UP);
    }

    public BigDecimal getTienNuoc() {
        return chiSoNuocMoi.subtract(chiSoNuocCu).multiply(donGiaNuoc)
                .setScale(0, java.math.RoundingMode.HALF_UP);
    }
}
