# Phân công và triển khai 15 CRUD

| Thành viên | Ba màn hình | Luồng phụ trách |
|---|---|---|
| 1 | Phòng, Đơn giá điện nước, Chỉ số điện nước | Khai báo phòng và đơn giá theo tháng, sau đó chốt điện nước từng phòng. |
| 2 | Lịch xem trọ, Người thuê, Hợp đồng | Chủ trọ ghi lịch xem, tạo hồ sơ và lập hợp đồng riêng cho từng người thuê. |
| 3 | Dịch vụ, Sử dụng dịch vụ, Hóa đơn | Khai báo dịch vụ, ghi lượt sử dụng và lập một hóa đơn cho mỗi phòng theo tháng. |
| 4 | Tài sản chung, Sự cố, Nhà cung cấp | Tra cứu tài sản chung, sự cố theo phòng và đơn vị cung cấp hoặc sửa chữa. |
| 5 | Xe, Nội quy, Vi phạm nội quy | Đăng ký xe cho người thuê, quản lý nội quy và ghi nhận vi phạm. |

Mỗi màn hình có Thêm, Sửa, Xóa và Tìm kiếm. Lịch xem trọ, Tài sản chung và Nhà cung cấp là các danh mục độc lập. Xe và Vi phạm nội quy chọn người thuê từ danh sách hiện có. Vi phạm nội quy chọn thêm quy định liên quan.

## Thứ tự tích hợp

1. Tạo bảng mới và form NetBeans. Thêm tab vào màn hình chính và nạp nội dung khi mở tab.
2. Khai báo đơn giá điện nước tháng. Nhập chỉ số cũ và mới của một phòng trong tháng đó. Bản chốt lưu đơn giá đã áp dụng, tiền được tính từ lượng tiêu thụ nhân với đơn giá.
3. Lập hóa đơn từ số liệu của đúng phòng và tháng. Tiền dịch vụ mặc định bằng 0 khi chưa phát sinh. Hóa đơn đã lưu trước khi có bảng chỉ số vẫn sửa được trên đúng phòng và kỳ với số điện nước đã lưu.
4. Kiểm tra build, form Design và các thao tác từ lịch xem trọ đến hóa đơn.

## Cập nhật cơ sở dữ liệu

- Dùng `quanlynhatro.sql` để tạo đủ cấu trúc khi cài mới hoặc bổ sung các bảng còn thiếu cho bản hiện tại. Script giữ nguyên dữ liệu và tài khoản đã có.
- Cài mới có tài khoản đăng nhập mẫu. Nhóm tự nhập dữ liệu nghiệp vụ. Khi thử lập hóa đơn, nhập đơn giá trước rồi chốt chỉ số cho phòng và tháng cần lập.
