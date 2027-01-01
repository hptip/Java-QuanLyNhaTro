package app.ui;

// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.dao.NguoiThueDAO;
import app.model.NguoiThue;
// Dùng các lớp thư viện chuẩn của Java.
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
// Dùng các thành phần Swing để tạo giao diện.
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

// Form kế thừa JPanel để hiển thị và thao tác với dữ liệu người thuê.
public class NguoiThueForm extends JPanel {
    // Đối tượng DAO để làm việc với dữ liệu người thuê.
    private final NguoiThueDAO nguoiThueDAO = new NguoiThueDAO();
    // Giữ các bản ghi theo thứ tự đang hiển thị trong bảng.
    private List<NguoiThue> danhSachNguoiThue = new ArrayList<>();
    // Giữ CCCD trước khi sửa để tiếp tục nhận diện hoặc đọc lại bản ghi đã lưu.
    private String cccdBanDau;



    // Hàm khởi tạo giao diện, gắn sự kiện và nạp dữ liệu ban đầu.
    public NguoiThueForm() {
        // Tạo các thành phần giao diện từ mã NetBeans sinh.
        initComponents();
        // Dùng spinner kiểu ngày để chọn ngày sinh.
        spnNgaySinh.setModel(new javax.swing.SpinnerDateModel());
        // Đặt cách hiển thị ngày cho ô ngày sinh.
        spnNgaySinh.setEditor(new JSpinner.DateEditor(spnNgaySinh, "yyyy-MM-dd"));
        // Khai báo tên cột và mô hình dữ liệu của bảng.
        modelBang = taoBang("CCCD", "Họ tên", "Số điện thoại", "Giới tính", "Ngày sinh");
        // Dùng model làm nguồn dữ liệu hiển thị của JTable.
        tblNguoiThue.setModel(modelBang);

        // Lắng nghe khi người dùng đổi dòng đang chọn trong bảng.
        tblNguoiThue.getSelectionModel().addListSelectionListener(suKien -> {
            // Chỉ đọc dòng sau khi thao tác chọn đã ổn định.
            if (!suKien.getValueIsAdjusting()) chonDong();
        });
        // Bấm Thêm để lưu một bản ghi mới.
        btnThem.addActionListener(suKien -> luuDuLieu(false));
        // Bấm Sửa để lưu các thay đổi trên dòng đang chọn.
        btnSua.addActionListener(suKien -> luuDuLieu(true));
        // Bấm Xóa để bắt đầu xác nhận và xóa dòng đã chọn.
        btnXoa.addActionListener(suKien -> xoaDong());
        // Bấm Làm mới để tải lại danh sách và đặt lại form.
        btnLamMoi.addActionListener(suKien -> {
            // Làm trống ô từ khóa tìm kiếm.
            txtTimKiem.setText("");
            // Nạp lại bảng để hiển thị kết quả mới nhất.
            napBang();
        });
        // Bấm Tìm để chạy lại truy vấn với từ khóa đang nhập.
        btnTim.addActionListener(suKien -> napBang());
        // Nhấn Enter trong ô tìm kiếm cũng nạp lại bảng.
        txtTimKiem.addActionListener(suKien -> napBang());
        // Ở chế độ Design, dựng giao diện mà không cần truy vấn database.
        if (java.beans.Beans.isDesignTime()) {
            return;
        }
        // Nạp lại bảng để hiển thị kết quả mới nhất.
        napBang();
    }

    @SuppressWarnings("unchecked")
    // NetBeans tạo giao diện ở đây theo thiết kế của tệp .form. Chỉnh bằng tab Design.
    // new tạo thành phần, add gắn vào vùng chứa và setBounds đặt vị trí, kích thước.
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlThongTin = new JPanel(null);
        lblCCCD = new JLabel("CCCD:");
        lblHoTen = new JLabel("Họ tên:");
        lblSoDienThoai = new JLabel("Số điện thoại:");
        lblGioiTinh = new JLabel("Giới tính:");
        lblNgaySinh = new JLabel("Ngày sinh:");
        lblTimKiem = new JLabel("Tìm:");
        txtCCCD = new JTextField();
        txtHoTen = new JTextField();
        txtSoDienThoai = new JTextField();
        txtTimKiem = new JTextField(13);
        cboGioiTinh = new JComboBox<>(new String[] {"Nam", "Nữ", "Khác"});
        spnNgaySinh = new JSpinner();
        btnThem = new JButton("Thêm");
        btnSua = new JButton("Sửa");
        btnXoa = new JButton("Xóa");
        btnLamMoi = new JButton("Làm mới");
        btnTim = new JButton("Tìm");
        tblNguoiThue = new JTable();
        scrNguoiThue = new JScrollPane(tblNguoiThue);

