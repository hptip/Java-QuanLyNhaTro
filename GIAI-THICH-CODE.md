# Giải thích mã nguồn dự án Quản lý nhà trọ

Tài liệu này giải thích mã trong dự án `Java-QuanLyNhaTro` theo luồng từ giao diện đến cơ sở dữ liệu. Mục tiêu là hiểu ý nghĩa, lý do dùng và lựa chọn khác có thể có; không yêu cầu thuộc lòng cú pháp. Các đoạn lặp được giải thích một lần theo mẫu, sau đó nêu rõ khác biệt của từng màn hình/lớp.

## 1. Bức tranh tổng thể

Ứng dụng là chương trình Java Swing quản lý nhà trọ, dùng MySQL. Một thao tác “Thêm phòng” đi theo đường:

`Người dùng bấm nút` → `PhongForm` đọc ô nhập → tạo đối tượng `Phong` → gọi `PhongDAO.them()` → `DBConnect.getConnection()` → MySQL chạy câu SQL → form tải lại bảng.

| Tầng | Thư mục/lớp | Trách nhiệm |
|---|---|---|
| Giao diện | `app.ui` | Hiển thị form, đọc nhập liệu, bắt sự kiện, thông báo lỗi |
| Dữ liệu trong Java | `app.model` | Biểu diễn một phòng, người thuê, hợp đồng, hóa đơn hoặc sự cố |
| Truy cập dữ liệu | `app.dao` | Viết SQL, ánh xạ kết quả SQL thành model và ngược lại |
| Kết nối | `app.db.DBConnect` | Tạo kết nối JDBC đến MySQL |
| Cấu trúc/dữ liệu ban đầu | `quanlynhatro.sql` | Tạo database, bảng, ràng buộc, tài khoản và dữ liệu mẫu |
| Giao diện NetBeans | các tệp `.form` | Lưu metadata cho GUI Builder; không phải Java chạy trực tiếp |
| Cấu hình dự án | `build.xml`, `nbproject/project.properties` | Quy định build, JDK source level, thư viện, lớp chạy |

**Vì sao chia tầng?** Nếu SQL, giao diện và dữ liệu trộn vào một hàm thì sửa hoặc tìm lỗi khó hơn. DAO giúp UI không phải biết chi tiết `PreparedStatement`; model giúp truyền một nhóm giá trị có tên thay vì truyền nhiều tham số rời. Với ứng dụng lớn hơn có thể thêm service/repository interface, nhưng dự án bài tập này giữ ít tầng để dễ theo dõi.

## 2. Cú pháp Java nền tảng gặp trong dự án

- `package app.ui;`: khai báo lớp thuộc gói `app.ui`. Thư mục và package khớp nhau để Java tìm lớp đúng.
- `import ...;`: cho phép viết tên lớp ngắn. Có thể viết tên đầy đủ như `javax.swing.JButton` thay vì import; kết quả giống nhau nhưng câu lệnh dài hơn.
- `public class X extends Y`: khai báo lớp; `extends` nghĩa là kế thừa. Form con `extends JPanel` là một panel Swing; `QuanLyNhaTro extends JFrame` là cửa sổ.
- `private`: chỉ lớp hiện tại truy cập trực tiếp; giảm việc lớp khác sửa trạng thái tùy ý. `public` cho phép gọi từ lớp khác. `protected` không được dùng nhiều ở dự án.
- `final`: biến tham chiếu không được gán sang đối tượng khác sau khi khởi tạo. Nó không làm đối tượng trở thành bất biến.
- `static`: thuộc về lớp thay vì từng object. `main` là static vì JVM cần gọi trước khi có cửa sổ nào được tạo.
- `new`: tạo object, ví dụ `new PhongDAO()` hoặc `new ArrayList<>()`.
- `try { ... } catch (SQLException loi) { ... }`: thử thao tác có khả năng lỗi và xử lý lỗi. CSDL có thể mất kết nối, SQL sai hoặc dữ liệu vi phạm khóa.
- `try (...) { ... }`: try-with-resources. Các tài nguyên như Connection/Statement/ResultSet được đóng tự động khi ra khỏi khối, cả khi có exception. Cách cũ phải gọi `close()` thủ công và dễ quên.
- `?` trong SQL cùng `PreparedStatement.setX(...)`: tham số hóa câu lệnh, giữ dữ liệu nhập tách khỏi cú pháp SQL và tránh nối chuỗi tạo truy vấn dễ bị SQL injection.
- `List<T>`: danh sách có kiểu phần tử `T`. `ArrayList` là một cách cài đặt danh sách phổ biến, thuận tiện thêm phần tử theo thứ tự.
- `for (T x : ds)`: vòng lặp for-each, đọc từng phần tử trong danh sách.
- `if (...) return;`: kiểm tra điều kiện sớm rồi thoát hàm; tránh chạy tiếp khi không có dòng chọn.
- `a ? b : c`: toán tử ba ngôi, trả `b` nếu `a` đúng, còn lại trả `c`.
- `->`: lambda, thường dùng làm listener Swing. Ví dụ `e -> xoaDong()` có nghĩa là “khi có sự kiện, gọi xoaDong”. Có thể viết anonymous class dài hơn; lambda ngắn hơn khi interface chỉ có một hàm trừu tượng.
- `@Override`: báo cho compiler rằng hàm đang ghi đè hàm cha/interface. Giúp phát hiện sai chữ ký hàm.
- `@SuppressWarnings("unchecked")`: tắt cảnh báo generic không được compiler xác nhận. Không sửa lỗi; chỉ nên đặt giới hạn quanh mã sinh tự động cần thiết.
- `{}` xác định phạm vi lớp/hàm/điều kiện. `;` kết thúc đa số câu lệnh Java. Dòng trống và thụt lề chỉ giúp người đọc, không đổi hành vi.

