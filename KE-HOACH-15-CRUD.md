# Phân công và triển khai 15 CRUD

| Thành viên | Ba màn hình | Luồng phụ trách |
|---|---|---|
| Đinh Cao Hùng | Phòng, Người thuê, Hợp đồng | Bộ lõi: khai báo phòng, tạo hồ sơ người thuê và lập hợp đồng nối hai bảng này. |
| Lê Quang Huy | Dịch vụ, Sử dụng dịch vụ, Hóa đơn | Chuỗi tiền: khai báo dịch vụ, ghi lượt sử dụng và lập hóa đơn theo phòng, theo tháng. |
| Bùi Hoàng Anh | Đơn giá điện nước, Chỉ số điện nước, Lịch xem trọ | Nhập đơn giá theo tháng, chốt chỉ số từng phòng, ghi lịch khách đến xem trọ. |
| Phạm Mạnh Hùng | Tài sản chung, Sự cố, Nhà cung cấp | Nhóm vận hành: tra cứu tài sản chung, sự cố theo phòng và đơn vị cung cấp hoặc sửa chữa. |
| Đặng Quốc Anh | Xe, Nội quy, Vi phạm nội quy | Đăng ký xe cho người thuê, quản lý nội quy và ghi nhận vi phạm. |

Mỗi màn hình có Thêm, Sửa, Xóa và Tìm kiếm. Lịch xem trọ, Tài sản chung và Nhà cung cấp là các danh mục độc lập. Xe và Vi phạm nội quy chọn người thuê từ danh sách hiện có. Vi phạm nội quy chọn thêm quy định liên quan.

## Quan hệ giữa các nhóm

- Phòng và Người thuê là hai bảng gốc. Mọi bạn khác đều chọn hai bảng này trong combobox. Đinh Cao Hùng làm xong trước hoặc chốt trước tên hàm trong `PhongDAO`, `NguoiThueDAO`, `HopDongDAO` (ví dụ `layTatCa()`).
- Hóa đơn (Lê Quang Huy) đọc Hợp đồng của Đinh Cao Hùng, chỉ số điện nước của Bùi Hoàng Anh qua `ChiSoDienNuocDAO.layTheoKy()` và lượt sử dụng dịch vụ của chính nhóm mình qua `SuDungDichVuDAO`.
- Xe và Vi phạm nội quy (Đặng Quốc Anh) đọc Người thuê của Đinh Cao Hùng. Vi phạm nội quy đọc thêm Nội quy cùng nhóm.
- Đơn giá và Chỉ số điện nước (Bùi Hoàng Anh) đọc Phòng của Đinh Cao Hùng. Lịch xem trọ cũng chỉ đọc Phòng.
- Phạm Mạnh Hùng không phụ thuộc bạn khác.

## Thứ tự tích hợp

1. Đinh Cao Hùng làm bộ lõi: Phòng, Người thuê, Hợp đồng.
2. Bùi Hoàng Anh làm Đơn giá điện nước rồi Chỉ số điện nước, sau đó làm Lịch xem trọ.
3. Lê Quang Huy làm Dịch vụ, Sử dụng dịch vụ rồi Hóa đơn. Hóa đơn cần đơn giá và chỉ số của Bùi Hoàng Anh.
4. Phạm Mạnh Hùng và Đặng Quốc Anh làm song song sau khi có Người thuê và Phòng.

## Việc chung của từng màn hình

1. Tạo bảng mới và form NetBeans. Thêm tab vào màn hình chính và nạp nội dung khi mở tab.
2. Khai báo đơn giá điện nước tháng. Nhập chỉ số cũ và mới của một phòng trong tháng đó. Bản chốt lưu đơn giá đã áp dụng, tiền được tính từ lượng tiêu thụ nhân với đơn giá.
3. Lập hóa đơn từ số liệu của đúng phòng và tháng. Tiền dịch vụ mặc định bằng 0 khi chưa phát sinh. Hóa đơn đã lưu trước khi có bảng chỉ số vẫn sửa được trên đúng phòng và kỳ với số điện nước đã lưu.
4. Kiểm tra build, form Design và các thao tác từ lịch xem trọ đến hóa đơn.

## Cập nhật cơ sở dữ liệu

- Dùng `quanlynhatro.sql` để tạo đủ cấu trúc khi cài mới hoặc bổ sung các bảng còn thiếu cho bản hiện tại. Script giữ nguyên dữ liệu và tài khoản đã có.
- Cài mới có tài khoản đăng nhập mẫu. Nhóm tự nhập dữ liệu nghiệp vụ. Khi thử lập hóa đơn, nhập đơn giá trước rồi chốt chỉ số cho phòng và tháng cần lập.
