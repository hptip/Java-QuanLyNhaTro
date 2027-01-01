package app.ui;

// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.dao.NhaCungCapDAO;
import app.model.NhaCungCap;
// Dùng các lớp thư viện chuẩn của Java.
import java.sql.SQLException;
import java.util.List;
// Dùng các thành phần Swing để tạo giao diện.
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

// Form kế thừa JPanel để hiển thị và thao tác với dữ liệu nhà cung cấp.
public class NhaCungCapForm extends JPanel {
    // Đối tượng DAO để làm việc với dữ liệu nhà cung cấp.
    private final NhaCungCapDAO dao = new NhaCungCapDAO();
    // Giữ các bản ghi theo thứ tự đang hiển thị trong bảng.
    private List<NhaCungCap> danhSach = List.of();
    // Giữ bản ghi đang chọn để Sửa hoặc Xóa đúng dòng.
    private NhaCungCap dongDaChon;
    // Mô hình giữ tên cột và các dòng của JTable.
    private final DefaultTableModel modelBang;

    // Hàm khởi tạo giao diện, gắn sự kiện và nạp dữ liệu ban đầu.
    public NhaCungCapForm() {
        // Tạo các thành phần giao diện từ mã NetBeans sinh.
        initComponents();
        // Khai báo tên cột và mô hình dữ liệu của bảng.
        modelBang = new DefaultTableModel(new String[]{
            "Tên nhà cung cấp", "Loại dịch vụ", "Số điện thoại", "Địa chỉ", "Trạng thái", "Ghi chú"
        }, 0) {
            @Override
            // Quy định ô trong bảng có thể sửa trực tiếp hay không.
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
        // Dùng model làm nguồn dữ liệu hiển thị của JTable.
        tblNhaCungCap.setModel(modelBang);
        // Lắng nghe khi người dùng đổi dòng đang chọn trong bảng.
        tblNhaCungCap.getSelectionModel().addListSelectionListener(suKien -> {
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
            for (NhaCungCap duLieu : danhSach) {
                // Đưa các giá trị lên bảng theo thứ tự các cột.
                modelBang.addRow(new Object[]{
                    duLieu.getTenNhaCungCap(), duLieu.getLoaiDichVu(), duLieu.getSoDienThoai(),
                    duLieu.getDiaChi(), duLieu.getTrangThai(), duLieu.getGhiChu()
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
        int dong = tblNhaCungCap.getSelectedRow();
        // Bỏ qua khi chưa có dòng hợp lệ được chọn.
        if (dong < 0 || dong >= danhSach.size()) {
            return;
        }
        // Lấy bản ghi Java tương ứng với vị trí dòng trên bảng.
        dongDaChon = danhSach.get(dong);
        // Hiển thị tên nhà cung cấp trên form.
        txtTenNhaCungCap.setText(dongDaChon.getTenNhaCungCap());
        // Hiển thị loại dịch vụ trên form.
        txtLoaiDichVu.setText(dongDaChon.getLoaiDichVu());
        // Hiển thị số điện thoại trên form.
        txtSoDienThoai.setText(dongDaChon.getSoDienThoai());
        // Hiển thị địa chỉ trên form.
        txtDiaChi.setText(dongDaChon.getDiaChi());
        // Hiển thị trạng thái trên form.
        cboTrangThai.setSelectedItem(dongDaChon.getTrangThai());
        // Hiển thị ghi chú trên form.
        txtGhiChu.setText(dongDaChon.getGhiChu());
    }

    // Đọc ô nhập, kiểm tra dữ liệu và tạo đối tượng để lưu.
    private NhaCungCap docForm() {
        // Tạo đối tượng sẽ nhận các giá trị từ ô nhập.
        NhaCungCap duLieu = new NhaCungCap();
        // Đọc tên nhà cung cấp và bỏ khoảng trắng ở hai đầu.
        String tenNhaCungCap = txtTenNhaCungCap.getText().trim();
        // Yêu cầu tên nhà cung cấp có từ 1 đến 100 ký tự.
        if (tenNhaCungCap.isEmpty() || tenNhaCungCap.length() > 100) {
            throw new IllegalArgumentException("Tên nhà cung cấp cần từ 1 đến 100 ký tự.");
        }
        // Gán tên nhà cung cấp vào đối tượng trước khi lưu.
        duLieu.setTenNhaCungCap(tenNhaCungCap);
        // Đọc loại dịch vụ và bỏ khoảng trắng ở hai đầu.
        String loaiDichVu = txtLoaiDichVu.getText().trim();
        // Yêu cầu loại dịch vụ có từ 1 đến 50 ký tự.
        if (loaiDichVu.isEmpty() || loaiDichVu.length() > 50) {
            throw new IllegalArgumentException("Loại dịch vụ cần từ 1 đến 50 ký tự.");
        }
        // Gán loại dịch vụ vào đối tượng trước khi lưu.
        duLieu.setLoaiDichVu(loaiDichVu);
        // Đọc số điện thoại và bỏ khoảng trắng ở hai đầu.
        String soDienThoai = txtSoDienThoai.getText().trim();
        // Đối chiếu dữ liệu nhập với mẫu ký tự được phép.
        if (!soDienThoai.matches("\\d{10}")) {
            throw new IllegalArgumentException("Số điện thoại cần có 10 chữ số.");
        }
        // Gán số điện thoại vào đối tượng trước khi lưu.
        duLieu.setSoDienThoai(soDienThoai);
        // Đọc địa chỉ và bỏ khoảng trắng ở hai đầu.
        String diaChi = txtDiaChi.getText().trim();
        // Giới hạn địa chỉ trong 200 ký tự.
        if (diaChi.length() > 200) {
            throw new IllegalArgumentException("Địa chỉ tối đa 200 ký tự.");
        }
        // Gán địa chỉ vào đối tượng trước khi lưu.
        duLieu.setDiaChi(diaChi);
        // Gán trạng thái vào đối tượng trước khi lưu.
        duLieu.setTrangThai((String) cboTrangThai.getSelectedItem());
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
            NhaCungCap duLieu = docForm();
            boolean daLuu;
            // Nhánh sửa dùng khóa cũ để cập nhật đúng bản ghi.
            if (dangSua) {
                // Giữ lại mã của dòng đã chọn để sửa đúng bản ghi.
                duLieu.setMaNhaCungCap(dongDaChon.getMaNhaCungCap());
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
            if (!dao.xoa(dongDaChon.getMaNhaCungCap())) {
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
        tblNhaCungCap.clearSelection();
        // Làm trống ô tên nhà cung cấp.
        txtTenNhaCungCap.setText("");
        // Làm trống ô loại dịch vụ.
        txtLoaiDichVu.setText("");
        // Làm trống ô số điện thoại.
        txtSoDienThoai.setText("");
        // Làm trống ô địa chỉ.
        txtDiaChi.setText("");
        // Danh sách có dữ liệu thì có thể chọn lại mục đầu.
        if (cboTrangThai.getItemCount() > 0) {
            // Chọn mục đầu tiên cho trạng thái.
            cboTrangThai.setSelectedIndex(0);
        }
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
        JOptionPane.showMessageDialog(this, thongBao, "Nhà cung cấp", JOptionPane.ERROR_MESSAGE);
    }

    // NetBeans tạo giao diện ở đây theo thiết kế của tệp .form. Chỉnh bằng tab Design.
    // new tạo thành phần, add gắn vào vùng chứa và setBounds đặt vị trí, kích thước.
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlThongTin = new javax.swing.JPanel();
        lblTenNhaCungCap = new javax.swing.JLabel();
        txtTenNhaCungCap = new javax.swing.JTextField();
        lblLoaiDichVu = new javax.swing.JLabel();
        txtLoaiDichVu = new javax.swing.JTextField();
        lblSoDienThoai = new javax.swing.JLabel();
        txtSoDienThoai = new javax.swing.JTextField();
        lblDiaChi = new javax.swing.JLabel();
        txtDiaChi = new javax.swing.JTextField();
        lblTrangThai = new javax.swing.JLabel();
        cboTrangThai = new javax.swing.JComboBox<>();
        lblGhiChu = new javax.swing.JLabel();
        txtGhiChu = new javax.swing.JTextField();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTimKiem = new javax.swing.JLabel();
        txtTimKiem = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        scrNhaCungCap = new javax.swing.JScrollPane();
        tblNhaCungCap = new javax.swing.JTable();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setLayout(new java.awt.BorderLayout(8, 8));
        pnlThongTin.setBorder(javax.swing.BorderFactory.createTitledBorder("Nhà cung cấp"));
        pnlThongTin.setPreferredSize(new java.awt.Dimension(805, 189));
        pnlThongTin.setLayout(null);

        lblTenNhaCungCap.setText("Tên nhà cung cấp");
        pnlThongTin.add(lblTenNhaCungCap);
        lblTenNhaCungCap.setBounds(15, 25, 154, 28);

        pnlThongTin.add(txtTenNhaCungCap);
        txtTenNhaCungCap.setBounds(170, 25, 224, 28);

        lblLoaiDichVu.setText("Loại dịch vụ");
        pnlThongTin.add(lblLoaiDichVu);
        lblLoaiDichVu.setBounds(405, 25, 154, 28);

        pnlThongTin.add(txtLoaiDichVu);
        txtLoaiDichVu.setBounds(560, 25, 224, 28);

        lblSoDienThoai.setText("Số điện thoại");
        pnlThongTin.add(lblSoDienThoai);
        lblSoDienThoai.setBounds(15, 63, 154, 28);

        pnlThongTin.add(txtSoDienThoai);
        txtSoDienThoai.setBounds(170, 63, 224, 28);

        lblDiaChi.setText("Địa chỉ");
        pnlThongTin.add(lblDiaChi);
        lblDiaChi.setBounds(405, 63, 154, 28);

        pnlThongTin.add(txtDiaChi);
        txtDiaChi.setBounds(560, 63, 224, 28);

        lblTrangThai.setText("Trạng thái");
        pnlThongTin.add(lblTrangThai);
        lblTrangThai.setBounds(15, 101, 154, 28);

        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Đang hoạt động", "Ngừng hoạt động"}));
        pnlThongTin.add(cboTrangThai);
        cboTrangThai.setBounds(170, 101, 224, 28);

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
        scrNhaCungCap.setViewportView(tblNhaCungCap);
        add(scrNhaCungCap, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Các biến dưới đây là thành phần được tạo trong initComponents.
    // lbl là nhãn, txt là ô nhập, cbo là danh sách chọn, spn là ô số hoặc ngày.
    // btn là nút, pnl là panel, tbl là bảng và scr là vùng cuộn.
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlThongTin;
    private javax.swing.JLabel lblTenNhaCungCap;
    private javax.swing.JTextField txtTenNhaCungCap;
    private javax.swing.JLabel lblLoaiDichVu;
    private javax.swing.JTextField txtLoaiDichVu;
    private javax.swing.JLabel lblSoDienThoai;
    private javax.swing.JTextField txtSoDienThoai;
    private javax.swing.JLabel lblDiaChi;
    private javax.swing.JTextField txtDiaChi;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JLabel lblGhiChu;
    private javax.swing.JTextField txtGhiChu;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnXoa;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JLabel lblTimKiem;
    private javax.swing.JTextField txtTimKiem;
    private javax.swing.JButton btnTim;
    private javax.swing.JScrollPane scrNhaCungCap;
    private javax.swing.JTable tblNhaCungCap;
    // End of variables declaration//GEN-END:variables
}