## 3. Khởi chạy và màn hình chính

### `LoginForm.main`

```java
public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
}
```

- `public`: JVM phải truy cập được.
- `static`: gọi được mà chưa cần tạo `LoginForm`.
- `void`: hàm không trả kết quả.
- `String[] args`: đối số dòng lệnh; ứng dụng hiện không dùng chúng.
- `SwingUtilities.invokeLater(...)`: đưa việc dựng Swing UI lên Event Dispatch Thread (EDT), luồng mà Swing dùng để xử lý vẽ và sự kiện. Làm UI trên luồng này tránh nhiều lỗi đồng bộ.
- Lambda tạo `LoginForm`, sau đó `setVisible(true)` hiện cửa sổ.
- Trong cấu hình hiện tại `main.class=app.ui.LoginForm`, nên đây là điểm chạy chính. `QuanLyNhaTro.main()` cũng tồn tại để chạy thẳng màn hình chính khi cần.

### Constructor `LoginForm()`

`initComponents()` tạo và sắp các widget. `getRootPane().setDefaultButton(btnDangNhap)` khiến Enter kích hoạt nút đăng nhập. `addActionListener(...)` nối click với hàm xử lý. `setDefaultCloseOperation(DISPOSE_ON_CLOSE)` đóng cửa sổ đăng nhập mà không bắt JVM kết thúc; điều này cho phép mở cửa sổ quản lý sau khi đăng nhập. `setSize`/`setMinimumSize` đặt kích thước khởi đầu và tối thiểu. `setLocationRelativeTo(null)` căn giữa cửa sổ.

### `dangNhap()`

1. `getPassword()` lấy mật khẩu dưới dạng `char[]`, tránh giữ lâu dưới dạng String hơn mức cần thiết.
2. Gọi `taiKhoanDAO.dangNhap(tên, mật khẩu)` sau khi `trim()` tên đăng nhập để bỏ khoảng trắng đầu/cuối.
3. DAO trả tên người dùng nếu hợp lệ, hoặc `null` nếu sai. Nhánh `null` báo lỗi, xóa nội dung ô mật khẩu và `return` để không mở màn hình chính.
4. Thành công thì `dispose()` đóng login và tạo `QuanLyNhaTro`.
5. `catch(SQLException)` báo vấn đề kết nối/truy vấn. `finally` chạy trong mọi trường hợp; `Arrays.fill(matKhau, '0')` ghi đè mảng ký tự tạm.

`finally` không xóa được mọi bản sao nội bộ (ví dụ lúc DAO tạo `String`), nhưng giúp giảm thời gian giữ mảng password. Với hệ thống thật nên dùng thư viện xác thực và chính sách mật khẩu tốt hơn.

### `QuanLyNhaTro`

Constructor gọi `initComponents()`, sau đó đặt viền/padding, font, màu, kích thước và vị trí. Những lệnh style nằm ngoài vùng generated để dễ đọc và tránh bị GUI Builder ghi đè. `setMinimumSize` ngăn cửa sổ quá nhỏ; `setSize` đặt kích thước khởi đầu; `setLocationRelativeTo(null)` căn giữa.

Trong `initComponents()`:

- Tạo `pnlTieuDe`, `lblTieuDe`, `tabs` và năm form con.
- `getContentPane().setLayout(new BorderLayout())`: vùng nội dung JFrame dùng bố cục 5 vùng. `NORTH` dành tiêu đề, `CENTER` dành nội dung chính. `BorderLayout` tự co giãn; đặt tọa độ tuyệt đối ở cửa sổ chính kém thích nghi khi đổi kích thước.
- `tabs.addTab("Phòng", pnlPhong)` nối tiêu đề tab với component form tương ứng. Tương tự cho bốn tab còn lại.
- `pack()` tính kích thước theo preferred size của các thành phần. Constructor sau đó gọi `setSize(1050, 650)` nên kích thước cuối cùng được đặt rõ.

`pnlPhong = new PhongForm()` là một dòng Java thật sự dựng form con trong runtime. Tệp `.form` giúp NetBeans biểu diễn quan hệ này trong Design. Nếu Designer không hiển thị component custom thì runtime có thể vẫn chạy; hai việc cần được kiểm tra riêng.

## 4. Model: đối tượng dữ liệu

Các lớp trong `app.model` gần như là “hộp dữ liệu”: field private, constructor, getter và setter. Không có SQL/UI ở đây.

### `Phong`

- `tenPhong`: số/mã phòng (`int`). Dùng `int` vì đây là số nguyên và trong schema là khóa chính số.
- `giaThue`, `dienTich`: `BigDecimal`. Tiền và số đo thập phân cần kiểm soát chính xác hơn `double`; `double` là số dấu phẩy động nhị phân có thể biểu diễn lệch một chút.
- `trangThai`: `String` vì hiện trạng thái là một trong các nhãn tiếng Việt.
- Constructor không tham số giúp tạo object rỗng rồi gọi setter; constructor đủ tham số giúp tạo object đầy dữ liệu ngay.
- Getter trả field; setter cập nhật field. Có thể thay bằng `record` hoặc constructor bất biến, nhưng các lớp hiện tại dùng JavaBean thông dụng, dễ tích hợp với Swing/JDBC và dễ giải thích cho người mới.
- `toString()` trả số phòng để JComboBox hiển thị đối tượng phòng bằng mã dễ đọc thay vì chuỗi kiểu `app.model.Phong@...`.

