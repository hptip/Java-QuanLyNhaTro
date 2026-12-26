USE quanlynhatro_demo;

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
