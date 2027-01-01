package app.ui;

// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.dao.DichVuDAO;
import app.model.DichVu;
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
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

// Form kế thừa JPanel để hiển thị và thao tác với dữ liệu dịch vụ.
public class DichVuForm extends JPanel {
    // Đối tượng DAO để làm việc với dữ liệu dịch vụ.
    private final DichVuDAO dichVuDAO = new DichVuDAO();
    // Giữ các bản ghi theo thứ tự đang hiển thị trong bảng.
    private List<DichVu> danhSachDichVu = new ArrayList<>();
    // Giữ mã của bản ghi đang chọn. Giá trị 0 nghĩa là chưa chọn.
    private int maDichVuDangChon;

    // Hàm khởi tạo giao diện, gắn sự kiện và nạp dữ liệu ban đầu.
    public DichVuForm() {
        // Tạo các thành phần giao diện từ mã NetBeans sinh.
        initComponents();
        // Đặt giá trị đầu, giới hạn và bước tăng cho đơn giá.
        spnDonGia.setModel(new SpinnerNumberModel(0.0, 0.0, 1_000_000_000.0, 10_000.0));
        // Khai báo tên cột và mô hình dữ liệu của bảng.
        modelBang = taoBang("Mã", "Tên dịch vụ", "Đơn vị tính", "Đơn giá", "Trạng thái");
        // Dùng model làm nguồn dữ liệu hiển thị của JTable.
        tblDichVu.setModel(modelBang);

        // Lắng nghe khi người dùng đổi dòng đang chọn trong bảng.
        tblDichVu.getSelectionModel().addListSelectionListener(suKien -> {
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

    // NetBeans tạo giao diện ở đây theo thiết kế của tệp .form. Chỉnh bằng tab Design.
    // new tạo thành phần, add gắn vào vùng chứa và setBounds đặt vị trí, kích thước.
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlThongTin = new JPanel(null);
        lblTenDichVu = new JLabel("Tên dịch vụ:");
        txtTenDichVu = new JTextField();
        lblDonViTinh = new JLabel("Đơn vị tính:");
        txtDonViTinh = new JTextField();
        lblDonGia = new JLabel("Đơn giá (đ):");
        spnDonGia = new JSpinner();
        lblTrangThai = new JLabel("Trạng thái:");
        cboTrangThai = new JComboBox<>(new String[] {"Đang phục vụ", "Ngừng phục vụ"});
        btnThem = new JButton("Thêm");
        btnSua = new JButton("Sửa");
        btnXoa = new JButton("Xóa");
        btnLamMoi = new JButton("Làm mới");
        lblTimKiem = new JLabel("Tìm dịch vụ:");
        txtTimKiem = new JTextField();
        btnTim = new JButton("Tìm");
        tblDichVu = new JTable();
        scrDichVu = new JScrollPane(tblDichVu);

        pnlThongTin.setBorder(BorderFactory.createTitledBorder("Thông tin dịch vụ"));
        pnlThongTin.setPreferredSize(new Dimension(850, 155));
        lblTenDichVu.setBounds(20, 25, 95, 30);
        txtTenDichVu.setBounds(120, 25, 260, 30);
        lblDonViTinh.setBounds(400, 25, 90, 30);
        txtDonViTinh.setBounds(495, 25, 260, 30);
        lblDonGia.setBounds(20, 65, 95, 30);
        spnDonGia.setBounds(120, 65, 260, 30);
        lblTrangThai.setBounds(400, 65, 90, 30);
        cboTrangThai.setBounds(495, 65, 260, 30);
        btnThem.setBounds(20, 108, 82, 28);
        btnSua.setBounds(108, 108, 82, 28);
        btnXoa.setBounds(196, 108, 82, 28);
        btnLamMoi.setBounds(284, 108, 92, 28);
        lblTimKiem.setBounds(400, 108, 90, 28);
        txtTimKiem.setBounds(495, 108, 220, 28);
        btnTim.setBounds(723, 108, 60, 28);

        pnlThongTin.add(lblTenDichVu);
        pnlThongTin.add(txtTenDichVu);
        pnlThongTin.add(lblDonViTinh);
        pnlThongTin.add(txtDonViTinh);
        pnlThongTin.add(lblDonGia);
        pnlThongTin.add(spnDonGia);
        pnlThongTin.add(lblTrangThai);
        pnlThongTin.add(cboTrangThai);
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
        add(scrDichVu, BorderLayout.CENTER);
    }//GEN-END:initComponents
    // </editor-fold>

    // Tìm dữ liệu theo ô Tìm kiếm và thay các dòng đang hiển thị.
    private void napBang() {
        try {
            // Lấy từ khóa từ ô nhập và tìm trong cơ sở dữ liệu.
            danhSachDichVu = dichVuDAO.timKiem(txtTimKiem.getText().trim());
            // Xóa các dòng đang hiển thị trước khi nạp kết quả mới.
            modelBang.setRowCount(0);
            // Duyệt từng bản ghi trong danh sách.
            for (DichVu dichVu : danhSachDichVu) {
                // Đưa các giá trị lên bảng theo thứ tự các cột.
                modelBang.addRow(new Object[] {dichVu.getMaDichVu(), dichVu.getTenDichVu(),
                    dichVu.getDonViTinh(), dichVu.getDonGia(), dichVu.getTrangThai()});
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
        int dong = tblDichVu.getSelectedRow();
        // Bỏ qua khi chưa có dòng hợp lệ được chọn.
        if (dong < 0 || dong >= danhSachDichVu.size()) {
            return;
        }
        // Lấy bản ghi Java tương ứng với vị trí dòng trên bảng.
        DichVu dichVu = danhSachDichVu.get(dong);
        maDichVuDangChon = dichVu.getMaDichVu();
        // Hiển thị tên dịch vụ trên form.
        txtTenDichVu.setText(dichVu.getTenDichVu());
        // Hiển thị đơn vị tính trên form.
        txtDonViTinh.setText(dichVu.getDonViTinh());
        // Hiển thị đơn giá trên form.
        spnDonGia.setValue(dichVu.getDonGia().doubleValue());
        // Hiển thị trạng thái trên form.
        cboTrangThai.setSelectedItem(dichVu.getTrangThai());
    }

    // Đọc dữ liệu từ form và gọi DAO theo thao tác Thêm hoặc Sửa.
    private void luuDuLieu(boolean dangSua) {
        try {
            // Đọc tên dịch vụ và bỏ khoảng trắng ở hai đầu.
            String ten = txtTenDichVu.getText().trim();
            // Đọc đơn vị tính và bỏ khoảng trắng ở hai đầu.
            String donVi = txtDonViTinh.getText().trim();
            // Kiểm tra các ô bắt buộc trước khi lưu.
            if (ten.isEmpty() || donVi.isEmpty()) {
                throw new IllegalArgumentException("Nhập tên dịch vụ và đơn vị tính.");
            }
            // Sửa cần có khóa của dòng đã chọn trước đó.
            if (dangSua && maDichVuDangChon <= 0) {
                throw new IllegalArgumentException("Chọn dịch vụ cần sửa.");
            }

            // Tạo đối tượng sẽ nhận các giá trị từ ô nhập.
            DichVu dichVu = new DichVu(maDichVuDangChon, ten, donVi,
                    BigDecimal.valueOf(((Number) spnDonGia.getValue()).doubleValue()),
                    (String) cboTrangThai.getSelectedItem());
            // Nhánh sửa dùng khóa cũ để cập nhật đúng bản ghi.
            if (dangSua) {
                // Gọi DAO để ghi thay đổi vào dòng đã chọn.
                dichVuDAO.sua(dichVu);
            } else {
                // Gọi DAO để thêm bản ghi mới.
                dichVuDAO.them(dichVu);
            }
            // Nạp lại bảng để hiển thị kết quả mới nhất.
            napBang();
            // Hiện thông báo kết quả hoặc lỗi cho người dùng.
            JOptionPane.showMessageDialog(this, "Đã lưu dịch vụ.");
        } catch (Exception loi) {
            // Đưa lỗi xử lý về thông báo của màn hình.
            baoLoi(loi);
        }
    }

    // Đặt lại vùng nhập liệu để có thể thêm một bản ghi mới.
    private void lamMoiForm() {
        // Bỏ chọn dòng hiện tại khi làm mới form.
        tblDichVu.clearSelection();
        maDichVuDangChon = 0;
        // Làm trống ô tên dịch vụ.
        txtTenDichVu.setText("");
        // Làm trống ô đơn vị tính.
        txtDonViTinh.setText("");
        // Hiển thị đơn giá trên form.
        spnDonGia.setValue(0.0);
        // Chọn mục đầu tiên cho trạng thái.
        cboTrangThai.setSelectedIndex(0);
    }

    // Xác nhận xóa bản ghi đang chọn và nạp lại bảng.
    private void xoaDong() {
        if (maDichVuDangChon <= 0) {
            // Hiện thông báo kết quả hoặc lỗi cho người dùng.
            JOptionPane.showMessageDialog(this, "Chọn dịch vụ cần xóa.",
                    "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        // Hiện câu hỏi xác nhận trước khi xóa.
        int luaChon = JOptionPane.showConfirmDialog(this,
                "Xóa dịch vụ đã chọn?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        // Chỉ xóa dữ liệu khi người dùng đã xác nhận.
        if (luaChon != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            // Gọi DAO để xóa đúng dòng theo khóa.
            dichVuDAO.xoa(maDichVuDangChon);
            // Nạp lại bảng để hiển thị kết quả mới nhất.
            napBang();
        } catch (java.sql.SQLIntegrityConstraintViolationException loi) {
            // Đưa lỗi xử lý về thông báo của màn hình.
            // Hiện thông báo kết quả hoặc lỗi cho người dùng.
            JOptionPane.showMessageDialog(this,
                    "Dịch vụ đã có lịch sử sử dụng nên không thể xóa."
                    + " Hãy chuyển trạng thái sang Ngừng phục vụ.",
                    "Không thể xóa", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException loi) {
            // Nhận lỗi từ DAO và đưa thông báo lên form.
            baoLoi(loi);
        }
    }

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
        String thongDiep = loi.getMessage() == null ? "Thao tác không thành công." : loi.getMessage();
        // Đổi lỗi ràng buộc cơ sở dữ liệu thành thông báo dễ đọc.
        if (loi instanceof java.sql.SQLIntegrityConstraintViolationException) {
            thongDiep = "Tên dịch vụ đã tồn tại hoặc dịch vụ đang được sử dụng.";
        }
        // Hiện thông báo kết quả hoặc lỗi cho người dùng.
        JOptionPane.showMessageDialog(this, thongDiep, "Thông báo", JOptionPane.ERROR_MESSAGE);
    }

    // Các biến dưới đây là thành phần được tạo trong initComponents.
    // lbl là nhãn, txt là ô nhập, cbo là danh sách chọn, spn là ô số hoặc ngày.
    // btn là nút, pnl là panel, tbl là bảng và scr là vùng cuộn.
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JButton btnLamMoi;
    private JButton btnSua;
    private JButton btnThem;
    private JButton btnTim;
    private JButton btnXoa;
    private JComboBox<String> cboTrangThai;
    private JLabel lblDonGia;
    private JLabel lblDonViTinh;
    private JLabel lblTenDichVu;
    private JLabel lblTimKiem;
    private JLabel lblTrangThai;
    private DefaultTableModel modelBang;
    private JPanel pnlThongTin;
    private JScrollPane scrDichVu;
    private JSpinner spnDonGia;
    private JTable tblDichVu;
    private JTextField txtDonViTinh;
    private JTextField txtTenDichVu;
    private JTextField txtTimKiem;
    // End of variables declaration//GEN-END:variables
}
