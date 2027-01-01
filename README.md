# Hệ Thống Quản Lý Nhà Trọ

**Nhóm 3** — Môn Lập trình Java — Trường Đại học Công nghệ Giao thông Vận tải (UTT)

**Đề tài:** Hệ Thống Quản lý phòng trọ

Ứng dụng desktop viết bằng Java Swing, dùng MySQL để quản lý việc cho thuê phòng trọ: phòng, người thuê, hợp đồng, hóa đơn, dịch vụ và sự cố.

## Thành viên nhóm

| STT | Họ và tên | MSSV |
| --- | --- | --- |
| 1 | Bùi Hoàng Anh | 75DCTT21207 |
| 2 | Đinh Cao Hùng | 75DCTT21350 |
| 3 | Lê Quang Huy | 75DCTT21359 |
| 4 | Phạm Mạnh Hùng | 75DCTT21355 |
| 5 | Đặng Quốc Anh | 75DCTT21212 |

## Mục tiêu của dự án

Chủ nhà trọ hiện quản lý giấy tờ bằng sổ tay nên dễ sót công nợ, khó theo dõi hợp đồng sắp hết hạn và khó tính tiền điện, nước, dịch vụ. Dự án xây dựng một ứng dụng gọn, dễ dùng để:

- Lưu trữ thống nhất thông tin phòng và người thuê.
- Theo dõi hợp đồng có thời hạn, tránh trùng phòng.
- Lập hóa đơn hàng tháng, tự tính tiền dịch vụ.
- Ghi nhận và theo dõi sự cố trong phòng.
- Bảo vệ dữ liệu bằng đăng nhập và ràng buộc cơ sở dữ liệu.

## Chức năng

### 1. Đăng nhập
- Tài khoản và mật khẩu được kiểm tra trong bảng `taikhoan`.
- Mật khẩu lưu dạng băm SHA-256 kèm salt, không lưu mật khẩu gốc.
- Đăng nhập thành công sẽ mở màn hình quản lý chính.

### 2. Quản lý phòng
- Thêm, sửa, xóa phòng.
- Theo dõi giá thuê, diện tích và trạng thái (`Đang sử dụng` / `Ngừng sử dụng`).
- Tìm kiếm theo mã phòng.

### 3. Quản lý người thuê
- Thêm, sửa, xóa thông tin người thuê: CCCD, họ tên, số điện thoại, giới tính, ngày sinh.
- Tìm kiếm theo CCCD, tên hoặc số điện thoại.

### 4. Quản lý hợp đồng
- Lập hợp đồng cho phòng và người thuê với ngày bắt đầu, ngày kết thúc, tiền đặt cọc và giá thuê.
- Chặn hợp đồng trùng thời gian cho cùng phòng, cùng người thuê.
- Tự cập nhật trạng thái `Hết hiệu lực` khi hợp đồng quá ngày kết thúc.
- Tìm kiếm theo phòng, CCCD và trạng thái.

### 5. Quản lý hóa đơn
- Lập hóa đơn theo tháng cho từng phòng, gồm tiền phòng, tiền điện, tiền nước, tiền dịch vụ.
- Tiền dịch vụ được tính tự động từ dữ liệu sử dụng dịch vụ của phòng trong tháng.
- Theo dõi trạng thái `Chưa thanh toán` / `Đã thanh toán`.

### 6. Quản lý dịch vụ
- Danh mục dịch vụ như Internet, máy giặt, vệ sinh, gửi xe: tên, đơn vị tính, đơn giá, trạng thái (`Đang phục vụ` / `Ngừng phục vụ`).
- Ghi nhận từng lần sử dụng theo phòng, dịch vụ, ngày và số lượng.
- Đơn giá và đơn vị tính tại thời điểm dùng được lưu lại, nên đổi giá sau này không làm sai dữ liệu cũ.
- Dịch vụ đã có lịch sử sử dụng sẽ không bị xóa; chỉ đổi sang `Ngừng phục vụ`.

### 7. Quản lý sự cố
- Ghi nhận sự cố theo phòng: loại sự cố, ngày ghi nhận, mô tả, trạng thái xử lý.
- Tìm kiếm theo phòng, loại sự cố và trạng thái.

## Kiến trúc dự án

Dự án chia thành các tầng rõ ràng:

| Tầng | Thư mục | Vai trò |
| --- | --- | --- |
| Giao diện | `src/app/ui` | Hiển thị form, nhận dữ liệu nhập, hiển thị bảng và thông báo |
| Dữ liệu | `src/app/model` | Các lớp `Phong`, `NguoiThue`, `HopDong`, `HoaDon`, `DichVu`, `SuDungDichVu`, `SuCo` |
| Truy vấn | `src/app/dao` | Viết câu SQL bằng `PreparedStatement`, chuyển dữ liệu giữa bảng và model |
| Kết nối | `src/app/db` | `DBConnect` mở kết nối JDBC đến MySQL |

Luồng xử lý một thao tác:

