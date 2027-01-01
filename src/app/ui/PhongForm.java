package app.ui;

// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.dao.PhongDAO;
import app.model.Phong;
// Dùng các lớp thư viện chuẩn của Java.
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
// Dùng các thành phần Swing để tạo giao diện.
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

// Form kế thừa JPanel để hiển thị và thao tác với dữ liệu phòng.
public class PhongForm extends JPanel {
    // Đối tượng DAO để làm việc với dữ liệu phòng.
    private final PhongDAO phongDAO = new PhongDAO();
    // Giữ các bản ghi theo thứ tự đang hiển thị trong bảng.
    private List<Phong> danhSachPhong = new ArrayList<>();



    // Hàm khởi tạo giao diện, gắn sự kiện và nạp dữ liệu ban đầu.
    public PhongForm() {
        // Tạo các thành phần giao diện từ mã NetBeans sinh.
        initComponents();
        // Đặt giá trị đầu, giới hạn và bước tăng cho số phòng.
        spnSoPhong.setModel(new SpinnerNumberModel(101, 1, 9999, 1));
        // Đặt giá trị đầu, giới hạn và bước tăng cho giá thuê.
        spnGiaThue.setModel(new SpinnerNumberModel(0.0, 0.0, 1_000_000_000.0, 100_000.0));
        // Đặt giá trị đầu, giới hạn và bước tăng cho diện tích.
        spnDienTich.setModel(new SpinnerNumberModel(0.1, 0.1, 1_000.0, 0.5));
        // Khai báo tên cột và mô hình dữ liệu của bảng.
        modelBang = taoBang("Số phòng", "Giá thuê", "Diện tích (m²)", "Trạng thái");
        // Dùng model làm nguồn dữ liệu hiển thị của JTable.
        tblPhong.setModel(modelBang);

        // Lắng nghe khi người dùng đổi dòng đang chọn trong bảng.
        tblPhong.getSelectionModel().addListSelectionListener(suKien -> {
            // Chỉ đọc dòng sau khi thao tác chọn đã ổn định.
            if (!suKien.getValueIsAdjusting()) {
                chonDong();
            }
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
        lblSoPhong = new JLabel("Số phòng:");
        lblGiaThue = new JLabel("Giá thuê (đ):");
        lblDienTich = new JLabel("Diện tích (m²):");
        lblTrangThai = new JLabel("Trạng thái:");
        spnSoPhong = new JSpinner();
        spnGiaThue = new JSpinner();
        spnDienTich = new JSpinner();
        txtTimKiem = new JTextField(14);
        cboTrangThai = new JComboBox<>(new String[] {"Đang sử dụng", "Ngừng sử dụng"});
        btnThem = new JButton("Thêm");
        btnSua = new JButton("Sửa");
        btnXoa = new JButton("Xóa");
        btnLamMoi = new JButton("Làm mới");
        btnTim = new JButton("Tìm");
        tblPhong = new JTable();
        scrPhong = new JScrollPane(tblPhong);

        pnlThongTin.setBorder(BorderFactory.createTitledBorder("Thông tin phòng"));
        pnlThongTin.setPreferredSize(new Dimension(850, 150));
        lblSoPhong.setBounds(20, 28, 90, 30);
        spnSoPhong.setBounds(112, 28, 260, 30);
        pnlThongTin.add(lblSoPhong);
        pnlThongTin.add(spnSoPhong);
        lblGiaThue.setBounds(405, 28, 95, 30);
        spnGiaThue.setBounds(500, 28, 260, 30);
        pnlThongTin.add(lblGiaThue);
        pnlThongTin.add(spnGiaThue);
        lblDienTich.setBounds(20, 66, 90, 30);
        spnDienTich.setBounds(112, 66, 260, 30);
        pnlThongTin.add(lblDienTich);
        pnlThongTin.add(spnDienTich);
        lblTrangThai.setBounds(405, 66, 95, 30);
        cboTrangThai.setBounds(500, 66, 260, 30);
        pnlThongTin.add(lblTrangThai);
        pnlThongTin.add(cboTrangThai);

        btnThem.setBounds(20, 105, 82, 28);
        btnSua.setBounds(108, 105, 82, 28);
        btnXoa.setBounds(196, 105, 82, 28);
        btnLamMoi.setBounds(284, 105, 92, 28);
        lblTimKiem = new JLabel("Tìm số phòng:");
        lblTimKiem.setBounds(405, 105, 85, 28);
        txtTimKiem.setBounds(492, 105, 210, 28);
        btnTim.setBounds(710, 105, 60, 28);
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
        add(scrPhong, BorderLayout.CENTER);
    }//GEN-END:initComponents

    // Tìm dữ liệu theo ô Tìm kiếm và thay các dòng đang hiển thị.
    private void napBang() {
        try {
            // Lấy từ khóa từ ô nhập và tìm trong cơ sở dữ liệu.
            danhSachPhong = phongDAO.timKiem(txtTimKiem.getText().trim());
            // Xóa các dòng đang hiển thị trước khi nạp kết quả mới.
            modelBang.setRowCount(0);
            // Duyệt từng bản ghi trong danh sách.
            for (Phong phong : danhSachPhong) {
                // Đưa các giá trị lên bảng theo thứ tự các cột.
                modelBang.addRow(new Object[] {
                    phong.getTenPhong(), phong.getGiaThue(), phong.getDienTich(), phong.getTrangThai()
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
        int viTriDong = tblPhong.getSelectedRow();
        // Bỏ qua khi chưa có dòng hợp lệ được chọn.
        if (viTriDong < 0 || viTriDong >= danhSachPhong.size()) {
            return;
        }
        // Lấy bản ghi Java tương ứng với vị trí dòng trên bảng.
        Phong phong = danhSachPhong.get(viTriDong);
        // Hiển thị số phòng trên form.
        spnSoPhong.setValue(phong.getTenPhong());
        // Hiển thị giá thuê trên form.
        spnGiaThue.setValue(phong.getGiaThue().doubleValue());
        // Hiển thị diện tích trên form.
        spnDienTich.setValue(phong.getDienTich().doubleValue());
        // Hiển thị trạng thái trên form.
        cboTrangThai.setSelectedItem(phong.getTrangThai());
    }

    // Đọc dữ liệu từ form và gọi DAO theo thao tác Thêm hoặc Sửa.
    private void luuDuLieu(boolean dangSua) {
        try {
            // Tạo đối tượng sẽ nhận các giá trị từ ô nhập.
            Phong phong = new Phong(((Number) spnSoPhong.getValue()).intValue(),
                    BigDecimal.valueOf(((Number) spnGiaThue.getValue()).doubleValue()),
                    BigDecimal.valueOf(((Number) spnDienTich.getValue()).doubleValue()),
                    (String) cboTrangThai.getSelectedItem());
            if (phong.getDienTich().signum() <= 0) {
                throw new IllegalArgumentException("Diện tích phải lớn hơn 0.");
            }
            // Chỉ xử lý nếu người dùng đã chọn một dòng.
            if (dangSua && tblPhong.getSelectedRow() < 0) {
                throw new IllegalArgumentException("Chọn phòng cần sửa.");
            }
            // Nhánh sửa dùng khóa cũ để cập nhật đúng bản ghi.
            if (dangSua) {
                // Gọi DAO để ghi thay đổi vào dòng đã chọn.
                phongDAO.sua(phong);
            } else {
                // Gọi DAO để thêm bản ghi mới.
                phongDAO.them(phong);
            }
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
        int viTriDong = tblPhong.getSelectedRow();
        // Bỏ qua khi chưa có dòng hợp lệ được chọn.
        if (viTriDong < 0 || !xacNhanXoa("phòng")) {
            return;
        }
        try {
            // Gọi DAO để xóa đúng dòng theo khóa.
            phongDAO.xoa(danhSachPhong.get(viTriDong).getTenPhong());
            // Nạp lại bảng để hiển thị kết quả mới nhất.
            napBang();
        } catch (SQLException loi) {
            // Nhận lỗi từ DAO và đưa thông báo lên form.
            // MariaDB/MySQL dùng mã 1451 khi khóa ngoại chặn thao tác xóa.
            if (loi.getErrorCode() == 1451) {
                baoLoi(new SQLException("Không thể xóa phòng vì đang có dữ liệu liên quan."));
            } else {
                baoLoi(loi);
            }
        }
    }

    // Đặt lại vùng nhập liệu để có thể thêm một bản ghi mới.
    private void lamMoiForm() {
        // Bỏ chọn dòng hiện tại khi làm mới form.
        tblPhong.clearSelection();
        // Hiển thị số phòng trên form.
        spnSoPhong.setValue(101);
        // Hiển thị giá thuê trên form.
        spnGiaThue.setValue(0.0);
        // Hiển thị diện tích trên form.
        spnDienTich.setValue(0.1);
        // Chọn mục đầu tiên cho trạng thái.
        cboTrangThai.setSelectedIndex(0);
    }

    // Các biến dưới đây là thành phần được tạo trong initComponents.
    // lbl là nhãn, txt là ô nhập, cbo là danh sách chọn, spn là ô số hoặc ngày.
    // btn là nút, pnl là panel, tbl là bảng và scr là vùng cuộn.
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JPanel pnlThongTin;
    private JSpinner spnSoPhong;
    private JSpinner spnGiaThue;
    private JSpinner spnDienTich;
    private JTextField txtTimKiem;
    private JComboBox<String> cboTrangThai;
    private JButton btnThem;
    private JButton btnSua;
    private JButton btnXoa;
    private JButton btnLamMoi;
    private JButton btnTim;
    private JLabel lblSoPhong;
    private JLabel lblGiaThue;
    private JLabel lblDienTich;
    private JLabel lblTrangThai;
    private JLabel lblTimKiem;
    private JTable tblPhong;
    private JScrollPane scrPhong;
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
    }}


