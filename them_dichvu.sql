USE quanlynhatro_demo;

CREATE TABLE IF NOT EXISTS DichVu (
    MaDichVu INT AUTO_INCREMENT PRIMARY KEY,
    TenDichVu VARCHAR(80) NOT NULL UNIQUE,
    DonViTinh VARCHAR(30) NOT NULL,
    DonGia DECIMAL(18,0) NOT NULL,
    TrangThai VARCHAR(30) NOT NULL DEFAULT 'Đang phục vụ',
    CHECK (DonGia >= 0),
    CHECK (TrangThai IN ('Đang phục vụ', 'Ngừng phục vụ'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO DichVu (TenDichVu, DonViTinh, DonGia, TrangThai)
SELECT 'Internet', 'tháng', 150000, 'Đang phục vụ'
WHERE NOT EXISTS (SELECT 1 FROM DichVu WHERE TenDichVu='Internet');

INSERT INTO DichVu (TenDichVu, DonViTinh, DonGia, TrangThai)
SELECT 'Máy giặt', 'lượt', 20000, 'Đang phục vụ'
WHERE NOT EXISTS (SELECT 1 FROM DichVu WHERE TenDichVu='Máy giặt');

CREATE TABLE IF NOT EXISTS SuDungDichVu (
    MaSuDung INT AUTO_INCREMENT PRIMARY KEY,
    TenPhong INT NOT NULL,
    MaDichVu INT NOT NULL,
    NgaySuDung DATE NOT NULL,
    SoLuong DECIMAL(10,2) NOT NULL,
    DonGiaApDung DECIMAL(18,0) NOT NULL,
    DonViTinhApDung VARCHAR(30) NOT NULL,
    CONSTRAINT fk_sudung_phong FOREIGN KEY (TenPhong)
        REFERENCES Phong(TenPhong) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_sudung_dichvu FOREIGN KEY (MaDichVu)
        REFERENCES DichVu(MaDichVu) ON DELETE RESTRICT ON UPDATE CASCADE,
    CHECK (SoLuong > 0 AND DonGiaApDung >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