### `NguoiThue`

CCCD, tên, số điện thoại, giới tính là `String` (CCCD/số điện thoại không dùng số học; giữ chuỗi tránh mất số 0 đầu). Ngày sinh là `LocalDate` vì chỉ cần ngày, không cần giờ/múi giờ. Constructor đủ tham số gán các field. `toString()` ghép CCCD và họ tên; JComboBox có thể hiển thị người thuê rõ ràng.

### `HopDong`

Hợp đồng mang mã phòng, CCCD, ngày bắt đầu/kết thúc, tiền cọc, giá thuê và trạng thái. Khóa trong SQL là tổ hợp `(TenPhong, CCCD, NgayBatDau)`, do vậy UI/DAO cần giữ cả ba giá trị cũ khi sửa/xóa. `LocalDate` biểu diễn ngày; `BigDecimal` biểu diễn tiền.

### `HoaDon`

Một hóa đơn có kỳ ghi, phòng, tiền phòng/điện/nước/dịch vụ và trạng thái. `KyGhi` được lưu ngày đầu tháng (SQL kiểm tra `DAY(KyGhi)=1`). Không lưu riêng trường tổng tiền vì tổng có thể tính từ bốn khoản; tránh lưu giá trị dẫn xuất bị lệch khi khoản tiền đổi.

### `SuCo`

Có `maSuCo` do DB tự tăng, phòng, loại, ngày, trạng thái và mô tả. Khi thêm, ứng dụng không cần tự đặt mã; khi sửa/xóa cần mã để xác định dòng.

**Getter/setter có bắt buộc không?** Không bắt buộc trong Java; có thể để field public hoặc dùng record. Getter/setter đóng gói field và tạo điểm kiểm soát khi mở rộng validation. Dự án dùng cách phổ thông để dễ học.

## 5. Kết nối DB: `DBConnect`

```java
private static final String URL = "jdbc:mysql://localhost:3306/quanlynhatro_demo?useUnicode=true&characterEncoding=UTF-8";
public static Connection getConnection() throws SQLException {
    return DriverManager.getConnection(URL,
        System.getProperty("db.user", "root"),
        System.getProperty("db.password", ""));
}
```

- URL chỉ rõ driver MySQL, máy `localhost`, cổng `3306`, database và mã hóa Unicode.
- `private static final`: cấu hình dùng chung, không đổi trong lúc chạy, không cần mỗi DAO tạo bản URL riêng.
- `getConnection()` là `static` để DAO gọi `DBConnect.getConnection()` mà không cần tạo object cấu hình.
- `DriverManager` tìm JDBC driver trong classpath (dự án khai báo MySQL Connector/J) và mở kết nối.
- `System.getProperty(..., default)` cho phép cấp username/password bằng JVM property; mặc định là root và mật khẩu trống theo môi trường phát triển. Không đặt mật khẩu thật vào source là tốt hơn hard-code, nhưng production nên dùng secret/config ngoài repo và tài khoản DB ít quyền hơn root.
- `throws SQLException` chuyển lỗi SQL về caller để UI/DAO xử lý. Không nên nuốt lỗi rồi trả `null`, vì khi đó nguyên nhân khó tìm.
- Kết nối mới mỗi thao tác đơn giản cho bài tập. Ứng dụng lớn thường dùng connection pool vì mở socket mỗi lần tốn tài nguyên.

## 6. DAO: mẫu JDBC và CRUD

### Mẫu tìm kiếm `PhongDAO.timKiem`

1. `String sql = ...`: giữ câu SQL riêng, dùng `?` cho từ khóa.
2. Tạo `ArrayList` để chứa kết quả.
3. Try-with-resources mở `Connection`, rồi tạo `PreparedStatement` từ connection.
4. `setString(1, "%" + tuKhoa + "%")`: truyền tham số vị trí số 1. `%` là wildcard SQL “khớp chuỗi bất kỳ”, nên tìm chuỗi con.
5. `executeQuery()` chạy SELECT và trả `ResultSet` (con trỏ qua các dòng kết quả).
6. `while (rs.next())`: chuyển con trỏ sang dòng tiếp theo; mỗi vòng tạo `Phong` từ tên cột và thêm vào list.
7. Ra khỏi khối, JDBC tự đóng result set, statement, connection; trả list (rỗng nếu không có kết quả).

`CAST(TenPhong AS CHAR)` cho phép tìm mã phòng dạng số bằng `LIKE`. Có thể thay bằng tìm chính xác số phòng (`TenPhong = ?`) nhanh hơn nếu yêu cầu chỉ tìm mã đầy đủ; hiện tại UI cho phép gõ một phần mã.

### Mẫu thêm

Ví dụ `PhongDAO.them(Phong phong)`:

- Câu `INSERT` có bốn dấu hỏi, ứng với bốn cột theo schema hiện tại.
- Mở connection và prepared statement trong try-with-resources.
- `setInt`, `setBigDecimal`, `setString` gán từng giá trị theo thứ tự dấu hỏi. Kiểu setter cần khớp kiểu SQL/Java.
- `executeUpdate()` chạy INSERT/UPDATE/DELETE và trả số dòng bị ảnh hưởng. `> 0` chuyển kết quả thành boolean thành công/thất bại.

