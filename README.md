# Hệ Thống Quản Lý Nhà Trọ

**Nhóm 3** — Môn Lập trình Java — Trường Đại học Công nghệ Giao thông Vận tải (UTT)

**Đề tài:** Hệ Thống Quản lý phòng trọ

Ứng dụng desktop viết bằng Java Swing, dùng MySQL để quản lý việc cho thuê phòng trọ: phòng, người thuê, hợp đồng, hóa đơn, dịch vụ, sự cố, lịch xem trọ, xe, nội quy, vi phạm nội quy, tài sản chung, nhà cung cấp, đơn giá và chỉ số điện nước.

## Thành viên nhóm

| STT | Họ và tên | MSSV | Nhiệm vụ |
| --- | --- | --- | --- |
| 1 | Bùi Hoàng Anh | 75DCTT21207 | Đơn giá điện nước, Chỉ số điện nước, Lịch xem trọ |
| 2 | Đinh Cao Hùng | 75DCTT21350 | Phòng, Người thuê, Hợp đồng |
| 3 | Lê Quang Huy | 75DCTT21359 | Dịch vụ, Sử dụng dịch vụ, Hóa đơn |
| 4 | Phạm Mạnh Hùng | 75DCTT21355 | Tài sản chung, Sự cố, Nhà cung cấp |
| 5 | Đặng Quốc Anh | 75DCTT21212 | Xe, Nội quy, Vi phạm nội quy |

## Mục tiêu của dự án

Chủ nhà trọ hiện quản lý giấy tờ bằng sổ tay nên dễ sót công nợ, khó theo dõi hợp đồng sắp hết hạn và khó tính tiền điện, nước, dịch vụ. Dự án xây dựng một ứng dụng gọn, dễ dùng để:

- Lưu trữ thống nhất thông tin phòng và người thuê.
- Theo dõi hợp đồng có thời hạn, tránh trùng phòng.
- Chốt điện, nước theo chỉ số và đơn giá từng tháng.
- Lập hóa đơn hàng tháng, tự tính tiền điện, nước và dịch vụ.
- Ghi nhận và theo dõi sự cố trong phòng.
- Quản lý lịch xem trọ, xe của người thuê, nội quy và vi phạm.
- Quản lý tài sản chung và nhà cung cấp dịch vụ, sửa chữa.
- Bảo vệ dữ liệu bằng đăng nhập và ràng buộc cơ sở dữ liệu.

## Chức năng

Màn hình chính `QuanLyNhaTro` có 15 tab. Mỗi tab chỉ được tạo khi người dùng mở lần đầu, và mỗi tab đều có Thêm, Sửa, Xóa, Tìm kiếm.

### 1. Đăng nhập
- Tài khoản và mật khẩu được kiểm tra trong bảng `taikhoan`.
- Mật khẩu lưu dạng băm SHA-256 kèm salt, không lưu mật khẩu gốc.
- Đăng nhập thành công sẽ mở màn hình quản lý chính.

### 2. Quản lý phòng
- Thêm, sửa, xóa phòng.
- Theo dõi giá thuê, diện tích và trạng thái (`Đang sử dụng` / `Ngừng sử dụng`).
- Tìm kiếm theo mã phòng.
- Không xóa được phòng đang có dữ liệu liên quan (hợp đồng, hóa đơn, sự cố...).

### 3. Quản lý người thuê
- Thêm, sửa, xóa thông tin người thuê: CCCD, họ tên, số điện thoại, giới tính, ngày sinh.
- Tìm kiếm theo CCCD, tên hoặc số điện thoại.
- Không xóa được người thuê đang có dữ liệu liên quan (hợp đồng, xe, vi phạm...).

### 4. Quản lý hợp đồng
- Lập hợp đồng cho phòng và người thuê với ngày bắt đầu, ngày kết thúc, tiền đặt cọc và giá thuê.
- Chặn hợp đồng trùng thời gian cho cùng phòng, cùng người thuê.
- Tự cập nhật trạng thái `Hết hiệu lực` khi hợp đồng quá ngày kết thúc.
- Tìm kiếm theo phòng, CCCD và trạng thái.

