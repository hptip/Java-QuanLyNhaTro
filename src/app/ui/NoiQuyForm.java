package app.ui;

// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.dao.NoiQuyDAO;
import app.model.NoiQuy;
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

// Form kế thừa JPanel để hiển thị và thao tác với dữ liệu nội quy.
public class NoiQuyForm extends JPanel {
    // Hằng định dạng ngày dùng chung khi đọc ô nhập và hiển thị.
    private static final DateTimeFormatter DINH_DANG_NGAY =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    // Đối tượng DAO để làm việc với dữ liệu nội quy.
    private final NoiQuyDAO dao = new NoiQuyDAO();
    // Giữ các bản ghi theo thứ tự đang hiển thị trong bảng.
    private List<NoiQuy> danhSach = List.of();
    // Giữ bản ghi đang chọn để Sửa hoặc Xóa đúng dòng.
    private NoiQuy dongDaChon;
    // Mô hình giữ tên cột và các dòng của JTable.
    private final DefaultTableModel modelBang;

    // Hàm khởi tạo giao diện, gắn sự kiện và nạp dữ liệu ban đầu.
    public NoiQuyForm() {
        // Tạo các thành phần giao diện từ mã NetBeans sinh.
        initComponents();
        // Khai báo tên cột và mô hình dữ liệu của bảng.
        modelBang = new DefaultTableModel(new String[]{
            "Tên nội quy", "Nội dung", "Ngày ban hành", "Trạng thái"
        }, 0) {
            @Override
            // Quy định ô trong bảng có thể sửa trực tiếp hay không.
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
        // Dùng model làm nguồn dữ liệu hiển thị của JTable.
        tblNoiQuy.setModel(modelBang);
        // Lắng nghe khi người dùng đổi dòng đang chọn trong bảng.
        tblNoiQuy.getSelectionModel().addListSelectionListener(suKien -> {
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
            for (NoiQuy duLieu : danhSach) {
                // Đưa các giá trị lên bảng theo thứ tự các cột.
                modelBang.addRow(new Object[]{
                    duLieu.getTenNoiQuy(), duLieu.getNoiDung(), duLieu.getNgayBanHanh().format(DINH_DANG_NGAY),
                    duLieu.getTrangThai()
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
        int dong = tblNoiQuy.getSelectedRow();
        // Bỏ qua khi chưa có dòng hợp lệ được chọn.
        if (dong < 0 || dong >= danhSach.size()) {
            return;
        }
        // Lấy bản ghi Java tương ứng với vị trí dòng trên bảng.
        dongDaChon = danhSach.get(dong);
        // Hiển thị tên nội quy trên form.
        txtTenNoiQuy.setText(dongDaChon.getTenNoiQuy());
        // Hiển thị nội dung trên form.
        txtNoiDung.setText(dongDaChon.getNoiDung());
        // Hiển thị ngày ban hành trên form.
        txtNgayBanHanh.setText(dongDaChon.getNgayBanHanh().format(DINH_DANG_NGAY));
        // Hiển thị trạng thái trên form.
        cboTrangThai.setSelectedItem(dongDaChon.getTrangThai());
    }

    // Đọc ô nhập, kiểm tra dữ liệu và tạo đối tượng để lưu.
    private NoiQuy docForm() {
        // Tạo đối tượng sẽ nhận các giá trị từ ô nhập.
        NoiQuy duLieu = new NoiQuy();
        // Đọc tên nội quy và bỏ khoảng trắng ở hai đầu.
        String tenNoiQuy = txtTenNoiQuy.getText().trim();
        // Yêu cầu tên nội quy có từ 1 đến 100 ký tự.
        if (tenNoiQuy.isEmpty() || tenNoiQuy.length() > 100) {
            throw new IllegalArgumentException("Tên nội quy cần từ 1 đến 100 ký tự.");
        }
        // Gán tên nội quy vào đối tượng trước khi lưu.
        duLieu.setTenNoiQuy(tenNoiQuy);
        // Đọc nội dung và bỏ khoảng trắng ở hai đầu.
        String noiDung = txtNoiDung.getText().trim();
        // Yêu cầu nội dung có từ 1 đến 500 ký tự.
        if (noiDung.isEmpty() || noiDung.length() > 500) {
            throw new IllegalArgumentException("Nội dung cần từ 1 đến 500 ký tự.");
        }
        // Gán nội dung vào đối tượng trước khi lưu.
        duLieu.setNoiDung(noiDung);
        // Chuyển chuỗi ngày hoặc tháng thành kiểu ngày trước khi lưu.
        duLieu.setNgayBanHanh(LocalDate.parse(txtNgayBanHanh.getText().trim(), DINH_DANG_NGAY));
        // Gán trạng thái vào đối tượng trước khi lưu.
        duLieu.setTrangThai((String) cboTrangThai.getSelectedItem());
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
            NoiQuy duLieu = docForm();
            boolean daLuu;
            // Nhánh sửa dùng khóa cũ để cập nhật đúng bản ghi.
            if (dangSua) {
                // Giữ lại mã của dòng đã chọn để sửa đúng bản ghi.
                duLieu.setMaNoiQuy(dongDaChon.getMaNoiQuy());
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
            // So sánh khóa để chọn đúng mục tương ứng.
            if (!dao.xoa(dongDaChon.getMaNoiQuy())) {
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
        tblNoiQuy.clearSelection();
        // Làm trống ô tên nội quy.
        txtTenNoiQuy.setText("");
        // Làm trống ô nội dung.
        txtNoiDung.setText("");
        // Đặt ngày ban hành về ngày hoặc kỳ hiện tại.
        txtNgayBanHanh.setText(LocalDate.now().format(DINH_DANG_NGAY));
        // Danh sách có dữ liệu thì có thể chọn lại mục đầu.
        if (cboTrangThai.getItemCount() > 0) {
            // Chọn mục đầu tiên cho trạng thái.
            cboTrangThai.setSelectedIndex(0);
        }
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
        JOptionPane.showMessageDialog(this, thongBao, "Nội quy", JOptionPane.ERROR_MESSAGE);
    }

    // NetBeans tạo giao diện ở đây theo thiết kế của tệp .form. Chỉnh bằng tab Design.
    // new tạo thành phần, add gắn vào vùng chứa và setBounds đặt vị trí, kích thước.
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlThongTin = new javax.swing.JPanel();
        lblTenNoiQuy = new javax.swing.JLabel();
        txtTenNoiQuy = new javax.swing.JTextField();
        lblNoiDung = new javax.swing.JLabel();
        txtNoiDung = new javax.swing.JTextField();
        lblNgayBanHanh = new javax.swing.JLabel();
        txtNgayBanHanh = new javax.swing.JTextField();
        lblTrangThai = new javax.swing.JLabel();
        cboTrangThai = new javax.swing.JComboBox<>();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTimKiem = new javax.swing.JLabel();
        txtTimKiem = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        scrNoiQuy = new javax.swing.JScrollPane();
        tblNoiQuy = new javax.swing.JTable();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setLayout(new java.awt.BorderLayout(8, 8));
        pnlThongTin.setBorder(javax.swing.BorderFactory.createTitledBorder("Nội quy"));
        pnlThongTin.setPreferredSize(new java.awt.Dimension(805, 151));
        pnlThongTin.setLayout(null);

        lblTenNoiQuy.setText("Tên nội quy");
        pnlThongTin.add(lblTenNoiQuy);
        lblTenNoiQuy.setBounds(15, 25, 154, 28);

        pnlThongTin.add(txtTenNoiQuy);
        txtTenNoiQuy.setBounds(170, 25, 224, 28);

        lblNoiDung.setText("Nội dung");
        pnlThongTin.add(lblNoiDung);
        lblNoiDung.setBounds(405, 25, 154, 28);

        pnlThongTin.add(txtNoiDung);
        txtNoiDung.setBounds(560, 25, 224, 28);

        lblNgayBanHanh.setText("Ngày ban hành (dd/MM/yyyy)");
        pnlThongTin.add(lblNgayBanHanh);
        lblNgayBanHanh.setBounds(15, 63, 154, 28);

        pnlThongTin.add(txtNgayBanHanh);
        txtNgayBanHanh.setBounds(170, 63, 224, 28);

        lblTrangThai.setText("Trạng thái");
        pnlThongTin.add(lblTrangThai);
        lblTrangThai.setBounds(405, 63, 154, 28);

        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Đang áp dụng", "Ngừng áp dụng"}));
        pnlThongTin.add(cboTrangThai);
        cboTrangThai.setBounds(560, 63, 224, 28);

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
        btnLamMoi.setBounds(261, 106, 94, 28);

        lblTimKiem.setText("Tìm kiếm:");
        pnlThongTin.add(lblTimKiem);
        lblTimKiem.setBounds(405, 106, 70, 28);

        pnlThongTin.add(txtTimKiem);
        txtTimKiem.setBounds(480, 106, 225, 28);

        btnTim.setText("Tìm");
        pnlThongTin.add(btnTim);
        btnTim.setBounds(713, 106, 71, 28);

        add(pnlThongTin, java.awt.BorderLayout.NORTH);
        scrNoiQuy.setViewportView(tblNoiQuy);
        add(scrNoiQuy, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Các biến dưới đây là thành phần được tạo trong initComponents.
    // lbl là nhãn, txt là ô nhập, cbo là danh sách chọn, spn là ô số hoặc ngày.
    // btn là nút, pnl là panel, tbl là bảng và scr là vùng cuộn.
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlThongTin;
    private javax.swing.JLabel lblTenNoiQuy;
    private javax.swing.JTextField txtTenNoiQuy;
    private javax.swing.JLabel lblNoiDung;
    private javax.swing.JTextField txtNoiDung;
    private javax.swing.JLabel lblNgayBanHanh;
    private javax.swing.JTextField txtNgayBanHanh;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnXoa;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JLabel lblTimKiem;
    private javax.swing.JTextField txtTimKiem;
    private javax.swing.JButton btnTim;
    private javax.swing.JScrollPane scrNoiQuy;
    private javax.swing.JTable tblNoiQuy;
    // End of variables declaration//GEN-END:variables
}
