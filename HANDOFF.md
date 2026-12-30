# Bàn giao dự án Quản lý nhà trọ

## Trạng thái cần xử lý trước tiên

Trước lần cập nhật dịch vụ, người dùng thấy vùng nội dung `QuanLyNhaTro` trống trong NetBeans Design. Metadata form chính vừa được chỉnh lại để thêm constraint North/Center và bỏ layout bị gán lên các form con custom. Chưa mở lại NetBeans để xác nhận kết quả. Không được kết luận Design hoạt động chỉ vì build thành công: build không kiểm tra NetBeans GUI Builder.

Lịch sử chẩn đoán của `src/app/ui/QuanLyNhaTro.form`:

- NetBeans từng lưu năm tab con dưới dạng `<Container class="app.ui.*Form">` và thêm `DesignBorderLayout` cho từng container.
- Trước đây metadata tab dùng `tab1` ... `tab5` làm cả tên hiển thị; hiện title đã đặt tiếng Việt còn tên nội bộ vẫn là `tab1` ... `tab7`.
- Metadata cũ thiếu constraint BorderLayout North/Center/South; hiện tiêu đề có North, tabs có Center và chân trang đã bỏ.
- Lịch sử lỗi trong NetBeans là: `Error in loading component: [JFrame]->tabs->pnlPhong` (tương tự bốn form khác), `Failed to initialize layout of this container.`
- Trước đó đã thử đổi custom child thành `<Component>`, nhưng lần NetBeans lưu sau đã chuyển về `<Container>` và vẫn trống. Có thể Designer đã ghi đè metadata khi mở/lưu form.
- Java runtime trong `QuanLyNhaTro.java` đặt BorderLayout, add tiêu đề NORTH và tabs CENTER. Các tab mới Dịch vụ/Sử dụng dịch vụ đã thêm bằng form con.

Ưu tiên kế tiếp là mở và kiểm tra form chính cùng hai form mới trong NetBeans Form Editor. Nếu còn lỗi, lấy exception chi tiết rồi điều chỉnh schema `.form` theo phiên bản NetBeans. Bảo toàn đồng bộ `initComponents()` và metadata `.form`; không sửa một phía rồi để NetBeans sinh lại phía còn lại.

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

## Bổ sung quản lý dịch vụ

Đã thêm hai luồng mới theo yêu cầu:

- Danh mục dịch vụ có tên, đơn vị tính, đơn giá hiện tại và trạng thái `Đang phục vụ`/`Ngừng phục vụ`. Có nút xóa; khóa ngoại ngăn xóa nếu dịch vụ đã có lịch sử, khi đó đổi trạng thái để giữ lịch sử.
- Mỗi lần dùng được ghi riêng theo phòng, dịch vụ, ngày và số lượng. Bản ghi chụp đơn giá và đơn vị tính tại thời điểm lưu.
- Khi lưu hóa đơn, `TienDichVu` được tính bằng tổng `SoLuong * DonGiaApDung` trong phòng và kỳ hóa đơn. Trường này khóa nhập trên UI.
- Tạo UI trong `DichVuForm` và `SuDungDichVuForm`, mỗi form có metadata `.form` riêng. Tab mới là `Dịch vụ` và `Sử dụng dịch vụ`.
- `them_dichvu.sql` là script bổ sung an toàn cho database đã có dữ liệu; `quanlynhatro.sql` đã được cập nhật cho cài đặt sạch và vẫn có lệnh DROP các bảng nghiệp vụ.
- `GIAI-THICH-CODE.md` có phần giải thích riêng cho model/DAO/UI/SQL dịch vụ.

Metadata form chính đã được chỉnh: đặt tiêu đề North, tabs Center và bỏ layout metadata bị gán lên các form con custom. Chưa xác nhận trực tiếp bằng NetBeans Form Editor; cần mở Design để kiểm tra các form con và form chính sau khi nạp project.