### 5. Quản lý hóa đơn
- Lập hóa đơn theo tháng cho từng phòng, gồm tiền phòng, tiền điện, tiền nước, tiền dịch vụ.
- Tiền điện và tiền nước tự lấy từ chỉ số điện nước của đúng phòng trong tháng.
- Tiền dịch vụ tự cộng từ các lượt sử dụng dịch vụ của phòng trong tháng.
- Ba ô tiền điện, tiền nước, tiền dịch vụ bị khóa nhập trên giao diện; người dùng chỉ chọn phòng, tháng, năm, tiền phòng và trạng thái.
- Nếu tháng đó chưa có chỉ số điện nước của phòng, ứng dụng báo lỗi và chưa cho lưu hóa đơn mới.
- Hóa đơn cũ đã lưu trước khi có bảng chỉ số vẫn sửa được nếu giữ nguyên phòng và kỳ; khi đó số điện, nước đã lưu được giữ nguyên.
- Theo dõi trạng thái `Chưa thanh toán` / `Đã thanh toán`.

### 6. Quản lý dịch vụ
- Danh mục dịch vụ như Internet, máy giặt, vệ sinh, gửi xe: tên, đơn vị tính, đơn giá, trạng thái (`Đang phục vụ` / `Ngừng phục vụ`).
- Ghi nhận từng lần sử dụng theo phòng, dịch vụ, ngày và số lượng.
- Đơn giá và đơn vị tính tại thời điểm dùng được lưu lại, nên đổi giá sau này không làm sai dữ liệu cũ.
- Dịch vụ đã có lịch sử sử dụng sẽ không bị xóa; chỉ đổi sang `Ngừng phục vụ`.

### 7. Quản lý sự cố
- Ghi nhận sự cố theo phòng: loại sự cố (`Điện`, `Nước`, `Khác`), ngày ghi nhận, mô tả, trạng thái xử lý (`Chưa xử lý` / `Đã xử lý`).
- Tìm kiếm theo phòng, loại sự cố và trạng thái.

### 8. Lịch xem trọ
- Ghi lịch hẹn xem phòng: ngày hẹn, tên người hẹn, số điện thoại, mô tả yêu cầu.
- Ngày nhập theo dạng `dd/MM/yyyy`; số điện thoại phải hợp lệ.
- Tìm kiếm theo ngày, tên người hẹn, số điện thoại hoặc mô tả.
- Đây là danh mục độc lập, không gắn với bảng phòng.

### 9. Quản lý xe
- Đăng ký xe cho người thuê: chọn người thuê theo CCCD, biển số, loại xe, ngày đăng ký, ghi chú.
- Biển số được chuyển thành chữ in hoa và không được trùng.
- Bảng hiển thị thêm tên người thuê. Tìm kiếm theo biển số, loại xe, CCCD hoặc tên người thuê.

### 10. Quản lý nội quy
- Danh mục nội quy: tên nội quy, nội dung, ngày ban hành, trạng thái (`Đang áp dụng` / `Ngừng áp dụng`).
- Tên nội quy không được trùng.
- Tìm kiếm theo tên, nội dung, ngày ban hành hoặc trạng thái.

### 11. Quản lý vi phạm nội quy
- Ghi nhận vi phạm: chọn người thuê, chọn nội quy bị vi phạm, ngày vi phạm, mô tả.
- Bảng hiển thị thêm tên người thuê và tên nội quy. Tìm kiếm theo CCCD, tên người thuê, tên nội quy hoặc mô tả.
- Nội quy đã có vi phạm sẽ không xóa được.

### 12. Quản lý tài sản chung
- Danh mục tài sản chung: tên tài sản, vị trí, số lượng, tình trạng (`Tốt`, `Cần sửa`, `Hỏng`, `Ngừng sử dụng`), ghi chú.
- Tìm kiếm theo tên, vị trí, tình trạng hoặc ghi chú.

### 13. Quản lý nhà cung cấp
- Danh mục nhà cung cấp: tên nhà cung cấp, loại dịch vụ, số điện thoại (10 chữ số), địa chỉ, trạng thái (`Đang hoạt động` / `Ngừng hoạt động`), ghi chú.
- Tên nhà cung cấp không được trùng.
- Tìm kiếm theo tên, loại dịch vụ, số điện thoại hoặc trạng thái.

### 14. Quản lý đơn giá điện nước
- Khai báo đơn giá theo từng tháng: kỳ ghi (`MM/yyyy`), giá điện (đ/kWh), giá nước (đ/m³).
- Mỗi kỳ ghi chỉ có một bản đơn giá.
- Đơn giá đã có chỉ số sử dụng sẽ không xóa được.

