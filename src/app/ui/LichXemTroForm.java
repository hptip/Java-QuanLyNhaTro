package app.ui;

// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.dao.LichXemTroDAO;
import app.model.LichXemTro;
// Dùng các lớp thư viện chuẩn của Java.
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.sql.SQLException;
import java.util.List;
// Dùng các thành phần Swing để tạo giao diện.
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

// Form kế thừa JPanel để hiển thị và thao tác với dữ liệu lịch xem trọ.
public class LichXemTroForm extends JPanel {
    // Hằng định dạng ngày dùng chung khi đọc ô nhập và hiển thị.
    private static final DateTimeFormatter DINH_DANG_NGAY =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    // Đối tượng DAO để làm việc với dữ liệu lịch xem trọ.
    private final LichXemTroDAO dao = new LichXemTroDAO();
    // Giữ các bản ghi theo thứ tự đang hiển thị trong bảng.
    private List<LichXemTro> danhSach = List.of();
    // Giữ bản ghi đang chọn để Sửa hoặc Xóa đúng dòng.
    private LichXemTro dongDaChon;
    // Mô hình giữ tên cột và các dòng của JTable.
    private final DefaultTableModel modelBang;

    // Hàm khởi tạo giao diện, gắn sự kiện và nạp dữ liệu ban đầu.
    public LichXemTroForm() {
        // Tạo các thành phần giao diện từ mã NetBeans sinh.
        initComponents();
        // Khai báo tên cột và mô hình dữ liệu của bảng.
        modelBang = new DefaultTableModel(new String[]{
            "Ngày hẹn", "Tên người hẹn", "Số điện thoại", "Mô tả yêu cầu"
        }, 0) {
            @Override
            // Quy định ô trong bảng có thể sửa trực tiếp hay không.
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
        // Dùng model làm nguồn dữ liệu hiển thị của JTable.
        tblLichXemTro.setModel(modelBang);
        // Lắng nghe khi người dùng đổi dòng đang chọn trong bảng.
        tblLichXemTro.getSelectionModel().addListSelectionListener(suKien -> {
            // Chỉ đọc dòng sau khi thao tác chọn đã ổn định.
            if (!suKien.getValueIsAdjusting()) {
                chonDong();
            }
        });
        // Bấm Thêm để lưu một bản ghi mới.
        btnThem.addActionListener(suKien -> luu(false));
        // Bấm Sửa để lưu các thay đổi trên dòng đang chọn.
        btnSua.addActionListener(suKien -> luu(true));
        // Bấm Xóa để bắt đầu xác nhận và xóa dòng đã chọn.
        btnXoa.addActionListener(suKien -> xoa());
        // Bấm Tìm để chạy lại truy vấn với từ khóa đang nhập.
        btnTim.addActionListener(suKien -> napBang());
        // Nhấn Enter trong ô tìm kiếm cũng nạp lại bảng.
        txtTimKiem.addActionListener(suKien -> napBang());
        // Bấm Làm mới để tải lại danh sách và đặt lại form.
        btnLamMoi.addActionListener(suKien -> napLai());
        // Ở chế độ Design, dựng giao diện mà không cần truy vấn database.
        if (java.beans.Beans.isDesignTime()) {
            // Đặt lại ô nhập và bỏ trạng thái chọn dòng.
            lamMoi();
        } else {
            napLai();
        }
    }

    // Xóa bộ lọc và tải lại dữ liệu của màn hình.
    private void napLai() {
        // Làm trống ô từ khóa tìm kiếm.
        txtTimKiem.setText("");
        // Nạp lại bảng để hiển thị kết quả mới nhất.
        napBang();
    }

    // Tìm dữ liệu theo ô Tìm kiếm và thay các dòng đang hiển thị.
    private void napBang() {
        try {
            // Lấy từ khóa từ ô nhập và tìm trong cơ sở dữ liệu.
            danhSach = dao.timKiem(txtTimKiem.getText().trim());
            // Đặt lại ô nhập và bỏ trạng thái chọn dòng.
            lamMoi();
            // Xóa các dòng đang hiển thị trước khi nạp kết quả mới.
            modelBang.setRowCount(0);
            // Duyệt từng bản ghi trong danh sách.
            for (LichXemTro duLieu : danhSach) {
                // Đưa các giá trị lên bảng theo thứ tự các cột.
                modelBang.addRow(new Object[]{
                    duLieu.getNgayHen().format(DINH_DANG_NGAY), duLieu.getTenNguoiHen(), duLieu.getSoDienThoai(),
                    duLieu.getMoTaYeuCau()
                });
            }
        } catch (SQLException loi) {
            // Nhận lỗi từ DAO và đưa thông báo lên form.
            baoLoi(loi);
        }
    }

    // Lấy bản ghi của dòng được chọn và điền ngược lên các ô nhập.
    private void chonDong() {
        // Lấy vị trí của dòng đang chọn. Giá trị -1 nghĩa là chưa chọn.
        int dong = tblLichXemTro.getSelectedRow();
        // Bỏ qua khi chưa có dòng hợp lệ được chọn.
        if (dong < 0 || dong >= danhSach.size()) {
            return;
        }
        // Lấy bản ghi Java tương ứng với vị trí dòng trên bảng.
        dongDaChon = danhSach.get(dong);
        // Hiển thị ngày hẹn trên form.
        txtNgayHen.setText(dongDaChon.getNgayHen().format(DINH_DANG_NGAY));
        // Hiển thị tên người hẹn trên form.
        txtTenNguoiHen.setText(dongDaChon.getTenNguoiHen());
        // Hiển thị số điện thoại trên form.
        txtSoDienThoai.setText(dongDaChon.getSoDienThoai());
        // Hiển thị mô tả yêu cầu trên form.
        txtMoTaYeuCau.setText(dongDaChon.getMoTaYeuCau());
    }

    // Đọc ô nhập, kiểm tra dữ liệu và tạo đối tượng để lưu.
    private LichXemTro docForm() {
        // Tạo đối tượng sẽ nhận các giá trị từ ô nhập.
        LichXemTro duLieu = new LichXemTro();
        // Chuyển chuỗi ngày hoặc tháng thành kiểu ngày trước khi lưu.
        duLieu.setNgayHen(LocalDate.parse(txtNgayHen.getText().trim(), DINH_DANG_NGAY));
        // Đọc tên người hẹn và bỏ khoảng trắng ở hai đầu.
        String tenNguoiHen = txtTenNguoiHen.getText().trim();
        // Yêu cầu tên người hẹn có từ 1 đến 100 ký tự.
        if (tenNguoiHen.isEmpty() || tenNguoiHen.length() > 100) {
            throw new IllegalArgumentException("Tên người hẹn cần từ 1 đến 100 ký tự.");
        }
        // Gán tên người hẹn vào đối tượng trước khi lưu.
        duLieu.setTenNguoiHen(tenNguoiHen);
        // Đọc số điện thoại và bỏ khoảng trắng ở hai đầu.
        String soDienThoai = txtSoDienThoai.getText().trim();
        // Kiểm tra số điện thoại sau khi bỏ dấu ngăn cách.
        if (!soDienThoai.replaceAll("[ .-]", "").matches("\\+?\\d{8,15}")) {
            throw new IllegalArgumentException("Hãy nhập số điện thoại hợp lệ.");
        }
        // Gán số điện thoại vào đối tượng trước khi lưu.
        duLieu.setSoDienThoai(soDienThoai);
        // Đọc mô tả yêu cầu và bỏ khoảng trắng ở hai đầu.
        String moTaYeuCau = txtMoTaYeuCau.getText().trim();
        // Giới hạn mô tả yêu cầu trong 500 ký tự.
        if (moTaYeuCau.length() > 500) {
            throw new IllegalArgumentException("Mô tả yêu cầu tối đa 500 ký tự.");
        }
        // Gán mô tả yêu cầu vào đối tượng trước khi lưu.
        duLieu.setMoTaYeuCau(moTaYeuCau);
        // Trả đối tượng đã đọc xong để chuyển xuống DAO.
        return duLieu;
    }

    // Dùng chung luồng kiểm tra và lưu cho hai nút Thêm, Sửa.
    private void luu(boolean dangSua) {
        // Sửa cần có khóa của dòng đã chọn trước đó.
        if (dangSua && dongDaChon == null) {
            // Hiện thông báo kết quả hoặc lỗi cho người dùng.
            JOptionPane.showMessageDialog(this, "Chọn dòng cần sửa.");
            return;
        }
        try {
            // Kiểm tra các ô và chuyển dữ liệu nhập thành đối tượng.
            LichXemTro duLieu = docForm();
            boolean daLuu;
            // Nhánh sửa dùng khóa cũ để cập nhật đúng bản ghi.
            if (dangSua) {
                // Giữ lại mã của dòng đã chọn để sửa đúng bản ghi.
                duLieu.setMaLichHen(dongDaChon.getMaLichHen());
                // Gọi DAO để ghi thay đổi vào dòng đã chọn.
                daLuu = dao.sua(duLieu);
            } else {
                // Gọi DAO để thêm bản ghi mới.
                daLuu = dao.them(duLieu);
            }
            // Báo lỗi nếu thao tác ghi không tác động dòng nào.
            if (!daLuu) {
                throw new SQLException("Không tìm thấy dòng cần lưu. Hãy làm mới danh sách.");
            }
            // Nạp lại bảng để hiển thị kết quả mới nhất.
            napBang();
        } catch (DateTimeParseException loi) {
            // Bắt lỗi khi chuỗi ngày hoặc kỳ không đúng.
            // Hiện thông báo kết quả hoặc lỗi cho người dùng.
            JOptionPane.showMessageDialog(this, "Ngày cần đúng định dạng dd/MM/yyyy.");
        } catch (SQLException | IllegalArgumentException loi) {
            // Nhận lỗi từ DAO và đưa thông báo lên form.
            baoLoi(loi);
        }
    }

    // Xác nhận với chủ trọ rồi xóa bản ghi đang chọn.
    private void xoa() {
        // Cần chọn một dòng để xác định bản ghi cần xử lý.
        if (dongDaChon == null) {
            // Hiện thông báo kết quả hoặc lỗi cho người dùng.
            JOptionPane.showMessageDialog(this, "Chọn dòng cần xóa.");
            return;
        }
        // Hiện câu hỏi xác nhận trước khi xóa.
        int xacNhan = JOptionPane.showConfirmDialog(this, "Xóa dòng đã chọn?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        // Chỉ xóa dữ liệu khi người dùng đã xác nhận.
        if (xacNhan != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (!dao.xoa(dongDaChon.getMaLichHen())) {
                throw new SQLException("Dòng đã bị xóa. Hãy làm mới danh sách.");
            }
            // Nạp lại bảng để hiển thị kết quả mới nhất.
            napBang();
        } catch (SQLException loi) {
            // Nhận lỗi từ DAO và đưa thông báo lên form.
            baoLoi(loi);
        }
    }

    // Bỏ dòng đang chọn và trả các ô nhập về giá trị ban đầu.
    private void lamMoi() {
        dongDaChon = null;
        // Bỏ chọn dòng hiện tại khi làm mới form.
        tblLichXemTro.clearSelection();
        // Đặt ngày hẹn về ngày hoặc kỳ hiện tại.
        txtNgayHen.setText(LocalDate.now().format(DINH_DANG_NGAY));
        // Làm trống ô tên người hẹn.
        txtTenNguoiHen.setText("");
        // Làm trống ô số điện thoại.
        txtSoDienThoai.setText("");
        // Làm trống ô mô tả yêu cầu.
        txtMoTaYeuCau.setText("");
    }

    // Hiển thị thông báo giúp người dùng biết vì sao thao tác thất bại.
    private void baoLoi(Exception loi) {
        String thongBao = loi.getMessage();
        if (loi instanceof SQLException) {
            SQLException loiSQL = (SQLException) loi;
            // Mã 1062 báo giá trị trùng khóa chính hoặc khóa duy nhất.
            if (loiSQL.getErrorCode() == 1062) {
                thongBao = "Dữ liệu đã tồn tại. Kiểm tra lại thông tin bị trùng.";
            // MariaDB/MySQL dùng mã 1451 khi khóa ngoại chặn thao tác xóa.
            } else if (loiSQL.getErrorCode() == 1451) {
                thongBao = "Dữ liệu đang được sử dụng ở chức năng khác.";
            }
        }
        // Hiện thông báo kết quả hoặc lỗi cho người dùng.
        JOptionPane.showMessageDialog(this, thongBao, "Lịch xem trọ", JOptionPane.ERROR_MESSAGE);
    }

    // NetBeans tạo giao diện ở đây theo thiết kế của tệp .form. Chỉnh bằng tab Design.
    // new tạo thành phần, add gắn vào vùng chứa và setBounds đặt vị trí, kích thước.
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlThongTin = new javax.swing.JPanel();
        lblNgayHen = new javax.swing.JLabel();
        txtNgayHen = new javax.swing.JTextField();
        lblTenNguoiHen = new javax.swing.JLabel();
        txtTenNguoiHen = new javax.swing.JTextField();
        lblSoDienThoai = new javax.swing.JLabel();
        txtSoDienThoai = new javax.swing.JTextField();
        lblMoTaYeuCau = new javax.swing.JLabel();
        txtMoTaYeuCau = new javax.swing.JTextField();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTimKiem = new javax.swing.JLabel();
        txtTimKiem = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        scrLichXemTro = new javax.swing.JScrollPane();
        tblLichXemTro = new javax.swing.JTable();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setLayout(new java.awt.BorderLayout(8, 8));

        pnlThongTin.setBorder(javax.swing.BorderFactory.createTitledBorder("Lịch xem trọ"));
        pnlThongTin.setPreferredSize(new java.awt.Dimension(805, 151));
        pnlThongTin.setLayout(null);

        lblNgayHen.setText("Ngày hẹn (dd/MM/yyyy)");
        pnlThongTin.add(lblNgayHen);
        lblNgayHen.setBounds(15, 25, 154, 28);
        pnlThongTin.add(txtNgayHen);
        txtNgayHen.setBounds(170, 25, 224, 28);

        lblTenNguoiHen.setText("Tên người hẹn");
        pnlThongTin.add(lblTenNguoiHen);
        lblTenNguoiHen.setBounds(405, 25, 154, 28);
        pnlThongTin.add(txtTenNguoiHen);
        txtTenNguoiHen.setBounds(560, 25, 224, 28);

        lblSoDienThoai.setText("Số điện thoại");
        pnlThongTin.add(lblSoDienThoai);
        lblSoDienThoai.setBounds(15, 63, 154, 28);
        pnlThongTin.add(txtSoDienThoai);
        txtSoDienThoai.setBounds(170, 63, 224, 28);

        lblMoTaYeuCau.setText("Mô tả yêu cầu");
        pnlThongTin.add(lblMoTaYeuCau);
        lblMoTaYeuCau.setBounds(405, 63, 154, 28);
        pnlThongTin.add(txtMoTaYeuCau);
        txtMoTaYeuCau.setBounds(560, 63, 224, 28);

        btnThem.setText("Thêm");
        pnlThongTin.add(btnThem);
        btnThem.setBounds(15, 106, 75, 28);

        btnSua.setText("Sửa");
        pnlThongTin.add(btnSua);
        btnSua.setBounds(97, 106, 75, 28);

        btnXoa.setText("Xóa");
        pnlThongTin.add(btnXoa);
        btnXoa.setBounds(179, 106, 75, 28);

        btnLamMoi.setText("Làm mới");
        pnlThongTin.add(btnLamMoi);
        btnLamMoi.setBounds(270, 106, 94, 28);

        lblTimKiem.setText("Tìm kiếm:");
        pnlThongTin.add(lblTimKiem);
        lblTimKiem.setBounds(405, 106, 70, 28);
        pnlThongTin.add(txtTimKiem);
        txtTimKiem.setBounds(480, 106, 225, 28);

        btnTim.setText("Tìm");
        pnlThongTin.add(btnTim);
        btnTim.setBounds(713, 106, 71, 28);

        add(pnlThongTin, java.awt.BorderLayout.NORTH);

        scrLichXemTro.setViewportView(tblLichXemTro);

        add(scrLichXemTro, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Các biến dưới đây là thành phần được tạo trong initComponents.
    // lbl là nhãn, txt là ô nhập, cbo là danh sách chọn, spn là ô số hoặc ngày.
    // btn là nút, pnl là panel, tbl là bảng và scr là vùng cuộn.
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTim;
    private javax.swing.JButton btnXoa;
    private javax.swing.JLabel lblMoTaYeuCau;
    private javax.swing.JLabel lblNgayHen;
    private javax.swing.JLabel lblSoDienThoai;
    private javax.swing.JLabel lblTenNguoiHen;
    private javax.swing.JLabel lblTimKiem;
    private javax.swing.JPanel pnlThongTin;
    private javax.swing.JScrollPane scrLichXemTro;
    private javax.swing.JTable tblLichXemTro;
    private javax.swing.JTextField txtMoTaYeuCau;
    private javax.swing.JTextField txtNgayHen;
    private javax.swing.JTextField txtSoDienThoai;
    private javax.swing.JTextField txtTenNguoiHen;
    private javax.swing.JTextField txtTimKiem;
    // End of variables declaration//GEN-END:variables
}
