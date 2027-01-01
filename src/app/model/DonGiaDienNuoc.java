package app.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DonGiaDienNuoc {
    private int maDonGia;
    private LocalDate kyGhi;
    private BigDecimal donGiaDien;
    private BigDecimal donGiaNuoc;

    public int getMaDonGia() {
        return maDonGia;
    }

    public void setMaDonGia(int maDonGia) {
        this.maDonGia = maDonGia;
    }

    public LocalDate getKyGhi() {
        return kyGhi;
    }

    public void setKyGhi(LocalDate kyGhi) {
        this.kyGhi = kyGhi;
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
}