**Vì sao boolean?** UI chỉ cần biết có dòng được ghi hay không. Có thể trả `void` (báo lỗi qua exception), hoặc trả số dòng/ID mới. Boolean đơn giản nhưng hiện UI không kiểm tra giá trị trả về; thường DB hoặc validation sẽ ném lỗi nếu thêm thất bại. Với `SuCo` có ID auto-increment, một ứng dụng cần mã mới có thể dùng `RETURN_GENERATED_KEYS`.

### Mẫu sửa và xóa

- `UPDATE ... SET ... WHERE khóa=?`: phần `SET` là dữ liệu mới; `WHERE` xác định đúng bản ghi. Thiếu WHERE có thể sửa tất cả dòng.
- `DELETE ... WHERE khóa=?`: tương tự, luôn phải có điều kiện khóa.
- Khi khóa chính có nhiều cột (hợp đồng/hóa đơn), WHERE phải dùng đủ các cột khóa.
- Thứ tự `setX(n, value)` khớp thứ tự dấu hỏi trong SQL, không phải tên biến. Đổi thứ tự SQL thì phải đổi các index.

### Khác nhau giữa các DAO

| DAO | Mẫu tìm | Khóa sửa/xóa | Logic riêng |
|---|---|---|---|
| `PhongDAO` | tìm chuỗi trong `TenPhong` | `TenPhong` | insert/update phòng |
| `NguoiThueDAO` | CCCD, tên, điện thoại | CCCD | `cccdBanDau` để sửa được cả khi CCCD đổi |
| `HopDongDAO` | phòng, CCCD, trạng thái | phòng + CCCD + ngày bắt đầu | chặn hợp đồng chồng ngày; tự cập nhật trạng thái hết hạn |
| `HoaDonDAO` | phòng hoặc kỳ ghi | kỳ ghi + phòng | ghi giá trị qua hàm dùng chung `ghiDuLieu` |
| `SuCoDAO` | phòng, loại, trạng thái | `MaSuCo` | mã sự cố do DB tự tăng; INSERT nêu cột để bỏ mã |
| `TaiKhoanDAO` | tìm tài khoản theo tên đăng nhập | tên đăng nhập | băm mật khẩu trước khi so sánh |

`docDong(ResultSet)` trong hóa đơn/hợp đồng/sự cố gom phép đọc một row vào một chỗ để tránh lặp ở nhiều truy vấn. `ghiDuLieu(PreparedStatement, model)` trong người thuê/hóa đơn/hợp đồng/sự cố gom phép set tham số để INSERT và UPDATE dùng chung. Phòng hiện đặt setter trực tiếp vì ít field; có thể refactor tương tự mà hành vi không đổi.

### Logic riêng hợp đồng

`kiemTraChong(...)` truy vấn số dòng hợp đồng cùng phòng/người thuê có khoảng thời gian giao nhau: hợp đồng cũ bắt đầu trước hoặc đúng ngày kết thúc mới **và** kết thúc sau hoặc đúng ngày bắt đầu mới. Nếu count > 0 thì ném `SQLException`, UI hiển thị thông báo. Khi sửa, `NOT (...)` loại chính bản ghi đang sửa khỏi phép dò.

`timKiem()` trước khi SELECT chạy UPDATE các hợp đồng `Có hiệu lực` đã qua `NgayKetThuc`, đổi sang `Hết hiệu lực`. Đây là quy tắc nghiệp vụ nằm trong DAO để bảng luôn hiển thị trạng thái cập nhật khi tải. Một cách khác là tính trạng thái lúc đọc mà không ghi DB; cách hiện tại lưu trạng thái bền vững, nhưng khiến một thao tác tìm kiếm cũng có side effect ghi dữ liệu.

### Đăng nhập và băm mật khẩu

`TaiKhoanDAO.dangNhap()` truy vấn `salt`, `mat_khau`, `ho_ten` theo `ten_dn`. Không tìm thấy user thì trả `null`. Tìm thấy thì ghép salt với password nhập, băm SHA-256, so với hash lưu, trả tên hiển thị nếu bằng nhau.

SHA-256 là hàm băm mật mã, không phải mã hóa có thể giải ngược. Salt khiến cùng mật khẩu không nhất thiết có cùng hash. Tuy nhiên SHA-256 nhanh, không phải password hashing chậm chuyên dụng; hệ thống thực tế nên dùng Argon2/bcrypt/scrypt và salt ngẫu nhiên riêng cho mỗi tài khoản. Ở đây dùng SHA-256 vì schema và SQL mẫu đang thống nhất cách đó, phù hợp minh họa JDBC nhưng không phải lựa chọn bảo mật production.

`HexFormat` chuyển mảng byte hash thành chuỗi hex để lưu cột `CHAR(64)` (SHA-256 có 32 byte, mỗi byte thành 2 ký tự hex). `NoSuchAlgorithmException` được bọc thành `IllegalStateException` vì SHA-256 có sẵn trong Java; nếu runtime không có thì chương trình không thể tiếp tục đúng.

## 7. UI CRUD: mẫu chung của năm form

Các form `PhongForm`, `NguoiThueForm`, `HopDongForm`, `HoaDonForm`, `SuCoForm` đều là `JPanel`. Mỗi form có các bước sau.

