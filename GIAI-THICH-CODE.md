# Giải thích mã nguồn Quản lý nhà trọ

Đọc tài liệu này cùng mã nguồn. Bắt đầu bằng **Lịch xem trọ** để hiểu một màn hình Thêm, Sửa, Xóa, Tìm kiếm. Sau đó đọc **Hóa đơn** để thấy cách nhiều màn hình dùng chung dữ liệu.

## 1. Từ bài học đến mã trong dự án

| Nội dung đã học | Ví dụ trong dự án |
|---|---|
| Soạn thảo, biên dịch, chạy bằng JVM và tổ chức package. [Chương 1, trang 6, 15 và 32–33](../chuong1_java_co_ban.pdf#page=6) | NetBeans Ant biên dịch tệp Java và đóng gói JAR. Dự án chia mã thành các package trong thư mục `src/app`. |
| Kiểu dữ liệu, định danh, điều kiện và vòng lặp. [Chương 2, từ trang 5](../chuong2_cu_phap_java.pdf#page=5) | Dùng `int` cho số phòng, `String` cho `CCCD`. Dùng `if` để kiểm tra dữ liệu và `for` để đưa các dòng lên bảng. |
| Lớp, đối tượng, hàm khởi tạo và đóng gói. [Chương 3, trang 6, 21 và 25–30](../chuong3_lop_doi_tuong_final.pdf#page=6) | Một đối tượng `LichXemTro` giữ dữ liệu của một lịch hẹn. Thuộc tính là `private`, truy cập bằng `getter` và `setter`. |
| `try`, `catch`, `throws` và tự đóng tài nguyên. [Chương 5, trang 10, 17 và 23–30](../chuong5_ngoai_le_file.pdf#page=10) | DAO khai báo `throws` `SQLException`. Form bắt lỗi để hiện thông báo. `try-with-resources` đóng kết nối và kết quả truy vấn. |
| Thành phần Swing, sự kiện và GUI Builder. [Java Swing, trang 7–8 và 21–32](../Java_swing_1.pdf#page=21) | `JFrame` là cửa sổ, `JPanel` là vùng nội dung, `JButton` phát sinh sự kiện khi bấm. Có thể kéo thả các thành phần trong NetBeans Design. |

Bài **QuanLySinhVien** cho một mẫu sát với dự án. [SinhVien.java](../QuanLySinhVien/src/app/model/SinhVien.java) chứa thông tin một sinh viên. [SinhVienDAO.java](../QuanLySinhVien/src/app/dao/SinhVienDAO.java) tìm và ghi dữ liệu bằng JDBC. [QuanLySV.java](../QuanLySinhVien/src/app/ui/QuanLySV.java) dùng các hàm `docForm`, `napBang` và `chonDong` để xử lý màn hình. Lịch xem trọ lặp lại cách tổ chức này cho một loại dữ liệu khác.

## 2. Mã nằm ở đâu và chương trình chạy từ đâu

| Package | Nhiệm vụ | Tệp đọc trước |
|---|---|---|
| `app.ui` | Dựng màn hình, đọc ô nhập, bắt sự kiện, thông báo và cập nhật bảng. | [LichXemTroForm.java](src/app/ui/LichXemTroForm.java) |
| `app.model` | Giữ dữ liệu của một bản ghi trong Java. Một vài model có phép tính đơn giản từ dữ liệu đó. | [LichXemTro.java](src/app/model/LichXemTro.java) |
| `app.dao` | Chạy SQL, gắn dữ liệu vào tham số và chuyển kết quả SQL thành đối tượng Java. | [LichXemTroDAO.java](src/app/dao/LichXemTroDAO.java) |
| `app.db` | Cung cấp kết nối để các DAO dùng chung. | [DBConnect.java](src/app/db/DBConnect.java) |

[project.properties](nbproject/project.properties) đặt mức mã nguồn Java 17 và lớp chạy là `app.ui.LoginForm`. Luồng mở ứng dụng đi qua ba bước.

1. [LoginForm.main()](src/app/ui/LoginForm.java) dùng `SwingUtilities.invokeLater` để tạo cửa sổ trên luồng xử lý sự kiện Swing.
2. Khi chủ trọ bấm **Đăng nhập**, `dangNhap()` đọc tên và mật khẩu rồi gọi [TaiKhoanDAO.dangNhap()](src/app/dao/TaiKhoanDAO.java). DAO tìm tài khoản, tính giá trị đối chiếu từ salt và mật khẩu đã nhập rồi so sánh với giá trị trong bảng `taikhoan`. Nếu thông tin sai, form hiện lỗi và xóa ô mật khẩu.
3. Khi đăng nhập đúng, form đóng lại và mở [QuanLyNhaTro](src/app/ui/QuanLyNhaTro.java). Hàm `ganCacManHinh()` đăng ký form tương ứng cho từng tab. `moTab()` tạo form vào lần đầu chủ trọ mở tab đó.

## 3. Đọc một CRUD từ nút bấm đến cơ sở dữ liệu

### 3.1. Model lưu dữ liệu của một dòng

Trong [LichXemTro.java](src/app/model/LichXemTro.java), `ngayHen` có kiểu `LocalDate` vì lịch chỉ cần ngày. `tenNguoiHen`, `soDienThoai` và `moTaYeuCau` có kiểu `String`. Giữ số điện thoại dưới dạng chuỗi giúp giữ số 0 đầu hoặc dấu +. `maLichHen` là số nguyên do database tự cấp.

Đây là ví dụ về **đóng gói** trong Chương 3. Thuộc tính khai báo `private`. Phương thức get trả giá trị và phương thức set nhận giá trị mới.

```java
private String tenNguoiHen;

public void setTenNguoiHen(String tenNguoiHen) {
    this.tenNguoiHen = tenNguoiHen;
}
```

Vế trái `this.tenNguoiHen` là thuộc tính của đối tượng hiện tại. Vế phải `tenNguoiHen` là tham số truyền vào. Mỗi lần gọi `new LichXemTro()`, Java tạo một đối tượng mới có dữ liệu riêng.

### 3.2. Sự kiện chọn hàm sẽ chạy

[Slide Swing](../Java_swing_1.pdf#page=21) mô tả ba phần của sự kiện gồm nguồn, sự kiện và bộ lắng nghe. Trong `LichXemTroForm`, `btnThem` là nguồn, thao tác bấm phát sinh sự kiện, còn lambda bên phải là việc chương trình thực hiện.

```java
btnThem.addActionListener(suKien -> luu(false));
btnSua.addActionListener(suKien -> luu(true));
btnXoa.addActionListener(suKien -> xoa());
btnTim.addActionListener(suKien -> napBang());
```

| Thao tác | Điều chương trình làm |
|---|---|
| **Thêm** | `luu(false)` gọi `docForm()`. Hàm này đọc các ô, kiểm tra ngày và tên, kiểm tra số điện thoại rồi tạo đối tượng để DAO thêm. |
| **Tìm kiếm** | `napBang()` lấy từ khóa, gọi `dao.timKiem(...)`, dọn các dòng cũ rồi dùng vòng lặp `for` để đưa kết quả lên `JTable`. |
| **Chọn một dòng** | `chonDong()` lấy vị trí dòng, tìm đối tượng tương ứng trong `danhSach`, gán vào `dongDaChon` và điền lại các ô nhập. |
| **Sửa** | `luu(true)` đọc giá trị mới và lấy lại `MaLichHen` của `dongDaChon`. DAO dùng mã này để sửa đúng dòng. |
| **Xóa** | `xoa()` yêu cầu chọn dòng và xác nhận bằng `JOptionPane`. Sau khi DAO xóa theo mã, form nạp lại bảng. |

Chẳng hạn, hai khách có thể cùng tên và hẹn cùng ngày. Khi sửa một lịch, chương trình dựa vào `MaLichHen` để phân biệt hai dòng. Mã nằm trong đối tượng Java và database. Bảng trên màn hình chỉ hiện bốn trường chủ trọ sử dụng.

`DefaultTableModel` giữ tên cột và dữ liệu từng dòng để `JTable` hiển thị. Form ghi đè `isCellEditable()` và trả về `false`. Vì vậy, chủ trọ chọn dòng rồi sửa tại các ô nhập phía trên.

### 3.3. DAO chuyển đối tượng thành dữ liệu SQL

Trong [LichXemTroDAO.java](src/app/dao/LichXemTroDAO.java), xoa dùng `PreparedStatement` giống các phương thức CRUD trong bài QuanLySinhVien.

```java
public boolean xoa(int maLichHen) throws SQLException {
    String sql = "DELETE FROM LichXemTro WHERE MaLichHen=?";
    try (Connection conn = DBConnect.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setInt(1, maLichHen);
        return ps.executeUpdate() > 0;
    }
}
```

1. `DBConnect.getConnection()` mở kết nối JDBC. `conn` là biến giữ kết nối.
2. `prepareStatement(sql)` chuẩn bị câu SQL có dấu `?`. `ps.setInt(1, maLichHen)` gắn mã vào tham số thứ nhất. Giá trị nhập được truyền riêng khỏi câu lệnh SQL.
3. `executeUpdate()` chạy lệnh ghi và trả về số dòng bị tác động. Giá trị lớn hơn 0 nghĩa là có dòng đã xóa.
4. Khối `try-with-resources` tự đóng `ps` và `conn` khi thoát, kể cả khi SQL phát sinh lỗi. Slide Chương 5 dùng cơ chế này với tài nguyên đọc tệp. Dự án áp dụng cùng cú pháp cho JDBC.

Với tìm kiếm, DAO dùng `executeQuery()` để nhận `ResultSet`, đặt tên biến là `rs`. Vòng lặp `while (rs.next())` duyệt từng dòng. `docDong(rs)` tạo một đối tượng lịch hẹn và `danhSach.add(...)` giữ đối tượng đó. Nếu từ khóa là Minh, DAO truyền mẫu `%Minh%` vào `LIKE`. Lịch xem trọ tìm theo ngày hiển thị, tên, điện thoại hoặc mô tả.

Ngày hẹn là `LocalDate` trong model và là `DATE` trong SQL. Khi ghi, DAO dùng `Date.valueOf(...)`. Khi đọc, DAO dùng `rs.getDate("NgayHen").toLocalDate()` để chuyển về kiểu trong Java.

### 3.4. Lỗi xảy ra ở đâu

| Trường hợp | Chỗ xử lý |
|---|---|
| Nhập ngày 31/02/2027 | `LocalDate.parse(...)` trong `docForm()` phát sinh `DateTimeParseException`. Form bắt lỗi và báo định dạng ngày. |
| Bỏ trống tên người hẹn | `docForm()` dùng `if` để kiểm tra và ném `IllegalArgumentException`. Form hiện lý do bằng `JOptionPane`. |
| Database từ chối một thao tác | DAO chuyển `SQLException` lên form. Form hiển thị thông báo, chẳng hạn dữ liệu đang được chức năng khác dùng. |

`throw` tạo ngoại lệ tại chỗ phát hiện lỗi. `throws` trên khai báo phương thức cho biết phương thức có thể chuyển ngoại lệ lên nơi gọi. `catch` nhận ngoại lệ để ứng dụng có thể báo lỗi và tiếp tục nhận thao tác. [Chương 5, trang 10 và 17–23](../chuong5_ngoai_le_file.pdf#page=10)

Điều kiện `tenNguoiHen.isEmpty() || tenNguoiHen.length() > 100` là ví dụ về toán tử **hoặc** trong Chương 2. Chỉ cần tên trống hoặc dài quá 100 ký tự thì form báo lỗi.

## 4. Những luồng cần hiểu thêm ngoài CRUD

### Hợp đồng riêng, hóa đơn chung

1. Chủ trọ tạo **Phòng** và **Người thuê** trước. [HopDongForm](src/app/ui/HopDongForm.java) nạp hai danh sách để chọn. Ngày kết thúc phải sau ngày bắt đầu. Form chặn lập hợp đồng mới cho phòng ngừng sử dụng.
2. [HopDongDAO.kiemTraChong()](src/app/dao/HopDongDAO.java) so thời gian với hợp đồng của **cùng phòng và cùng `CCCD`**. Vì vậy, An và Bình có thể có hai hợp đồng riêng ở phòng 101 trong cùng tháng. Khi đọc danh sách, DAO chuyển hợp đồng đã qua ngày kết thúc từ **Có hiệu lực** sang **Hết hiệu lực**.
3. Khóa của hợp đồng gồm `TenPhong`, `CCCD` và NgayBatDau. Khóa của hóa đơn gồm **`KyGhi` và `TenPhong`**. Phòng 101 vẫn chỉ có một hóa đơn chung trong tháng đó dù có hai người thuê. Tiền phòng trên hóa đơn do chủ trọ nhập.

### Đơn giá, chỉ số và tiền điện nước

1. **Đơn giá điện nước** khai báo một giá điện và một giá nước cho mỗi tháng. Trong Java và SQL, `KyGhi` được lưu bằng ngày đầu tháng. Chẳng hạn, kỳ 01/2027 được lưu là 2027-01-01.
2. Tại **Chỉ số điện nước**, chủ trọ chọn phòng và nhập chỉ số cũ, mới. [ChiSoDienNuocForm.luu()](src/app/ui/ChiSoDienNuocForm.java) kiểm tra chỉ số mới lớn hơn hoặc bằng chỉ số cũ, rồi lấy đơn giá đúng kỳ. Thiếu đơn giá thì form báo lỗi và dừng lưu.
3. Bản chốt lưu cả đơn giá đã áp dụng. Sửa bảng giá tháng không tự sửa các bản chốt đã lưu. Bản chốt được lưu lại sẽ lấy đơn giá hiện có cho kỳ đó.
4. [ChiSoDienNuoc](src/app/model/ChiSoDienNuoc.java) tính tiền bằng `BigDecimal`. Hàm `getTienDien()` lấy chỉ số điện mới trừ chỉ số điện cũ, nhân giá điện rồi làm tròn đến đồng. `getTienNuoc()` làm tương tự.

**Ví dụ.** Phòng 101 dùng 10,5 kWh với giá 3.500 đ/kWh và 3 m³ nước với giá 12.000 đ/m³. Tiền điện là **36.750 đ**, tiền nước là **36.000 đ**.

### Dịch vụ, lượt dùng và hóa đơn

1. **Dịch vụ** lưu tên, đơn vị tính, đơn giá hiện tại và trạng thái. Chủ trọ có thể ngừng phục vụ một dịch vụ đã có lịch sử sử dụng. Database chặn xóa dịch vụ đang được lượt sử dụng tham chiếu.
2. **Sử dụng dịch vụ** ghi phòng, dịch vụ, ngày và số lượng. Mỗi lần ghi lưu lại đơn giá và đơn vị lúc sử dụng. Ví dụ, phòng 101 dùng hai lượt giặt giá 20.000 đ/lượt thì lượt đó lưu giá 20.000 đ. Lần đổi giá danh mục lên 25.000 đ áp dụng cho lượt ghi mới. Khi sửa số lượng của lượt cũ và giữ cùng dịch vụ, form vẫn dùng giá đã lưu.
3. [HoaDonDAO.tinhTienDichVu()](src/app/dao/HoaDonDAO.java) cộng **số lượng × đơn giá áp dụng** của đúng phòng. Điều kiện ngày lấy từ đầu kỳ đến trước ngày đầu tháng kế tiếp. `COALESCE` trả 0 khi không có lượt sử dụng.
4. [HoaDonForm](src/app/ui/HoaDonForm.java) tra trước các khoản tự động khi đổi phòng hoặc kỳ. Khi bấm **Thêm** hoặc **Sửa**, DAO đọc lại số liệu. Thiếu chỉ số của phòng và kỳ thì không lập hóa đơn mới. Khi sửa hóa đơn đã lưu mà giữ nguyên phòng và kỳ, nếu chưa có bản chỉ số thì DAO giữ số tiền điện nước đã lưu. Tiền dịch vụ vẫn được tính theo các lượt trong kỳ.

Trong ví dụ phòng 101, nếu tiền phòng là 2.500.000 đ và tiền dịch vụ là 40.000 đ, tổng là **2.612.750 đ**. Chủ trọ cập nhật trạng thái **Đã thanh toán** trên màn hình Hóa đơn.

### Xe, nội quy và vi phạm

- **Xe** chọn `CCCD` của người thuê. `capNhatTenNguoiThue()` tra họ tên và điền ô chỉ đọc. Bảng kết quả có cột `CCCD` và cột tên riêng. Database chặn biển số trùng.
- **Vi phạm nội quy** cũng chọn `CCCD` và hiển thị tên riêng, sau đó chủ trọ chọn nội quy và ghi ngày, mô tả. Bản ghi lưu `CCCD` và `MaNoiQuy` để xác định người và quy định.
- Nếu sửa `CCCD` trong **Người thuê**, `ON UPDATE CASCADE` cập nhật khóa liên quan trong Hợp đồng, Xe và Vi phạm. Dùng **Làm mới** ở các màn hình đã mở để nạp lại danh sách chọn. Database chặn xóa nội quy hoặc người thuê còn bản ghi tham chiếu. [XeForm](src/app/ui/XeForm.java) · [ViPhamNoiQuyForm](src/app/ui/ViPhamNoiQuyForm.java) · [Cấu trúc SQL](quanlynhatro.sql)

### Lịch xem trọ, tài sản chung, nhà cung cấp và sự cố

Ba bảng **Lịch xem trọ**, **Tài sản chung** và **Nhà cung cấp** đứng độc lập. Ví dụ, lịch xem trọ chỉ ghi ngày, tên, điện thoại và yêu cầu. Tài sản chung ghi camera hoặc đèn hành lang theo vị trí, số lượng và tình trạng. Nhà cung cấp lưu đơn vị liên hệ và trạng thái hoạt động.

**Sự cố** chọn một phòng, ghi loại, ngày và mô tả. Khi sửa xong, chủ trọ chọn **Đã xử lý**. Khi cần tìm đơn vị sửa chữa, chủ trọ tra màn Nhà cung cấp riêng.

## 5. Các khóa và kiểm tra trong SQL

[quanlynhatro.sql](quanlynhatro.sql) là file SQL duy nhất của dự án. Nó tạo đủ 16 bảng và tạo tài khoản mẫu nếu chưa có admin. Dữ liệu nghiệp vụ do nhóm nhập.

| Khái niệm | Ví dụ và tác dụng |
|---|---|
| `PRIMARY KEY` | `MaLichHen` chọn đúng lịch hẹn. Cặp `KyGhi` và `TenPhong` chọn đúng hóa đơn của một phòng trong tháng. |
| `AUTO_INCREMENT` | Khi thêm lịch hẹn, Java gửi bốn trường nhập. Database tự cấp `MaLichHen`. |
| `FOREIGN KEY` | HopDong.`CCCD` phải chỉ đến một người trong NguoiThue. Khi còn hợp đồng tham chiếu, database chặn xóa người thuê. |
| `UNIQUE` | BienSo trong Xe không trùng. ChiSoDienNuoc có một bản chốt cho mỗi cặp phòng và kỳ. |
| `CHECK` | Giá không âm, diện tích và số lượng phù hợp, chỉ số mới không nhỏ hơn chỉ số cũ. |

Form kiểm tra dữ liệu để báo lỗi sớm. Ràng buộc SQL tiếp tục bảo vệ dữ liệu khi câu lệnh đi đến database.

## 6. Sửa giao diện trong NetBeans

Mỗi màn hình Swing có cặp .java và .form. Tệp .form lưu mô tả giao diện cho GUI Builder. `initComponents()` là mã khởi tạo các thành phần mà NetBeans quản lý. [Slide Swing về Design, Properties và Events](../Java_swing_1.pdf#page=26)

- **Đổi bố cục hoặc nhãn.** Mở tệp như `LichXemTroForm``.java`, chọn **Design**, rồi dùng **Palette**, **Navigator** hoặc **Properties** để chỉnh. Màn hình chính dùng tab, còn các ô nhập và bảng nằm trong Design của từng form con.
- **Đổi xử lý khi bấm nút.** Đọc listener và các hàm như `luu()`, `napBang()`, `xoa()` ở ngoài phần mã sinh bởi NetBeans. Ví dụ, bấm **Thêm** gọi `luu(false)`, còn chỉnh vị trí nút làm thay đổi bố cục do GUI Builder sinh.
- **Đọc tên thành phần.** `btnThem` là nút, `txtTimKiem` là ô chữ, `cboCCCD` là danh sách chọn, `spnSoLuong` là ô số, `tblLichXemTro` là bảng và `pnlThongTin` là panel. Cách đặt tên này giúp tìm nhanh nguồn sự kiện trong mã.

## 7. Bản đồ 15 màn hình để tra khi trình bày

| Thành viên | Màn hình và mã cần đọc |
|---|---|
| 1 | [Phòng](src/app/ui/PhongForm.java), [Đơn giá điện nước](src/app/ui/DonGiaDienNuocForm.java), [Chỉ số điện nước](src/app/ui/ChiSoDienNuocForm.java). Theo dõi từ phòng và giá theo tháng đến bản chốt. |
| 2 | [Lịch xem trọ](src/app/ui/LichXemTroForm.java), [Người thuê](src/app/ui/NguoiThueForm.java), [Hợp đồng](src/app/ui/HopDongForm.java). Theo dõi cách ghi lịch, tạo hồ sơ và lập hợp đồng riêng. |
| 3 | [Dịch vụ](src/app/ui/DichVuForm.java), [Sử dụng dịch vụ](src/app/ui/SuDungDichVuForm.java), [Hóa đơn](src/app/ui/HoaDonForm.java). Theo dõi đơn giá áp dụng và tiền cộng theo phòng, tháng. |
| 4 | [Tài sản chung](src/app/ui/TaiSanForm.java), [Sự cố](src/app/ui/SuCoForm.java), [Nhà cung cấp](src/app/ui/NhaCungCapForm.java). Theo dõi tình trạng tài sản, sự cố và thông tin liên hệ. |
| 5 | [Xe](src/app/ui/XeForm.java), [Nội quy](src/app/ui/NoiQuyForm.java), [Vi phạm nội quy](src/app/ui/ViPhamNoiQuyForm.java). Theo dõi `CCCD`, biển số và quy định liên quan. |

Một cách trình bày ngắn là chọn một nút và lần theo mã. Ví dụ, **Thêm lịch xem trọ** đi từ `btnThem` sang `luu(false)`, tiếp đến `docForm()` và LichXemTroDAO.them(), rồi gọi `napBang()` để hiển thị kết quả. Với màn hình có liên kết, giải thích thêm bản ghi lấy dữ liệu từ bảng nào và dùng khóa nào để tìm đúng dòng.
