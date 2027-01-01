# Quy tắc phát triển Quản lý nhà trọ

Các quy tắc này áp dụng cho phần bổ sung CRUD vào dự án NetBeans Ant hiện tại. Quy ước Java dựa trên slide chương 1, 2, 3 và 5. Quy ước Swing dựa trên bài Java Swing, phần GUI Builder. Cách tổ chức model, DAO và xử lý form tham khảo bài QuanLySinhVien.

## Cấu trúc và cách đặt tên

- Giữ bốn package `app.model`, `app.dao`, `app.ui` và `app.db`. Mỗi chức năng có model, DAO và form riêng theo cấu trúc đang dùng, ví dụ `Xe`, `XeDAO` và `XeForm`.
- Dùng PascalCase cho lớp, camelCase cho biến và phương thức, chữ thường cho package, UPPER_SNAKE_CASE cho hằng. Dùng tiếng Việt không dấu cho tên nghiệp vụ, ví dụ `bienSo`, `maXe`, `ngayDangKy`. Nhãn hiển thị dùng tiếng Việt có dấu.
- Dùng tiền tố theo loại thành phần Swing, ví dụ `lblBienSo`, `txtBienSo`, `btnThem`, `pnlThongTin`, `cboNguoiThue`, `spnSoLuong` và `tblXe`.
- Bám tên hàm quen thuộc trong bài mẫu như `docForm`, `napBang`, `chonDong`, `lamMoi`, `layTatCa`, `timKiem`, `them`, `sua`, `xoa`. Dùng `conn`, `ps`, `rs` cho biến JDBC như dự án hiện tại.
- Model dùng thuộc tính `private`, hàm khởi tạo, getter và setter khi cần. Viết luồng trực tiếp trong các lớp hiện có, ưu tiên câu lệnh và vòng lặp dễ trình bày khi bảo vệ bài.

## Giao diện Swing và NetBeans

- Mỗi form có cặp `.java` và `.form` đồng bộ. Khai báo trường nhập, nút, bảng và bố cục trong GUI Builder để chỉnh được bằng Design. Viết xử lý sự kiện và nghiệp vụ bên ngoài vùng mã do NetBeans sinh.
- Tổ chức màn hình theo mẫu nhập liệu, nút thao tác và bảng danh sách. Dùng combo box khi chọn dữ liệu liên quan và spinner khi nhập số có giới hạn. Khi chọn một dòng, đưa dữ liệu lên form để xem hoặc sửa. Dùng `JOptionPane` để báo lỗi dễ hiểu và xác nhận xóa.
- Màn hình chính và từng form phải mở được ở Design. Kiểm tra thao tác kéo hoặc chỉnh thuộc tính một thành phần trên bản kiểm tra, lưu rồi mở lại. Kiểm tra đường mở form và bố cục khi chạy chương trình.

## CRUD và dữ liệu

- Mỗi màn hình CRUD có đủ bốn thao tác Thêm, Sửa, Xóa và Tìm kiếm, kèm bảng hiển thị kết quả. Với dữ liệu đã được chức năng khác tham chiếu hoặc đã chốt, kiểm tra điều kiện xóa và hiển thị lý do khi bị chặn.
- Mỗi thao tác đi theo luồng form → kiểm tra đầu vào → DAO → cập nhật bảng hoặc báo lỗi. Kiểm tra trường bắt buộc, khoảng giá trị, ngày và trùng khóa ở nơi phù hợp. Kiểm tra theo nghiệp vụ của từng màn hình.
- DAO dùng `DBConnect.getConnection()`, `PreparedStatement` và try-with-resources. DAO khai báo `throws SQLException`. Form xử lý ngoại lệ để báo rõ thao tác nào thất bại. Khi một thao tác nghiệp vụ cần ghi nhiều bảng cùng lúc, dùng một giao dịch để các thay đổi thành công hoặc thất bại cùng nhau.
- Duy trì MySQL và tham khảo các cột phù hợp từ cấu trúc SQL Server cũ. Nhóm tự nhập dữ liệu nghiệp vụ. Với dữ liệu liên quan đến phòng và người thuê, đối chiếu các khóa đang dùng như `TenPhong` và `CCCD`. Dùng một file `quanlynhatro.sql` để tạo cấu trúc và bổ sung bảng còn thiếu.
- Hóa đơn lấy tiền điện và nước theo chỉ số của đúng phòng và kỳ. Chặn lập hóa đơn nếu chưa có chỉ số của kỳ đó. Khi kỳ không phát sinh dịch vụ, tiền dịch vụ bằng 0.
- Mỗi người thuê có thể lập hợp đồng riêng trong cùng phòng. Mỗi phòng lập một hóa đơn chung theo tháng. Chốt chỉ số theo đơn giá điện nước dùng chung của đúng tháng và lưu đơn giá đã áp dụng cùng bản chốt.
- Lịch xem trọ lưu ngày hẹn, tên người hẹn, số điện thoại và mô tả yêu cầu. Mã lịch hẹn dùng để nhận diện dòng khi sửa và xóa. Bảng lịch hẹn đứng độc lập.
- Quản lý tài sản dùng chung như camera, đèn hành lang và thiết bị ở sân xe. Ghi vị trí sử dụng chung, số lượng và tình trạng.
- Nghiệm thu bằng cách build dự án, thử thêm/sửa/xóa/tìm kiếm bằng dữ liệu kiểm thử, thử các trường hợp sai hoặc có ràng buộc và đi qua những luồng cũ bị ảnh hưởng.