### A. Field trạng thái

`private final ...DAO ... = new ...DAO()` tạo đối tượng chuyên truy vấn đúng loại dữ liệu. Danh sách như `List<Phong> danhSachPhong` lưu dữ liệu gốc tương ứng với các dòng JTable để khi người dùng chọn dòng có thể lấy đúng model, không phải parse ngược text đang hiển thị. `modelBang` là model dữ liệu cho JTable. Một vài biến `...BanDau` giữ khóa trước chỉnh sửa vì khóa chính có thể bị đổi hoặc phải gửi vào WHERE cũ.

### B. Constructor

1. `initComponents()` tạo widget và layout.
2. Cấu hình model spinner/combobox/table (giới hạn nhập, định dạng ngày, tên cột).
3. Gắn listener: nút Thêm gọi `luuDuLieu(false)`, nút Sửa gọi `luuDuLieu(true)`, Xóa gọi `xoaDong()`, Tìm gọi `napBang()`.
4. Listener bảng gọi `chonDong()` khi selection ổn định.
5. `Beans.isDesignTime()` giúp NetBeans phân biệt lúc preview Design. Nếu true thì return trước khi tải DB. Đây là ý định để Designer không phụ thuộc MySQL; runtime mới gọi `napBang()`.

Có thể viết listener bằng lớp ẩn danh thay lambda; lambda ngắn hơn vì listener chỉ có một hành động. Tách hàm như `luuDuLieu` giúp logic không bị lặp trong listener.

### C. `napBang()`

Đọc từ khóa `getText().trim()`, gọi DAO tìm kiếm, đặt danh sách model, xóa các dòng cũ bằng `setRowCount(0)`, lặp list để `addRow(new Object[]{...})`, rồi gọi `lamMoiForm()`. `try/catch(SQLException)` chuyển lỗi DB sang hộp thoại. Xóa dòng cũ trước khi nạp mới để không nối lặp dữ liệu cũ vào kết quả mới.

### D. `chonDong()`

Đọc selected row. Nếu không chọn thì thoát. Lấy model cùng index trong danh sách gốc rồi chép giá trị vào controls. Mục đích là cho phép xem/sửa bản ghi. Biến khóa cũ được lưu lại ở người thuê/hợp đồng/hóa đơn vì trường khóa có thể thay đổi.

### E. `luuDuLieu(boolean dangSua)`

`boolean` gom hai thao tác thêm/sửa vào một hàm, tránh viết lại phần đọc và kiểm tra form. Hàm đọc controls, `trim()` chuỗi, kiểm tra dữ liệu cơ bản, tạo model, gọi DAO `them` hoặc `sua`, tải lại bảng và báo thành công. `dangSua` chọn nhánh. Có thể tách thành `them()`/`sua()` rõ hơn, đổi lại lặp code dựng model/validation.

Validation trong UI giúp phản hồi nhanh; SQL `CHECK`, `NOT NULL`, PK/FK vẫn quan trọng vì dữ liệu có thể đến từ chương trình khác. Validation không thay thế constraint DB.

### F. `xoaDong()`

Lấy dòng chọn; nếu chưa chọn thì return. Gọi `xacNhanXoa(...)` trước để tránh xóa nhầm. Nếu đồng ý, lấy khóa model gốc, gọi DAO xóa, sau đó tải lại bảng. Lỗi khóa ngoại được chuyển thành thông báo dễ hiểu ở một số form.

### G. `lamMoiForm()`

Xóa selection và đặt controls về giá trị mặc định. Tách riêng để gọi sau khi tải bảng và sau thao tác làm mới; nếu mỗi nơi đặt từng ô, có nguy cơ quên field.

### H. `taoBang(...)`, `baoLoi(...)`, `xacNhanXoa(...)`

- `taoBang(String... tenCot)`: `...` là varargs, truyền nhiều tên cột mà không phải tạo mảng tường minh. `new DefaultTableModel(tenCot, 0)` tạo bảng rỗng có header. Anonymous subclass override `isCellEditable` trả false để người dùng không sửa trực tiếp trên bảng; thay đổi phải qua form/nút để có validation và gọi DAO.
- `baoLoi(Exception loi)`: lấy message, thay message lỗi FK/unique thành lời dễ hiểu, rồi `JOptionPane.showMessageDialog` kiểu ERROR. Nếu message null dùng câu chung. Cách đơn giản này giúp UI không văng stack trace; khi debug có thể log exception đầy đủ.
- `xacNhanXoa(String tenBanGhi)`: hỏi Yes/No, trả true chỉ khi người dùng bấm Yes. Đây là xác nhận giao diện; an toàn dữ liệu cuối vẫn dựa vào DB.

### Khác biệt theo form