```
Người dùng bấm nút → Form (ui) → Model → DAO → DBConnect → MySQL
```

Sau khi lưu, form tải lại bảng để hiển thị dữ liệu mới.

## Cơ sở dữ liệu

Script `quanlynhatro.sql` tạo database `quanlynhatro_demo` với các bảng:

| Bảng | Khóa chính | Nội dung |
| --- | --- | --- |
| `taikhoan` | `ten_dn` | Tài khoản đăng nhập, salt, mật khẩu băm, họ tên |
| `Phong` | `TenPhong` | Phòng, giá thuê, diện tích, trạng thái |
| `NguoiThue` | `CCCD` | Thông tin người thuê |
| `HopDong` | `TenPhong, CCCD, NgayBatDau` | Hợp đồng thuê phòng |
| `HoaDon` | `KyGhi, TenPhong` | Hóa đơn hàng tháng |
| `DichVu` | `MaDichVu` | Danh mục dịch vụ |
| `SuDungDichVu` | `MaSuDung` | Lịch sử sử dụng dịch vụ |
| `SuCo` | `MaSuCo` | Sự cố của phòng |

Chi tiết ràng buộc và dữ liệu mẫu nằm trong file SQL.

## Công nghệ sử dụng

- **Ngôn ngữ:** Java 17
- **Giao diện:** Java Swing (JFrame, JTabbedPane, JTable, JSpinner, JComboBox...)
- **Cơ sở dữ liệu:** MySQL
- **Kết nối:** JDBC, MySQL Connector/J 9.2.0 (`lib/mysql-connector-j-9.2.0.jar`)
- **IDE và build:** Apache NetBeans (dự án Ant), có thể build bằng `ant -f build.xml jar`
- **Bảo mật mật khẩu:** SHA-256 kèm salt (`TaiKhoanDAO`)

## Cấu trúc thư mục

```
Java-QuanLyNhaTro/
├── src/app/
│   ├── db/DBConnect.java
│   ├── model/            Các lớp dữ liệu
│   ├── dao/              Lớp truy vấn SQL
│   └── ui/               LoginForm, QuanLyNhaTro và các form con
├── lib/                  Thư viện MySQL Connector/J
├── nbproject/            Cấu hình dự án NetBeans
├── build.xml             Script build Ant
├── quanlynhatro.sql      Tạo database, bảng và dữ liệu mẫu (cài đặt mới)
├── them_dichvu.sql       Bổ sung bảng dịch vụ cho database đã có dữ liệu
├── cap_nhat_tai_khoan.sql Cập nhật tài khoản đăng nhập
├── GIAI-THICH-CODE.md    Giải thích chi tiết mã nguồn
└── HANDOFF.md            Ghi chú kỹ thuật trong quá trình phát triển
```

## Hướng dẫn cài đặt và chạy

### Yêu cầu
- JDK 17 trở lên
- MySQL Server đang chạy
- NetBeans IDE (khuyến nghị) hoặc Ant

### Các bước

1. **Tạo database.** Mở MySQL Workbench, chạy file `quanlynhatro.sql`. Hoặc dùng dòng lệnh:
   ```
   mysql -u root -p < quanlynhatro.sql
   ```
   Lưu ý: script này xóa và tạo lại các bảng nghiệp vụ cũ trong database `quanlynhatro_demo`.

2. **Kiểm tra kết nối.** Mở `src/app/db/DBConnect.java`:
   ```java
   private static final String URL = "jdbc:mysql://localhost:3306/quanlynhatro_demo?useUnicode=true&characterEncoding=UTF-8";
   public static Connection getConnection() throws SQLException {
       return DriverManager.getConnection(URL, System.getProperty("db.user", "root"), System.getProperty("db.password", ""));
   }
   ```
   Mặc định dùng user `root`, mật khẩu trống. Có thể truyền khi chạy:
   ```
   -Ddb.user=root -Ddb.password=matkhau
   ```

3. **Mở project.** Trong NetBeans chọn *File → Open Project* và chọn thư mục `Java-QuanLyNhaTro`.

4. **Chạy.** Nhấn Run (F6) hoặc build bằng Ant:
   ```
   ant -f build.xml jar
   ```
   Lớp chạy chính là `app.ui.LoginForm`.

5. **Đăng nhập.** Tài khoản mẫu:
   - Tên đăng nhập: `admin`
   - Mật khẩu: `123456`

## Ghi chú

- Ứng dụng dùng `PreparedStatement` với tham số `?` để tránh lỗi SQL injection.
- Ràng buộc khóa ngoại (`ON DELETE RESTRICT`, `ON UPDATE CASCADE`) và `CHECK` bảo vệ dữ liệu ở tầng database.
- Mã nguồn được giải thích từng phần trong `GIAI-THICH-CODE.md`.
- Dự án phục vụ học tập; khi triển khai thật nên dùng thuật toán băm mật khẩu mạnh hơn (bcrypt, Argon2) và connection pool.
