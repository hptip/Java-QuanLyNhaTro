CREATE DATABASE IF NOT EXISTS quanlynhatro_demo CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE quanlynhatro_demo;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS taikhoan (
    ten_dn VARCHAR(30) PRIMARY KEY,
    salt VARCHAR(32) NOT NULL,
    mat_khau CHAR(64) NOT NULL,
    ho_ten VARCHAR(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO taikhoan (ten_dn, salt, mat_khau, ho_ten)
VALUES ('admin', 'a1b2c3d4e5f6',
        SHA2(CONCAT('a1b2c3d4e5f6', '123456'), 256), 'Quản trị viên')
ON DUPLICATE KEY UPDATE
    salt = VALUES(salt),
    mat_khau = VALUES(mat_khau),
    ho_ten = VALUES(ho_ten);

-- Schema mới: chạy trên database trống. Không giữ các bảng CRUD cũ.
DROP TABLE IF EXISTS SuDungDichVu;
DROP TABLE IF EXISTS DichVu;
DROP TABLE IF EXISTS SuCo;
DROP TABLE IF EXISTS HoaDon;
DROP TABLE IF EXISTS HopDong;
DROP TABLE IF EXISTS NguoiThue;
DROP TABLE IF EXISTS Phong;

CREATE TABLE Phong (
    TenPhong INT PRIMARY KEY,
    GiaThue DECIMAL(18,0) NOT NULL,
    DienTich DECIMAL(8,2) NOT NULL,
    TrangThai VARCHAR(30) NOT NULL DEFAULT 'Đang sử dụng',
    CHECK (GiaThue >= 0 AND DienTich > 0),
    CHECK (TrangThai IN ('Đang sử dụng', 'Ngừng sử dụng'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE NguoiThue (
    CCCD VARCHAR(20) PRIMARY KEY,
    HoTen VARCHAR(100) NOT NULL,
    SoDienThoai VARCHAR(20) NOT NULL,
    GioiTinh VARCHAR(20) NOT NULL,
    NgaySinh DATE NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE HopDong (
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

CREATE TABLE HoaDon (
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

CREATE TABLE SuCo (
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

CREATE TABLE DichVu (
    MaDichVu INT AUTO_INCREMENT PRIMARY KEY,
    TenDichVu VARCHAR(80) NOT NULL UNIQUE,
    DonViTinh VARCHAR(30) NOT NULL,
    DonGia DECIMAL(18,0) NOT NULL,
    TrangThai VARCHAR(30) NOT NULL DEFAULT 'Đang phục vụ',
    CHECK (DonGia >= 0),
    CHECK (TrangThai IN ('Đang phục vụ', 'Ngừng phục vụ'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE SuDungDichVu (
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

INSERT INTO DichVu (TenDichVu, DonViTinh, DonGia, TrangThai) VALUES
('Internet', 'tháng', 150000, 'Đang phục vụ'),
('Máy giặt', 'lượt', 20000, 'Đang phục vụ');

INSERT INTO Phong (TenPhong,GiaThue,DienTich,TrangThai) VALUES
(101,3500000,22.50,'Đang sử dụng'),(102,3800000,25.00,'Đang sử dụng'),
(103,3200000,20.00,'Đang sử dụng'),(201,4500000,30.00,'Đang sử dụng'),
(202,4200000,28.00,'Đang sử dụng'),(203,3000000,18.50,'Ngừng sử dụng');

INSERT INTO NguoiThue (CCCD,HoTen,SoDienThoai,GioiTinh,NgaySinh) VALUES
('079205014628','Nguyễn Minh Anh','0903124786','Nữ','2005-04-18'),
('079198023517','Trần Quốc Bảo','0918246307','Nam','1998-11-02'),
('079201036842','Lê Thị Thu Hà','0987651420','Nữ','2001-07-23'),
('079196008351','Phạm Đức Long','0934125876','Nam','1996-02-14'),
('079203017926','Võ Ngọc Mai','0976351824','Nữ','2003-09-09'),
('079199025473','Đặng Thành Nam','0908765123','Nam','1999-12-30');

INSERT INTO HopDong (TenPhong,CCCD,NgayBatDau,NgayKetThuc,TienDatCoc,GiaThue,TrangThai) VALUES
(101,'079205014628','2026-01-01','2026-12-31',3500000,3500000,'Có hiệu lực'),
(102,'079198023517','2025-10-15','2026-10-14',3800000,3800000,'Có hiệu lực'),
(103,'079201036842','2026-03-01','2027-02-28',3200000,3200000,'Có hiệu lực'),
(201,'079196008351','2025-06-01','2026-12-31',4500000,4500000,'Có hiệu lực'),
(201,'079203017926','2025-06-01','2026-12-31',4500000,4500000,'Có hiệu lực'),
(202,'079199025473','2026-02-01','2027-01-31',4200000,4200000,'Có hiệu lực');

INSERT INTO HoaDon (KyGhi,TenPhong,TienPhong,TienDien,TienNuoc,TienDichVu,TrangThai) VALUES
('2026-06-01',101,3500000,286000,85000,190000,'Đã thanh toán'),
('2026-06-01',102,3800000,412000,120000,170000,'Chưa thanh toán'),
('2026-06-01',103,3200000,198000,65000,0,'Đã thanh toán'),
('2026-06-01',201,4500000,530000,160000,150000,'Chưa thanh toán'),
('2026-06-01',202,4200000,354000,105000,0,'Đã thanh toán');

INSERT INTO SuCo (TenPhong,LoaiSuCo,NgayGhiNhan,TrangThai,MoTa) VALUES
(102,'Nước','2026-06-04','Đã xử lý','Vòi lavabo rò nước, đã thay gioăng.'),
(201,'Điện','2026-06-08','Chưa xử lý','Ổ cắm cạnh cửa sổ chập chờn.'),
(101,'Khác','2026-06-10','Đã xử lý','Khóa cửa phòng bị kẹt, đã căn chỉnh.'),
(202,'Nước','2026-06-12','Chưa xử lý','Áp lực nước vòi sen yếu.');

INSERT INTO SuDungDichVu (TenPhong,MaDichVu,NgaySuDung,SoLuong,DonGiaApDung,DonViTinhApDung) VALUES
(101,1,'2026-06-01',1,150000,'tháng'),(101,2,'2026-06-05',2,20000,'lượt'),
(102,1,'2026-06-01',1,150000,'tháng'),(102,2,'2026-06-08',1,20000,'lượt'),
(201,1,'2026-06-01',1,150000,'tháng');