- **Phòng**: spinner số phòng, giá, diện tích; kiểm tra diện tích > 0. Search theo số phòng. Khóa xóa là số phòng.
- **Người thuê**: kiểm tra CCCD 12 ký tự, điện thoại 10 ký tự, tên không rỗng. Đây là kiểm tra độ dài cơ bản, chưa xác minh toàn bộ quy tắc số/định dạng bằng regex. Ngày từ `JSpinner` chuyển sang `LocalDate` bằng `docNgay`/`ganNgay`. Khi sửa CCCD, `cccdBanDau` là giá trị WHERE cũ.
- **Hợp đồng**: combobox phòng và CCCD lấy dữ liệu từ DAO; tự điền tên người thuê, gợi ý giá phòng; kiểm tra phòng/người thuê tồn tại, không lập hợp đồng mới cho phòng ngừng sử dụng, ngày kết thúc sau ngày bắt đầu. Khi sửa/xóa cần bộ khóa cũ (phòng, CCCD, ngày bắt đầu). DAO kiểm tra ngày chồng lấn lần nữa.
- **Hóa đơn**: kỳ tạo bằng `LocalDate.of(năm, tháng, 1)` để luôn là ngày đầu tháng; tiền đọc qua `tienTu(JSpinner)` thành `BigDecimal`. Tổng tiền được tính khi đổ vào bảng, không lưu riêng. Sửa/xóa cần kỳ và phòng ban đầu.
- **Sự cố**: chọn phòng, loại, ngày, trạng thái và mô tả; DB tự phát `MaSuCo`. UI nhớ mã đang chọn để sửa; khi thêm không tự gán mã.

### Spinner ngày

`JSpinner` thường trả `java.util.Date`; model dùng `LocalDate`. `docNgay` lấy Date, chuyển qua `Instant` rồi zone hệ thống thành LocalDate. `ganNgay` làm chiều ngược lại. Có thể dùng `JDatePicker` ngoài hoặc date picker khác, nhưng thêm thư viện; hiện spinner dùng thành phần Swing có sẵn.

## 8. `initComponents()` và tệp `.form` của NetBeans

`initComponents()` chứa các dòng tạo JLabel, JTextField, JButton, JComboBox, JSpinner, JTable/JScrollPane và đưa chúng vào JPanel. Dòng `setText` đặt nhãn; `setBounds(x,y,w,h)` đặt tọa độ/kích thước khi panel dùng null layout; `add(component, BorderLayout.NORTH)` gắn component vào vùng bố cục.

- `BorderLayout.NORTH` thường là vùng nhập liệu; `CENTER` là bảng. BorderLayout co giãn phù hợp khi cửa sổ đổi kích thước.
- Panel con dùng `null` layout và `setBounds` để đặt form theo pixel, dễ thấy vị trí nhưng kém co giãn theo font/DPI/kích thước. `GroupLayout`, `GridBagLayout` hoặc layout manager khác linh hoạt hơn nhưng cấu hình phức tạp hơn cho người mới.
- `JScrollPane` bao quanh JTable để có thanh cuộn; JTable không tự tạo vùng cuộn.
- Bảng dùng `setViewportView(tbl...)` hoặc `new JScrollPane(tbl...)`, cả hai đều đặt JTable vào viewport.
- Các biến cuối khối `Variables declaration` là tham chiếu instance đến component để hàm khác dùng. Không tạo lại component trong từng hàm vì khi đó UI sẽ thao tác nhầm object không hiển thị.

Các comment `//GEN-BEGIN`/`//GEN-END` đánh dấu vùng NetBeans quản lý. Không sửa tùy tiện bằng tay: lần GUI Builder lưu sau có thể ghi đè hoặc metadata `.form` và Java lệch nhau. Tệp `.form` lưu lớp component, property, layout, tab title và constraint cho Designer; Java là code chạy. Build Java không kiểm tra Designer có đọc được `.form` hay không.

Tệp form gốc hiện lưu component con `PhongForm`... dưới tab. Runtime có `tabs.addTab(...)`; metadata Designer cần lưu cùng quan hệ. Nếu tab hiển thị nhưng nội dung Design trống, cần xem exception Form Editor và đồng bộ `.form` với source; đừng xem build thành công là bằng chứng Designer đã tốt.

## 9. SQL và quan hệ dữ liệu

`quanlynhatro.sql` tạo database `quanlynhatro_demo`, đặt charset UTF-8, tạo bảng và dữ liệu khởi đầu. `CREATE TABLE IF NOT EXISTS` tránh báo lỗi nếu bảng đã tồn tại; đoạn sau có `DROP TABLE` cho năm bảng nghiệp vụ, do đó script schema này có tính phá hủy dữ liệu cũ ở các bảng đó. Cần hiểu kỹ trước khi chạy trên database có dữ liệu cần giữ.

| Bảng | Khóa chính | Ý nghĩa |
|---|---|---|
| Phong | `TenPhong` | phòng, giá, diện tích, trạng thái |
| NguoiThue | `CCCD` | người thuê và thông tin cá nhân |
| HopDong | `(TenPhong, CCCD, NgayBatDau)` | hợp đồng và hai khóa ngoại |
| HoaDon | `(KyGhi, TenPhong)` | một hóa đơn mỗi phòng/kỳ |
| SuCo | `MaSuCo` auto increment | sự cố gắn với phòng |
| taikhoan | `ten_dn` | thông tin xác thực |

- `PRIMARY KEY`: định danh duy nhất; composite key gồm nhiều cột.
- `FOREIGN KEY`: bảo vệ liên kết; `ON DELETE RESTRICT` ngăn xóa phòng/người thuê đang được tham chiếu; `ON UPDATE CASCADE` truyền thay đổi khóa phòng sang bảng liên quan.
- `NOT NULL`: bắt buộc có dữ liệu.
- `CHECK`: giới hạn miền hợp lệ như giá không âm, trạng thái thuộc danh sách, ngày kết thúc sau ngày đầu.
- `DECIMAL`: tiền/diện tích chính xác theo số chữ số quy định; phù hợp hơn FLOAT cho tiền.
- `AUTO_INCREMENT`: DB tự cấp mã sự cố.
- `INSERT ... VALUES`: tạo dữ liệu mẫu. Tài khoản mẫu là admin, mật khẩu ban đầu 123456, được lưu hash qua SHA2.
- `ON DUPLICATE KEY UPDATE` trong phần tài khoản: nếu admin đã có thì cập nhật salt/hash/tên thay vì lỗi trùng khóa.