### 15. Quản lý chỉ số điện nước
- Chốt chỉ số cho một phòng trong một tháng: chọn phòng, kỳ ghi, chỉ số điện cũ và mới (kWh), chỉ số nước cũ và mới (m³), ghi chú.
- Chỉ số mới phải lớn hơn hoặc bằng chỉ số cũ.
- Mỗi phòng chỉ có một bản ghi cho mỗi kỳ.
- Khi lưu, ứng dụng tự lấy đơn giá điện nước của kỳ đó và lưu kèm bản ghi; nếu kỳ chưa có đơn giá thì báo lỗi.
- Tiền điện = (chỉ số điện mới − cũ) × đơn giá điện; tiền nước = (chỉ số nước mới − cũ) × đơn giá nước, làm tròn đến đồng. Hai cột tiền được tính ngay trên bảng.
- Tìm kiếm theo phòng, kỳ ghi hoặc ghi chú.

## Kiến trúc dự án

Dự án chia thành các tầng rõ ràng:

| Tầng | Thư mục | Vai trò |
| --- | --- | --- |
| Giao diện | `src/app/ui` | Hiển thị form, nhận dữ liệu nhập, hiển thị bảng và thông báo |
| Dữ liệu | `src/app/model` | Các lớp `Phong`, `NguoiThue`, `HopDong`, `HoaDon`, `DichVu`, `SuDungDichVu`, `SuCo`, `LichXemTro`, `Xe`, `NoiQuy`, `ViPhamNoiQuy`, `TaiSan`, `NhaCungCap`, `DonGiaDienNuoc`, `ChiSoDienNuoc` |
| Truy vấn | `src/app/dao` | Viết câu SQL bằng `PreparedStatement`, chuyển dữ liệu giữa bảng và model |
| Kết nối | `src/app/db` | `DBConnect` mở kết nối JDBC đến MySQL |

Luồng xử lý một thao tác:

```
Người dùng bấm nút → Form (ui) → Model → DAO → DBConnect → MySQL
```

Sau khi lưu, form tải lại bảng để hiển thị dữ liệu mới.

Luồng tính hóa đơn:

```
Chọn phòng + tháng → tìm ChiSoDienNuoc theo phòng và kỳ ghi → lấy tiền điện, tiền nước
                   → tìm SuDungDichVu theo phòng và kỳ ghi → cộng tiền dịch vụ → lưu HoaDon
```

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
| `LichXemTro` | `MaLichHen` | Lịch hẹn xem phòng |
| `Xe` | `MaXe` | Xe đăng ký theo người thuê |
| `NhaCungCap` | `MaNhaCungCap` | Nhà cung cấp dịch vụ, sửa chữa |
| `TaiSan` | `MaTaiSan` | Tài sản chung của nhà trọ |
| `NoiQuy` | `MaNoiQuy` | Danh mục nội quy |
| `ViPhamNoiQuy` | `MaViPham` | Vi phạm nội quy của người thuê |
| `DonGiaDienNuoc` | `MaDonGia` | Đơn giá điện, nước theo tháng |
| `ChiSoDienNuoc` | `MaChiSo` | Chỉ số điện, nước của phòng theo tháng |

Chi tiết ràng buộc nằm trong file SQL.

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
├── quanlynhatro.sql      Tạo database, bảng và tài khoản mẫu
├── GIAI-THICH-CODE.md    Giải thích chi tiết mã nguồn
├── HANDOFF.md            Ghi chú kỹ thuật trong quá trình phát triển
├── KE-HOACH-15-CRUD.md   Phân công và kế hoạch 15 màn hình CRUD
└── QUY-TAC.md            Quy tắc làm việc của nhóm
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
   Script dùng `CREATE TABLE IF NOT EXISTS` nên chạy được nhiều lần: nó tạo database và các bảng còn thiếu, giữ nguyên dữ liệu đã có, và chỉ tạo tài khoản `admin` khi chưa có. Script không tạo dữ liệu nghiệp vụ mẫu.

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

6. **Dùng thử luồng hóa đơn.** Nhập dữ liệu theo thứ tự: Phòng → Người thuê → Hợp đồng, sau đó Dịch vụ → Sử dụng dịch vụ, rồi Đơn giá điện nước theo tháng → Chỉ số điện nước cho phòng trong tháng đó. Cuối cùng mở tab Hóa đơn để lập hóa đơn.

## Ghi chú

- Ứng dụng dùng `PreparedStatement` với tham số `?` để tránh lỗi SQL injection.
- Ràng buộc khóa ngoại (`ON DELETE RESTRICT`, `ON UPDATE CASCADE`) và `CHECK` bảo vệ dữ liệu ở tầng database.
- Mã nguồn được giải thích từng phần trong `GIAI-THICH-CODE.md`.
- Dự án phục vụ học tập; khi triển khai thật nên dùng thuật toán băm mật khẩu mạnh hơn (bcrypt, Argon2) và connection pool.
