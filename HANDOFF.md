# Bàn giao dự án Quản lý nhà trọ

## Trạng thái cần xử lý trước tiên

Người dùng vẫn thấy `QuanLyNhaTro.java` trống trong NetBeans Design. Chưa giải quyết được vấn đề này. Không được kết luận rằng Design đã hoạt động chỉ vì `ant jar` build thành công: build không kiểm tra NetBeans GUI Builder.

Tệp `src/app/ui/QuanLyNhaTro.form` hiện cần được xem là nguồn lỗi chính:

- NetBeans đang lưu năm tab con dưới dạng `<Container class="app.ui.*Form">` và thêm `DesignBorderLayout` cho từng container.
- Metadata tab đã bị đổi về `tab1` ... `tab5`, không còn nhãn tiếng Việt.
- Metadata không thể hiện các constraint BorderLayout North/Center/South cho tiêu đề, tab và chân trang.
- Lịch sử lỗi trong NetBeans là: `Error in loading component: [JFrame]->tabs->pnlPhong` (tương tự bốn form khác), `Failed to initialize layout of this container.`
- Trước đó đã thử đổi custom child thành `<Component>`, nhưng lần NetBeans lưu sau đã chuyển về `<Container>` và vẫn trống. Có thể Designer đã ghi đè metadata khi mở/lưu form.
- Java runtime trong `QuanLyNhaTro.java` đã được chỉnh để set `BorderLayout`, add tiêu đề NORTH, tabs CENTER, chân trang SOUTH, và tên tab tiếng Việt. Lần build sau đó thành công. Đây chỉ xác nhận compile, chưa xác nhận Design.

Ưu tiên xử lý bằng cách mở và kiểm tra exception chi tiết trong NetBeans Form Editor, rồi sửa `.form` theo đúng schema mà phiên bản NetBeans đang dùng. Cần bảo toàn đồng bộ phần `initComponents()` được đánh dấu Generated Code và metadata `.form`; tránh sửa một phía rồi để NetBeans sinh lại phía còn lại. Người dùng muốn nhìn thấy được và chỉnh sửa bố cục bằng Design kéo thả, không chỉ chạy đúng ở runtime.

## Việc vừa làm ở các form con

Các vùng nhập liệu đã được thu gọn và bố trí theo hai cột để chừa thêm diện tích cho bảng:

- `src/app/ui/PhongForm.java`: cao vùng nhập khoảng 150 px.
- `src/app/ui/NguoiThueForm.java`: khoảng 185 px.
- `src/app/ui/HopDongForm.java`: khoảng 215 px, 4 hàng dữ liệu hai cột.
- `src/app/ui/HoaDonForm.java`: khoảng 215 px; bảng được chuyển từ `BorderLayout.PAGE_END` sang `CENTER`.
- `src/app/ui/SuCoForm.java`: khoảng 185 px.

Các form con dựng component bằng `setBounds()` trên panel null layout. Bản build gần nhất thành công với cảnh báo javac về `-source 17` và unchecked operations trong `HoaDonForm.java`. Chưa xác minh trực quan runtime sau chỉnh sửa.

## Cấu trúc và luồng chính

- NetBeans Ant project, entry point `app.ui.LoginForm` (`nbproject/project.properties`).
- `LoginForm` gọi `TaiKhoanDAO.dangNhap()`, sau thành công dispose login rồi tạo `QuanLyNhaTro`.
- `QuanLyNhaTro` chứa các tab: Phòng, Người thuê, Hợp đồng, Hóa đơn, Sự cố.
- Các form con gọi DAO; kết nối DB ở `src/app/db/DBConnect.java`, URL hiện là `jdbc:mysql://localhost:3306/quanlynhatro_demo...`.
- Có `quanlynhatro.sql`, `cap_nhat_tai_khoan.sql`, `src/app/dao/TaiKhoanDAO.java`.
- Build đã dùng: JDK `C:\Program Files\Java\jdk-25.0.5.0.3`; Ant `C:\Program Files\Apache NetBeans\extide\ant\bin\ant.bat`; lệnh `ant -f build.xml jar`.

## Ưu tiên và yêu cầu đã nêu

- NetBeans là IDE chính; cần giữ khả năng chỉnh sửa UI bằng Design kéo thả.
- Đặt tên dễ hiểu, nhưng đoạn code tương tự bài tập thì bám cách đặt tên bài tập (ví dụ `Connection conn`, `PreparedStatement ps`).
- Không giữ các lớp khung thừa `FormSupport` hoặc `GiaoDien.java`; người dùng muốn UI ở trực tiếp các form.
- Tài khoản đăng nhập là `admin` (không dấu), mật khẩu lưu dạng băm.
- Spinner cho số phòng và trường số để giảm nhập sai.
- Dữ liệu mẫu cần thực tế như dữ liệu nhà trọ, không ghi nhãn “mô phỏng”.
- Người dùng từng yêu cầu hạn chế Computer Use vì tốn hạn mức/thời gian. Ưu tiên kiểm tra bằng mã nguồn/command line; nếu cần xác nhận Design UI thì phải giải thích giới hạn rõ ràng, không nói đã xem trực quan khi chưa thực sự xem.

## Lưu ý với trạng thái Git

Working tree có nhiều thay đổi từ các lượt trước, gồm source, `.form`, cấu hình NetBeans, SQL và build artifacts. Không reset hoặc dọn file thay đổi hàng loạt. Tập trung các file nguồn cần thiết và tránh commit nếu chưa được yêu cầu.