`cap_nhat_tai_khoan.sql` chỉ tạo/cập nhật bảng tài khoản, dùng khi cần sửa riêng thông tin đăng nhập mà không chạy lại schema xóa/tạo bảng nghiệp vụ. `SHA2(CONCAT(salt,password),256)` phải khớp thuật toán ghép salt + mật khẩu rồi SHA-256 trong `TaiKhoanDAO`.

## 10. Cấu hình build

- `build.xml` là entry point Ant; import `nbproject/build-impl.xml`, file NetBeans quản lý các target compile/run/jar.
- `nbproject/project.properties`: `src.dir=src`, `build.dir=build`, `dist.jar=dist/QuanLyNhaTro.jar` xác định đường dẫn; `javac.source=17` và `javac.target=17` đặt mức ngôn ngữ/bytecode; `main.class=app.ui.LoginForm` đặt entry point; `javac.classpath` chứa MySQL Connector/J.
- Driver MySQL cần có trên classpath vì `DriverManager` phải tìm driver để hiểu JDBC URL `jdbc:mysql:`.
- `.form` không được đóng vào classes theo `build.classes.excludes`; nó phục vụ NetBeans Designer. Vì thế build jar thành công chỉ chứng minh Java compile/package được, không chứng minh GUI Builder nạp metadata.

## 11. Cách đọc/debug một tính năng

Ví dụ nút “Thêm người thuê”:

1. Mở `NguoiThueForm` constructor, tìm `btnThem.addActionListener`.
2. Theo vào `luuDuLieu(false)`: xem dữ liệu lấy từ control nào, điều kiện nào bị từ chối.
3. Theo `nguoiThueDAO.them(model)` trong `NguoiThueDAO`.
4. Đối chiếu thứ tự `?` với `ghiDuLieu`.
5. So tên cột/kiểu với `CREATE TABLE NguoiThue` trong SQL.
6. Nếu lỗi đi ngược về `catch` và `baoLoi`; xem message hoặc stack trace/log.

Cách lần theo này áp dụng cho mọi module: **UI → model → DAO → DBConnect → SQL schema**, và kết quả quay về theo chiều ngược lại.

## 12. Một số lựa chọn và giới hạn của thiết kế hiện tại

- Tự viết JDBC thay ORM: thấy rõ SQL và phù hợp bài học DAO/JDBC; đổi lại phải tự viết mapping và CRUD. Hibernate/JPA giảm SQL lặp nhưng thêm khái niệm/cấu hình.
- `PreparedStatement` thay nối chuỗi: an toàn và xử lý kiểu dữ liệu đúng; tên bảng/cột không thể truyền bằng `?`, nhưng dự án không lấy tên cột từ người dùng.
- Tải dữ liệu đồng bộ trong Swing: code dễ hiểu; truy vấn lâu có thể làm UI đứng. Ứng dụng lớn nên dùng `SwingWorker` hoặc service async.
- Bắt `Exception` ở một số hàm UI: gom lỗi để hiện dialog dễ dùng; bắt quá rộng có thể che lỗi lập trình. Nên bắt loại cụ thể hơn khi dự án trưởng thành.
- Dùng `null` để báo đăng nhập sai: đơn giản; kiểu kết quả riêng (`Optional`/result object) biểu đạt rõ hơn nhưng nhiều code hơn.
- Form con tự gọi DAO: phù hợp quy mô nhỏ; hệ thống lớn có thể tách service để quy tắc nghiệp vụ không nằm rải rác trong UI.

## 13. Checklist để tự giải thích

Khi được hỏi một dòng code, thử trả lời theo bốn câu:

1. Dữ liệu/đối tượng nào đi vào dòng này?
2. Dòng này biến đổi, kiểm tra hay chuyển dữ liệu đi đâu?
3. Lỗi gì có thể xảy ra và được xử lý ở đâu?
4. Nếu bỏ dòng này, hành vi nào sẽ mất hoặc sai?

Nếu có thể trả lời bốn câu đó cho một thao tác CRUD rồi đối chiếu UI → DAO → model → SQL, bạn đã nắm được phần lõi của ứng dụng.

## 14. Hai chức năng dịch vụ mới

### Luồng nghiệp vụ đã chọn

- Dịch vụ là tiện ích riêng như Internet hoặc máy giặt; điện/nước vẫn nhập ở hóa đơn.
- Danh mục dịch vụ giữ tên, đơn vị tính, đơn giá hiện tại và trạng thái `Đang phục vụ`/`Ngừng phục vụ`.
- Mỗi lần sử dụng được ghi thành một dòng riêng: phòng, dịch vụ, ngày, số lượng.
- Lúc ghi nhận, DB chép đơn giá và đơn vị tính hiện tại vào bản ghi sử dụng. Đổi giá/đơn vị sau đó không sửa lịch sử đã ghi.
- Lúc lưu hóa đơn, cộng `SoLuong * DonGiaApDung` của cùng phòng từ ngày đầu kỳ tới trước ngày đầu kỳ tiếp theo. Tổng được lưu vào `HoaDon.TienDichVu`.
- Ngừng dịch vụ chỉ đổi trạng thái. Không có nút xóa dịch vụ để tránh mất liên kết/lịch sử.
- Mặc định đã chọn: hóa đơn giữ số tiền chốt lúc lưu. Nếu sửa hóa đơn sau này, màn hình tính lại từ các lượt sử dụng hiện có.

