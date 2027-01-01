package app.ui;

// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.dao.XeDAO;
import app.model.Xe;
import app.dao.NguoiThueDAO;
import app.model.NguoiThue;
// Dùng các lớp thư viện chuẩn của Java.
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
// Dùng các thành phần Swing để tạo giao diện.
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

// Form kế thừa JPanel để hiển thị và thao tác với dữ liệu xe.
public class XeForm extends JPanel {
    // Hằng định dạng ngày dùng chung khi đọc ô nhập và hiển thị.
    private static final DateTimeFormatter DINH_DANG_NGAY =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    // Đối tượng DAO để làm việc với dữ liệu xe.
    private final XeDAO dao = new XeDAO();
    // Đối tượng DAO để làm việc với dữ liệu người thuê.
    private final NguoiThueDAO nguoiThueDAO = new NguoiThueDAO();
    // Bảng tra họ tên theo CCCD đã nạp từ Người thuê.
    private final Map<String, String> tenTheoCCCD = new HashMap<>();
    // Giữ các bản ghi theo thứ tự đang hiển thị trong bảng.
    private List<Xe> danhSach = List.of();
    // Giữ bản ghi đang chọn để Sửa hoặc Xóa đúng dòng.
    private Xe dongDaChon;
    // Mô hình giữ tên cột và các dòng của JTable.
    private final DefaultTableModel modelBang;

