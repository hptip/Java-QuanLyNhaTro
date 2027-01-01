-- Cài đặt đầy đủ hoặc bổ sung các bảng còn thiếu, giữ dữ liệu đã có.
CREATE DATABASE IF NOT EXISTS quanlynhatro_demo CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE quanlynhatro_demo;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS taikhoan (
    ten_dn VARCHAR(30) PRIMARY KEY,
    salt VARCHAR(32) NOT NULL,
    mat_khau CHAR(64) NOT NULL,
    ho_ten VARCHAR(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tạo tài khoản đăng nhập mẫu khi chưa có tài khoản admin.
INSERT INTO taikhoan (ten_dn, salt, mat_khau, ho_ten)
SELECT 'admin', 'a1b2c3d4e5f6',
       SHA2(CONCAT('a1b2c3d4e5f6', '123456'), 256), 'Quản trị viên'
WHERE NOT EXISTS (SELECT 1 FROM taikhoan WHERE ten_dn = 'admin');

CREATE TABLE IF NOT EXISTS Phong (
    TenPhong INT PRIMARY KEY,
    GiaThue DECIMAL(18,0) NOT NULL,
    DienTich DECIMAL(8,2) NOT NULL,
    TrangThai VARCHAR(30) NOT NULL DEFAULT 'Đang sử dụng',
    CHECK (GiaThue >= 0 AND DienTich > 0),
    CHECK (TrangThai IN ('Đang sử dụng', 'Ngừng sử dụng'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS NguoiThue (
    CCCD VARCHAR(20) PRIMARY KEY,
    HoTen VARCHAR(100) NOT NULL,
    SoDienThoai VARCHAR(20) NOT NULL,
    GioiTinh VARCHAR(20) NOT NULL,
    NgaySinh DATE NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS HopDong (
    TenPhong INT NOT NULL,
    CCCD VARCHAR(20) NOT NULL,
    NgayBatDau DATE NOT NULL,
    NgayKetThuc DATE NOT NULL,
    TienDatCoc DECIMAL(18,0) NOT NULL,
    GiaThue DECIMAL(18,0) NOT NULL,
    TrangThai VARCHAR(30) NOT NULL DEFAULT 'Có hiệu lực',
    PRIMARY KEY (TenPhong, CCCD, NgayBatDau),
    CONSTRAINT fk_hopdong_phong FOREIGN KEY (TenPhong) REFERENCES Phong(TenPhong) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_hopdong_nguoithue FOREIGN KEY (CCCD) REFERENCES NguoiThue(CCCD) ON DELETE RESTRICT ON UPDATE CASCADE,
    CHECK (NgayKetThuc > NgayBatDau AND TienDatCoc >= 0 AND GiaThue >= 0),
    CHECK (TrangThai IN ('Có hiệu lực', 'Hết hiệu lực', 'Đã thanh lý'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS HoaDon (
    KyGhi DATE NOT NULL,
    TenPhong INT NOT NULL,
    TienPhong DECIMAL(18,0) NOT NULL DEFAULT 0,
    TienDien DECIMAL(18,0) NOT NULL DEFAULT 0,
    TienNuoc DECIMAL(18,0) NOT NULL DEFAULT 0,
    TienDichVu DECIMAL(18,0) NOT NULL DEFAULT 0,
    TrangThai VARCHAR(30) NOT NULL DEFAULT 'Chưa thanh toán',
    PRIMARY KEY (KyGhi, TenPhong),
    CONSTRAINT fk_hoadon_phong FOREIGN KEY (TenPhong) REFERENCES Phong(TenPhong) ON DELETE RESTRICT ON UPDATE CASCADE,
    CHECK (DAY(KyGhi) = 1),
    CHECK (TienPhong >= 0 AND TienDien >= 0 AND TienNuoc >= 0 AND TienDichVu >= 0),
    CHECK (TrangThai IN ('Chưa thanh toán', 'Đã thanh toán'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS SuCo (
    MaSuCo INT AUTO_INCREMENT PRIMARY KEY,
    TenPhong INT NOT NULL,
    LoaiSuCo VARCHAR(40) NOT NULL,
    NgayGhiNhan DATE NOT NULL,
    TrangThai VARCHAR(30) NOT NULL DEFAULT 'Chưa xử lý',
    MoTa VARCHAR(250),
    CONSTRAINT fk_suco_phong FOREIGN KEY (TenPhong) REFERENCES Phong(TenPhong) ON DELETE RESTRICT ON UPDATE CASCADE,
    CHECK (LoaiSuCo IN ('Điện', 'Nước', 'Khác')),
    CHECK (TrangThai IN ('Chưa xử lý', 'Đã xử lý'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS DichVu (
    MaDichVu INT AUTO_INCREMENT PRIMARY KEY,
    TenDichVu VARCHAR(80) NOT NULL UNIQUE,
    DonViTinh VARCHAR(30) NOT NULL,
    DonGia DECIMAL(18,0) NOT NULL,
    TrangThai VARCHAR(30) NOT NULL DEFAULT 'Đang phục vụ',
    CHECK (DonGia >= 0),
    CHECK (TrangThai IN ('Đang phục vụ', 'Ngừng phục vụ'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS SuDungDichVu (
    MaSuDung INT AUTO_INCREMENT PRIMARY KEY,
    TenPhong INT NOT NULL,
    MaDichVu INT NOT NULL,
    NgaySuDung DATE NOT NULL,
    SoLuong DECIMAL(10,2) NOT NULL,
    DonGiaApDung DECIMAL(18,0) NOT NULL,
    DonViTinhApDung VARCHAR(30) NOT NULL,
    CONSTRAINT fk_sudung_phong FOREIGN KEY (TenPhong) REFERENCES Phong(TenPhong) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_sudung_dichvu FOREIGN KEY (MaDichVu) REFERENCES DichVu(MaDichVu) ON DELETE RESTRICT ON UPDATE CASCADE,
    CHECK (SoLuong > 0 AND DonGiaApDung >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS LichXemTro (
    MaLichHen INT AUTO_INCREMENT PRIMARY KEY,
    NgayHen DATE NOT NULL,
    TenNguoiHen VARCHAR(100) NOT NULL,
    SoDienThoai VARCHAR(20) NOT NULL,
    MoTaYeuCau VARCHAR(500),
    INDEX idx_lichxemtro_ngay (NgayHen)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS Xe (
    MaXe INT AUTO_INCREMENT PRIMARY KEY,
    CCCD VARCHAR(20) NOT NULL,
    BienSo VARCHAR(20) NOT NULL UNIQUE,
    LoaiXe VARCHAR(40) NOT NULL,
    NgayDangKy DATE NOT NULL,
    GhiChu VARCHAR(200),
    CONSTRAINT fk_xe_nguoithue FOREIGN KEY (CCCD)
        REFERENCES NguoiThue(CCCD) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS NhaCungCap (
    MaNhaCungCap INT AUTO_INCREMENT PRIMARY KEY,
    TenNhaCungCap VARCHAR(100) NOT NULL UNIQUE,
    LoaiDichVu VARCHAR(50) NOT NULL,
    SoDienThoai VARCHAR(20) NOT NULL,
    DiaChi VARCHAR(200),
    TrangThai VARCHAR(30) NOT NULL,
    GhiChu VARCHAR(200),
    CHECK (TrangThai IN ('Đang hoạt động', 'Ngừng hoạt động'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS TaiSan (
    MaTaiSan INT AUTO_INCREMENT PRIMARY KEY,
    TenTaiSan VARCHAR(100) NOT NULL,
    ViTri VARCHAR(100) NOT NULL,
    SoLuong INT NOT NULL,
    TinhTrang VARCHAR(30) NOT NULL,
    GhiChu VARCHAR(200),
    CHECK (SoLuong > 0),
    CHECK (TinhTrang IN ('Tốt', 'Cần sửa', 'Hỏng', 'Ngừng sử dụng'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS NoiQuy (
    MaNoiQuy INT AUTO_INCREMENT PRIMARY KEY,
    TenNoiQuy VARCHAR(100) NOT NULL UNIQUE,
    NoiDung VARCHAR(500) NOT NULL,
    NgayBanHanh DATE NOT NULL,
    TrangThai VARCHAR(30) NOT NULL,
    CHECK (TrangThai IN ('Đang áp dụng', 'Ngừng áp dụng'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS ViPhamNoiQuy (
    MaViPham INT AUTO_INCREMENT PRIMARY KEY,
    CCCD VARCHAR(20) NOT NULL,
    MaNoiQuy INT NOT NULL,
    NgayViPham DATE NOT NULL,
    MoTa VARCHAR(300) NOT NULL,
    CONSTRAINT fk_vipham_nguoithue FOREIGN KEY (CCCD)
        REFERENCES NguoiThue(CCCD) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_vipham_noiquy FOREIGN KEY (MaNoiQuy)
        REFERENCES NoiQuy(MaNoiQuy) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS DonGiaDienNuoc (
    MaDonGia INT AUTO_INCREMENT PRIMARY KEY,
    KyGhi DATE NOT NULL UNIQUE,
    DonGiaDien DECIMAL(18,0) NOT NULL,
    DonGiaNuoc DECIMAL(18,0) NOT NULL,
    CHECK (DAY(KyGhi) = 1),
    CHECK (DonGiaDien >= 0 AND DonGiaNuoc >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS ChiSoDienNuoc (
    MaChiSo INT AUTO_INCREMENT PRIMARY KEY,
    TenPhong INT NOT NULL,
    KyGhi DATE NOT NULL,
    ChiSoDienCu DECIMAL(10,2) NOT NULL,
    ChiSoDienMoi DECIMAL(10,2) NOT NULL,
    ChiSoNuocCu DECIMAL(10,2) NOT NULL,
    ChiSoNuocMoi DECIMAL(10,2) NOT NULL,
    GhiChu VARCHAR(200),
    DonGiaDien DECIMAL(18,0) NOT NULL,
    DonGiaNuoc DECIMAL(18,0) NOT NULL,
    UNIQUE (TenPhong, KyGhi),
    CONSTRAINT fk_chiso_phong FOREIGN KEY (TenPhong)
        REFERENCES Phong(TenPhong) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_chiso_dongia FOREIGN KEY (KyGhi)
        REFERENCES DonGiaDienNuoc(KyGhi) ON DELETE RESTRICT,
    CHECK (DAY(KyGhi) = 1),
    CHECK (ChiSoDienCu >= 0 AND ChiSoDienMoi >= ChiSoDienCu),
    CHECK (ChiSoNuocCu >= 0 AND ChiSoNuocMoi >= ChiSoNuocCu),
    CHECK (DonGiaDien >= 0 AND DonGiaNuoc >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