### `DichVu` model và `DichVuDAO`

`DichVu` là một JavaBean: `maDichVu` do DB cấp; `tenDichVu`, `donViTinh`, `donGia`, `trangThai` là thuộc tính có getter/setter. `toString()` trả tên cùng đơn vị để JComboBox hiển thị dễ đọc.

`DichVuDAO.timKiem()` dùng cùng mẫu tìm trong DAO đã giải thích ở mục 6: một `PreparedStatement`, wildcard `%từ khóa%`, đọc `ResultSet` thành list. `layTatCa()` gọi tìm kiếm với chuỗi rỗng. `them()` chỉ ghi bốn cột nghiệp vụ và bỏ mã auto-increment. `sua()` cập nhật theo `MaDichVu`. Không có `xoa()` vì nghiệp vụ chọn ngừng phục vụ để bảo toàn lịch sử.

### `SuDungDichVu` model và `SuDungDichVuDAO`

`SuDungDichVu` biểu diễn một sự kiện dùng dịch vụ. `maSuDung` là mã dòng; `tenPhong`, `maDichVu` là hai khóa liên kết; `ngaySuDung`, `soLuong` mô tả sự kiện. `donGiaApDung` và `donViTinh` là bản chụp tại thời điểm ghi, không đọc lại giá hiện thời để tính lịch sử.

`SuDungDichVuDAO.timKiem()` join bảng sử dụng với danh mục để lấy tên dịch vụ cho bảng UI, còn đơn vị lấy từ `DonViTinhApDung`. `them()` trước hết đọc đơn giá/đơn vị từ dịch vụ đang phục vụ; nếu không tìm thấy thì ném lỗi. Sau đó INSERT cả đơn giá và đơn vị snapshot vào `SuDungDichVu`. `sua()` cập nhật sự kiện theo mã dòng; UI gửi lại snapshot cũ nếu vẫn chọn dịch vụ cũ. `xoa()` chỉ xóa một lần sử dụng theo mã.

Hai snapshot có ích vì một dịch vụ có thể đổi giá hoặc đơn vị trong tương lai. Nếu chỉ lưu `MaDichVu` rồi join giá hiện tại, lượt giặt cũ sẽ bị tính lại bằng đơn giá mới.

### Hai form mới

- `DichVuForm`: thêm/sửa/xóa tên, đơn vị, giá, trạng thái; bảng hiển thị toàn bộ dịch vụ. Chỉ xóa được dịch vụ chưa có lượt sử dụng; nếu đã có lịch sử thì chuyển sang ngừng phục vụ để giữ các bản ghi liên quan.
- `SuDungDichVuForm`: chọn phòng, dịch vụ, ngày và số lượng; đơn giá hiện nhưng khóa không cho sửa vì được lấy từ danh mục. Các nút là “Thêm”, “Sửa”, “Xóa”; mỗi lần bấm Thêm ghi một sự kiện riêng. Bảng hiển thị giá snapshot và thành tiền.
- Các form có `.form` riêng và form con `pnlThongTin` dùng Absolute Layout để vị trí control nhìn rõ, bảng nằm ở vùng Center. Mở chính form con ở Design để chỉnh các control.
- `Beans.isDesignTime()` trả sớm trước khi gọi DAO, để form không cần DB khi NetBeans preview.

### Thay đổi ở hóa đơn

`HoaDonDAO.tinhTienDichVu(tenPhong, kyGhi)` dùng `SUM(SoLuong * DonGiaApDung)` và lọc ngày theo khoảng `[ngày đầu kỳ, ngày đầu kỳ kế tiếp)`. Cách này tránh phải suy ra số ngày cuối tháng và dùng được cho mọi tháng. `COALESCE(..., 0)` biến trường hợp không có lượt dùng thành 0 thay vì null.

Trong `HoaDonForm`, trường dịch vụ bị khóa nhập. Listener phòng/tháng/năm cập nhật số preview; khi lưu, hàm gọi phép tính lần nữa rồi gán vào `HoaDon` trước khi gọi DAO. Như vậy hóa đơn không dựa vào số người dùng tự gõ và vẫn chốt giá đã áp dụng.

### Cập nhật database an toàn

`them_dichvu.sql` là script bổ sung cho database đã có dữ liệu: tạo hai bảng mới nếu chưa có, thêm dịch vụ mẫu Internet/máy giặt nếu chưa tồn tại. Script này không xóa bảng nghiệp vụ hiện tại. `quanlynhatro.sql` cũng có schema và dữ liệu mẫu mới cho cài đặt sạch; lưu ý script đó vẫn có các lệnh DROP bảng nghiệp vụ nên không chạy trên database đang cần giữ dữ liệu.

`SuDungDichVu` có khóa ngoại tới Phong và DichVu, nên DB không cho xóa phòng/dịch vụ đang được dùng. Nút Xóa dịch vụ xử lý trường hợp bị ràng buộc này bằng lời nhắc chuyển sang Ngừng phục vụ. Cột `DonGiaApDung` và `DonViTinhApDung` không phải giá hiện thời của danh mục; chúng là snapshot lịch sử.