    // Hàm khởi tạo giao diện, gắn sự kiện và nạp dữ liệu ban đầu.
    public XeForm() {
        // Tạo các thành phần giao diện từ mã NetBeans sinh.
        initComponents();
        // Khai báo tên cột và mô hình dữ liệu của bảng.
        modelBang = new DefaultTableModel(new String[]{
            "CCCD", "Tên người thuê", "Biển số", "Loại xe", "Ngày đăng ký", "Ghi chú"
        }, 0) {
            @Override
            // Quy định ô trong bảng có thể sửa trực tiếp hay không.
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
        // Dùng model làm nguồn dữ liệu hiển thị của JTable.
        tblXe.setModel(modelBang);
        // Lắng nghe khi người dùng đổi dòng đang chọn trong bảng.
        tblXe.getSelectionModel().addListSelectionListener(suKien -> {
            // Chỉ đọc dòng sau khi thao tác chọn đã ổn định.
            if (!suKien.getValueIsAdjusting()) {
                chonDong();
            }
        });
        // Khi đổi CCCD, cập nhật ô tên người thuê.
        cboCCCD.addActionListener(suKien -> capNhatTenNguoiThue());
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

    // Nạp lại CCCD và họ tên từ Người thuê rồi tải bảng xe.
    private void napLai() {
        // Làm trống ô từ khóa tìm kiếm.
        txtTimKiem.setText("");
        try {
            List<NguoiThue> danhSachNguoiThue = nguoiThueDAO.layTatCa();
            tenTheoCCCD.clear();
            // Xóa các mục số CCCD trước khi nạp lại.
            cboCCCD.removeAllItems();
            // Duyệt từng bản ghi trong danh sách.
            for (NguoiThue nguoiThue : danhSachNguoiThue) {
                // Lưu cặp CCCD và họ tên để tra nhanh.
                tenTheoCCCD.put(nguoiThue.getCCCD(), nguoiThue.getHoTen());
                // Thêm một mục vào danh sách chọn số CCCD.
                cboCCCD.addItem(nguoiThue.getCCCD());
            }
        } catch (SQLException loi) {
            // Nhận lỗi từ DAO và đưa thông báo lên form.
            baoLoi(loi);
            return;
        }
        // Nạp lại bảng để hiển thị kết quả mới nhất.
        napBang();
    }

    // Đổi CCCD thì điền họ tên tương ứng vào ô chỉ đọc.
    private void capNhatTenNguoiThue() {
        // Đọc số CCCD đang chọn trong combo box.
        String cccd = (String) cboCCCD.getSelectedItem();
        // Hiển thị tên người thuê trên form.
        txtTenNguoiThue.setText(tenTheoCCCD.getOrDefault(cccd, ""));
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
            for (Xe duLieu : danhSach) {
                // Đưa các giá trị lên bảng theo thứ tự các cột.
                modelBang.addRow(new Object[]{
                    duLieu.getCCCD(), tenTheoCCCD.getOrDefault(duLieu.getCCCD(), ""),
                    duLieu.getBienSo(), duLieu.getLoaiXe(),
                    duLieu.getNgayDangKy().format(DINH_DANG_NGAY), duLieu.getGhiChu()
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
        int dong = tblXe.getSelectedRow();
        // Bỏ qua khi chưa có dòng hợp lệ được chọn.
        if (dong < 0 || dong >= danhSach.size()) {
            return;
        }
        // Lấy bản ghi Java tương ứng với vị trí dòng trên bảng.
        dongDaChon = danhSach.get(dong);
        // Bỏ lựa chọn cũ trong danh sách số CCCD.
        cboCCCD.setSelectedIndex(-1);
        // Hiển thị số CCCD trên form.
        cboCCCD.setSelectedItem(dongDaChon.getCCCD());
        // Hiển thị biển số trên form.
        txtBienSo.setText(dongDaChon.getBienSo());
        // Hiển thị loại xe trên form.
        txtLoaiXe.setText(dongDaChon.getLoaiXe());
        // Hiển thị ngày đăng ký trên form.
        txtNgayDangKy.setText(dongDaChon.getNgayDangKy().format(DINH_DANG_NGAY));
        // Hiển thị ghi chú trên form.
        txtGhiChu.setText(dongDaChon.getGhiChu());
    }

    // Đọc ô nhập, kiểm tra dữ liệu và tạo đối tượng để lưu.
    private Xe docForm() {
        // Tạo đối tượng sẽ nhận các giá trị từ ô nhập.
        Xe duLieu = new Xe();
        // Đọc số CCCD đang chọn trong combo box.
        String cccd = (String) cboCCCD.getSelectedItem();
        // Xử lý trường hợp chưa có CCCD.
        if (cccd == null) {
            throw new IllegalArgumentException("Hãy chọn người thuê.");
        }
        // Gán số CCCD vào đối tượng trước khi lưu.
        duLieu.setCCCD(cccd);
        // Đọc biển số và bỏ khoảng trắng ở hai đầu.
        String bienSo = txtBienSo.getText().trim();
        // Yêu cầu biển số có từ 1 đến 20 ký tự.
        if (bienSo.isEmpty() || bienSo.length() > 20) {
            throw new IllegalArgumentException("Biển số cần từ 1 đến 20 ký tự.");
        }
        // Gán biển số vào đối tượng trước khi lưu.
        duLieu.setBienSo(bienSo.toUpperCase(java.util.Locale.ROOT));
        // Đọc loại xe và bỏ khoảng trắng ở hai đầu.
        String loaiXe = txtLoaiXe.getText().trim();
        // Yêu cầu loại xe có từ 1 đến 40 ký tự.
        if (loaiXe.isEmpty() || loaiXe.length() > 40) {
            throw new IllegalArgumentException("Loại xe cần từ 1 đến 40 ký tự.");
        }
        // Gán loại xe vào đối tượng trước khi lưu.
        duLieu.setLoaiXe(loaiXe);
        // Chuyển chuỗi ngày hoặc tháng thành kiểu ngày trước khi lưu.
        duLieu.setNgayDangKy(LocalDate.parse(txtNgayDangKy.getText().trim(), DINH_DANG_NGAY));
        // Đọc ghi chú và bỏ khoảng trắng ở hai đầu.
        String ghiChu = txtGhiChu.getText().trim();
        // Giới hạn ghi chú trong 200 ký tự.
        if (ghiChu.length() > 200) {
            throw new IllegalArgumentException("Ghi chú tối đa 200 ký tự.");
        }
        // Gán ghi chú vào đối tượng trước khi lưu.
        duLieu.setGhiChu(ghiChu);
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
            Xe duLieu = docForm();
            boolean daLuu;
            // Nhánh sửa dùng khóa cũ để cập nhật đúng bản ghi.
            if (dangSua) {
                // Giữ lại mã của dòng đã chọn để sửa đúng bản ghi.
                duLieu.setMaXe(dongDaChon.getMaXe());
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
            if (!dao.xoa(dongDaChon.getMaXe())) {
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
        tblXe.clearSelection();
        // Danh sách có dữ liệu thì có thể chọn lại mục đầu.
        if (cboCCCD.getItemCount() > 0) {
            // Chọn mục đầu tiên cho số CCCD.
            cboCCCD.setSelectedIndex(0);
        }
        // Làm trống ô biển số.
        txtBienSo.setText("");
        // Làm trống ô loại xe.
        txtLoaiXe.setText("");
        // Đặt ngày đăng ký về ngày hoặc kỳ hiện tại.
        txtNgayDangKy.setText(LocalDate.now().format(DINH_DANG_NGAY));
        // Làm trống ô ghi chú.
        txtGhiChu.setText("");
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
        JOptionPane.showMessageDialog(this, thongBao, "Xe", JOptionPane.ERROR_MESSAGE);
    }

    // NetBeans tạo giao diện ở đây theo thiết kế của tệp .form. Chỉnh bằng tab Design.
    // new tạo thành phần, add gắn vào vùng chứa và setBounds đặt vị trí, kích thước.
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlThongTin = new javax.swing.JPanel();
        lblCCCD = new javax.swing.JLabel();
        cboCCCD = new javax.swing.JComboBox<>();
        lblTenNguoiThue = new javax.swing.JLabel();
        txtTenNguoiThue = new javax.swing.JTextField();
        lblBienSo = new javax.swing.JLabel();
        txtBienSo = new javax.swing.JTextField();
        lblLoaiXe = new javax.swing.JLabel();
        txtLoaiXe = new javax.swing.JTextField();
        lblNgayDangKy = new javax.swing.JLabel();
        txtNgayDangKy = new javax.swing.JTextField();
        lblGhiChu = new javax.swing.JLabel();
        txtGhiChu = new javax.swing.JTextField();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTimKiem = new javax.swing.JLabel();
        txtTimKiem = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        scrXe = new javax.swing.JScrollPane();
        tblXe = new javax.swing.JTable();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setLayout(new java.awt.BorderLayout(8, 8));
        pnlThongTin.setBorder(javax.swing.BorderFactory.createTitledBorder("Xe"));
        pnlThongTin.setPreferredSize(new java.awt.Dimension(805, 189));
        pnlThongTin.setLayout(null);

        lblCCCD.setText("CCCD");
        pnlThongTin.add(lblCCCD);
        lblCCCD.setBounds(15, 25, 154, 28);

        pnlThongTin.add(cboCCCD);
        cboCCCD.setBounds(170, 25, 224, 28);

        lblTenNguoiThue.setText("Tên người thuê");
        pnlThongTin.add(lblTenNguoiThue);
        lblTenNguoiThue.setBounds(405, 25, 154, 28);

        txtTenNguoiThue.setEditable(false);
        pnlThongTin.add(txtTenNguoiThue);
        txtTenNguoiThue.setBounds(560, 25, 224, 28);

        lblBienSo.setText("Biển số");
        pnlThongTin.add(lblBienSo);
        lblBienSo.setBounds(15, 63, 154, 28);

        pnlThongTin.add(txtBienSo);
        txtBienSo.setBounds(170, 63, 224, 28);

        lblLoaiXe.setText("Loại xe");
        pnlThongTin.add(lblLoaiXe);
        lblLoaiXe.setBounds(405, 63, 154, 28);

        pnlThongTin.add(txtLoaiXe);
        txtLoaiXe.setBounds(560, 63, 224, 28);

        lblNgayDangKy.setText("Ngày đăng ký (dd/MM/yyyy)");
        pnlThongTin.add(lblNgayDangKy);
        lblNgayDangKy.setBounds(15, 101, 154, 28);

        pnlThongTin.add(txtNgayDangKy);
        txtNgayDangKy.setBounds(170, 101, 224, 28);

        lblGhiChu.setText("Ghi chú");
        pnlThongTin.add(lblGhiChu);
        lblGhiChu.setBounds(405, 101, 154, 28);

        pnlThongTin.add(txtGhiChu);
        txtGhiChu.setBounds(560, 101, 224, 28);

        btnThem.setText("Thêm");
        pnlThongTin.add(btnThem);
        btnThem.setBounds(15, 144, 75, 28);

        btnSua.setText("Sửa");
        pnlThongTin.add(btnSua);
        btnSua.setBounds(97, 144, 75, 28);

        btnXoa.setText("Xóa");
        pnlThongTin.add(btnXoa);
        btnXoa.setBounds(179, 144, 75, 28);

        btnLamMoi.setText("Làm mới");
        pnlThongTin.add(btnLamMoi);
        btnLamMoi.setBounds(261, 144, 94, 28);

        lblTimKiem.setText("Tìm kiếm:");
        pnlThongTin.add(lblTimKiem);
        lblTimKiem.setBounds(405, 144, 70, 28);

        pnlThongTin.add(txtTimKiem);
        txtTimKiem.setBounds(480, 144, 225, 28);

        btnTim.setText("Tìm");
        pnlThongTin.add(btnTim);
        btnTim.setBounds(713, 144, 71, 28);

        add(pnlThongTin, java.awt.BorderLayout.NORTH);
        scrXe.setViewportView(tblXe);
        add(scrXe, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Các biến dưới đây là thành phần được tạo trong initComponents.
    // lbl là nhãn, txt là ô nhập, cbo là danh sách chọn, spn là ô số hoặc ngày.
    // btn là nút, pnl là panel, tbl là bảng và scr là vùng cuộn.
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlThongTin;
    private javax.swing.JLabel lblCCCD;
    private javax.swing.JComboBox<String> cboCCCD;
    private javax.swing.JLabel lblTenNguoiThue;
    private javax.swing.JTextField txtTenNguoiThue;
    private javax.swing.JLabel lblBienSo;
    private javax.swing.JTextField txtBienSo;
    private javax.swing.JLabel lblLoaiXe;
    private javax.swing.JTextField txtLoaiXe;
    private javax.swing.JLabel lblNgayDangKy;
    private javax.swing.JTextField txtNgayDangKy;
    private javax.swing.JLabel lblGhiChu;
    private javax.swing.JTextField txtGhiChu;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnXoa;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JLabel lblTimKiem;
    private javax.swing.JTextField txtTimKiem;
    private javax.swing.JButton btnTim;
    private javax.swing.JScrollPane scrXe;
    private javax.swing.JTable tblXe;
    // End of variables declaration//GEN-END:variables
}