        pnlThongTin.setBorder(BorderFactory.createTitledBorder("Thông tin người thuê"));
        pnlThongTin.setPreferredSize(new Dimension(850, 185));
        lblCCCD.setBounds(20, 25, 90, 30);
        txtCCCD.setBounds(112, 25, 260, 30);
        pnlThongTin.add(lblCCCD);
        pnlThongTin.add(txtCCCD);
        lblHoTen.setBounds(405, 25, 90, 30);
        txtHoTen.setBounds(500, 25, 260, 30);
        pnlThongTin.add(lblHoTen);
        pnlThongTin.add(txtHoTen);
        lblSoDienThoai.setBounds(20, 63, 90, 30);
        txtSoDienThoai.setBounds(112, 63, 260, 30);
        pnlThongTin.add(lblSoDienThoai);
        pnlThongTin.add(txtSoDienThoai);
        lblGioiTinh.setBounds(405, 63, 90, 30);
        cboGioiTinh.setBounds(500, 63, 260, 30);
        pnlThongTin.add(lblGioiTinh);
        pnlThongTin.add(cboGioiTinh);
        lblNgaySinh.setBounds(20, 101, 90, 30);
        spnNgaySinh.setBounds(112, 101, 260, 30);
        pnlThongTin.add(lblNgaySinh);
        pnlThongTin.add(spnNgaySinh);
        btnThem.setBounds(20, 145, 82, 28);
        btnSua.setBounds(108, 145, 82, 28);
        btnXoa.setBounds(196, 145, 82, 28);
        btnLamMoi.setBounds(284, 145, 92, 28);
        lblTimKiem.setBounds(405, 145, 55, 28);
        txtTimKiem.setBounds(463, 145, 240, 28);
        btnTim.setBounds(710, 145, 60, 28);
        pnlThongTin.add(btnThem);
        pnlThongTin.add(btnSua);
        pnlThongTin.add(btnXoa);
        pnlThongTin.add(btnLamMoi);
        pnlThongTin.add(lblTimKiem);
        pnlThongTin.add(txtTimKiem);
        pnlThongTin.add(btnTim);

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(pnlThongTin, BorderLayout.NORTH);
        add(scrNguoiThue, BorderLayout.CENTER);
    }//GEN-END:initComponents

    // Tìm dữ liệu theo ô Tìm kiếm và thay các dòng đang hiển thị.
    private void napBang() {
        try {
            // Lấy từ khóa từ ô nhập và tìm trong cơ sở dữ liệu.
            danhSachNguoiThue = nguoiThueDAO.timKiem(txtTimKiem.getText().trim());
            // Xóa các dòng đang hiển thị trước khi nạp kết quả mới.
            modelBang.setRowCount(0);
            // Duyệt từng bản ghi trong danh sách.
            for (NguoiThue nguoiThue : danhSachNguoiThue) {
                // Đưa các giá trị lên bảng theo thứ tự các cột.
                modelBang.addRow(new Object[] {
                    nguoiThue.getCCCD(), nguoiThue.getHoTen(), nguoiThue.getSoDienThoai(),
                    nguoiThue.getGioiTinh(), nguoiThue.getNgaySinh()
                });
            }
            // Đặt lại ô nhập và bỏ trạng thái chọn dòng.
            lamMoiForm();
        } catch (SQLException loi) {
            // Nhận lỗi từ DAO và đưa thông báo lên form.
            baoLoi(loi);
        }
    }

    // Lấy bản ghi của dòng được chọn và điền ngược lên các ô nhập.
    private void chonDong() {
        // Lấy vị trí của dòng đang chọn. Giá trị -1 nghĩa là chưa chọn.
        int viTriDong = tblNguoiThue.getSelectedRow();
        // Bỏ qua khi chưa có dòng hợp lệ được chọn.
        if (viTriDong < 0 || viTriDong >= danhSachNguoiThue.size()) return;
        // Lấy bản ghi Java tương ứng với vị trí dòng trên bảng.
        NguoiThue nguoiThue = danhSachNguoiThue.get(viTriDong);
        // Giữ CCCD trước khi sửa để dùng lại khi lưu hoặc xóa.
        cccdBanDau = nguoiThue.getCCCD();
        // Hiển thị số CCCD trên form.
        txtCCCD.setText(nguoiThue.getCCCD());
        // Hiển thị họ tên trên form.
        txtHoTen.setText(nguoiThue.getHoTen());
        // Hiển thị số điện thoại trên form.
        txtSoDienThoai.setText(nguoiThue.getSoDienThoai());
        // Hiển thị giới tính trên form.
        cboGioiTinh.setSelectedItem(nguoiThue.getGioiTinh());
        ganNgay(spnNgaySinh, nguoiThue.getNgaySinh());
    }

    // Đọc dữ liệu từ form và gọi DAO theo thao tác Thêm hoặc Sửa.
    private void luuDuLieu(boolean dangSua) {
        try {
            // Đọc số CCCD và bỏ khoảng trắng ở hai đầu.
            String cccd = txtCCCD.getText().trim();
            // Đọc họ tên và bỏ khoảng trắng ở hai đầu.
            String hoTen = txtHoTen.getText().trim();
            // Đọc số điện thoại và bỏ khoảng trắng ở hai đầu.
            String soDienThoai = txtSoDienThoai.getText().trim();
            // Kiểm tra các ô bắt buộc trước khi lưu.
            if (cccd.length() != 12 || hoTen.isEmpty() || soDienThoai.length() != 10) {
                throw new IllegalArgumentException("Nhập CCCD 12 số, họ tên và số điện thoại 10 số.");
            }
            // Tạo đối tượng sẽ nhận các giá trị từ ô nhập.
            NguoiThue nguoiThue = new NguoiThue(cccd, hoTen, soDienThoai,
                    (String) cboGioiTinh.getSelectedItem(), docNgay(spnNgaySinh));
            // Sửa cần có khóa của dòng đã chọn trước đó.
            if (dangSua && cccdBanDau == null) throw new IllegalArgumentException("Chọn người thuê cần sửa.");
            // Nhánh sửa dùng khóa cũ để cập nhật đúng bản ghi.
            if (dangSua) nguoiThueDAO.sua(nguoiThue, cccdBanDau);
            // Gọi DAO để thêm bản ghi mới.
            else nguoiThueDAO.them(nguoiThue);
            // Nạp lại bảng để hiển thị kết quả mới nhất.
            napBang();
            // Hiện thông báo kết quả hoặc lỗi cho người dùng.
            JOptionPane.showMessageDialog(this, "Đã lưu dữ liệu.");
        } catch (Exception loi) {
            // Đưa lỗi xử lý về thông báo của màn hình.
            baoLoi(loi);
        }
    }

    // Xác nhận xóa bản ghi đang chọn và nạp lại bảng.
    private void xoaDong() {
        // Lấy vị trí của dòng đang chọn. Giá trị -1 nghĩa là chưa chọn.
        int viTriDong = tblNguoiThue.getSelectedRow();
        // Bỏ qua khi chưa có dòng hợp lệ được chọn.
        if (viTriDong < 0 || !xacNhanXoa("người thuê")) return;
        try {
            // Gọi DAO để xóa đúng dòng theo khóa.
            nguoiThueDAO.xoa(danhSachNguoiThue.get(viTriDong).getCCCD());
            // Nạp lại bảng để hiển thị kết quả mới nhất.
            napBang();
        } catch (SQLException loi) {
            // Nhận lỗi từ DAO và đưa thông báo lên form.
            // MariaDB/MySQL dùng mã 1451 khi khóa ngoại chặn thao tác xóa.
            if (loi.getErrorCode() == 1451) {
                baoLoi(new SQLException("Không thể xóa người thuê vì đang có dữ liệu liên quan."));
            } else {
                baoLoi(loi);
            }
        }
    }

    // Đặt lại vùng nhập liệu để có thể thêm một bản ghi mới.
    private void lamMoiForm() {
        // Bỏ chọn dòng hiện tại khi làm mới form.
        tblNguoiThue.clearSelection();
        // Giữ CCCD trước khi sửa để dùng lại khi lưu hoặc xóa.
        cccdBanDau = null;
        // Làm trống ô số CCCD.
        txtCCCD.setText("");
        // Làm trống ô họ tên.
        txtHoTen.setText("");
        // Làm trống ô số điện thoại.
        txtSoDienThoai.setText("");
        // Chọn mục đầu tiên cho giới tính.
        cboGioiTinh.setSelectedIndex(0);
        ganNgay(spnNgaySinh, LocalDate.now().minusYears(25));
    }

    // Các biến dưới đây là thành phần được tạo trong initComponents.
    // lbl là nhãn, txt là ô nhập, cbo là danh sách chọn, spn là ô số hoặc ngày.
    // btn là nút, pnl là panel, tbl là bảng và scr là vùng cuộn.
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JPanel pnlThongTin;
    private JLabel lblCCCD, lblHoTen, lblSoDienThoai, lblGioiTinh, lblNgaySinh, lblTimKiem;
    private JTextField txtCCCD, txtHoTen, txtSoDienThoai, txtTimKiem;
    private JComboBox<String> cboGioiTinh;
    private JSpinner spnNgaySinh;
    private JButton btnThem, btnSua, btnXoa, btnLamMoi, btnTim;
    private JTable tblNguoiThue;
    private JScrollPane scrNguoiThue;
    private DefaultTableModel modelBang;
    // End of variables declaration//GEN-END:variables

    // Tạo dữ liệu cho JTable và để việc sửa đi qua các nút CRUD.
    private DefaultTableModel taoBang(String... tenCot) {
        return new DefaultTableModel(tenCot, 0) {
            @Override
            // Quy định ô trong bảng có thể sửa trực tiếp hay không.
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
    }

    // Hiển thị thông báo giúp người dùng biết vì sao thao tác thất bại.
    private void baoLoi(Exception loi) {
        String thongDiep = loi.getMessage();
        // Đổi lỗi ràng buộc cơ sở dữ liệu thành thông báo dễ đọc.
        if (loi instanceof java.sql.SQLIntegrityConstraintViolationException) {
            thongDiep = "Dữ liệu bị trùng hoặc đang được bản ghi khác tham chiếu."
                    + " Kiểm tra khóa chính và khóa ngoại rồi thử lại.";
        }
        // Xử lý trường hợp chưa có nội dung lỗi.
        if (thongDiep == null) {
            thongDiep = "Thao tác không thành công.";
        }
        // Hiện thông báo kết quả hoặc lỗi cho người dùng.
        JOptionPane.showMessageDialog(this, thongDiep, "Thông báo",
                JOptionPane.ERROR_MESSAGE);
    }

    // Trả về true khi người dùng chọn Có trong hộp thoại xóa.
    private boolean xacNhanXoa(String tenBanGhi) {
        // Hiện câu hỏi xác nhận trước khi xóa.
        int luaChon = JOptionPane.showConfirmDialog(this,
                "Xóa " + tenBanGhi + " đã chọn?", "Xác nhận",
                JOptionPane.YES_NO_OPTION);
        // Chỉ trả true nếu người dùng chọn Có.
        return luaChon == JOptionPane.YES_OPTION;
    }
    // Đổi ngày lấy từ spinner sang LocalDate trước khi lưu.
    private java.time.LocalDate docNgay(JSpinner oNgay) {
        java.util.Date ngay = (java.util.Date) oNgay.getValue();
        // Chuyển ngày của spinner về múi giờ máy để lấy đúng ngày.
        return ngay.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
    }

    // Đổi LocalDate về kiểu ngày mà spinner có thể hiển thị.
    private void ganNgay(JSpinner oNgay, java.time.LocalDate ngay) {
        java.util.Date giaTriNgay = java.util.Date.from(
                // Tạo thời điểm đầu ngày để đưa giá trị trở lại spinner.
                ngay.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant());
        oNgay.setValue(giaTriNgay);
    }}



