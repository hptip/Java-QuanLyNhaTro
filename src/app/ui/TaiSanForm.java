package app.ui;

// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.dao.TaiSanDAO;
import app.model.TaiSan;
// Dùng các lớp thư viện chuẩn của Java.
import java.sql.SQLException;
import java.util.List;
// Dùng các thành phần Swing để tạo giao diện.
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

// Form kế thừa JPanel để hiển thị và thao tác với dữ liệu tài sản chung.
public class TaiSanForm extends JPanel {
    // Đối tượng DAO để làm việc với dữ liệu tài sản chung.
    private final TaiSanDAO dao = new TaiSanDAO();
    // Giữ các bản ghi theo thứ tự đang hiển thị trong bảng.
    private List<TaiSan> danhSach = List.of();
    // Giữ bản ghi đang chọn để Sửa hoặc Xóa đúng dòng.
    private TaiSan dongDaChon;
    // Mô hình giữ tên cột và các dòng của JTable.
    private final DefaultTableModel modelBang;

    // Hàm khởi tạo giao diện, gắn sự kiện và nạp dữ liệu ban đầu.
    public TaiSanForm() {
        // Tạo các thành phần giao diện từ mã NetBeans sinh.
        initComponents();
        // Đặt giá trị đầu, giới hạn và bước tăng cho số lượng.
        spnSoLuong.setModel(new javax.swing.SpinnerNumberModel(1, 1, 100000, 1));
        // Khai báo tên cột và mô hình dữ liệu của bảng.
        modelBang = new DefaultTableModel(new String[]{
            "Tên tài sản", "Vị trí", "Số lượng", "Tình trạng", "Ghi chú"
        }, 0) {
            @Override
            // Quy định ô trong bảng có thể sửa trực tiếp hay không.
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
        // Dùng model làm nguồn dữ liệu hiển thị của JTable.
        tblTaiSan.setModel(modelBang);
        // Lắng nghe khi người dùng đổi dòng đang chọn trong bảng.
        tblTaiSan.getSelectionModel().addListSelectionListener(suKien -> {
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
            for (TaiSan duLieu : danhSach) {
                // Đưa các giá trị lên bảng theo thứ tự các cột.
                modelBang.addRow(new Object[]{
                    duLieu.getTenTaiSan(), duLieu.getViTri(), duLieu.getSoLuong(),
                    duLieu.getTinhTrang(), duLieu.getGhiChu()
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
        int dong = tblTaiSan.getSelectedRow();
        // Bỏ qua khi chưa có dòng hợp lệ được chọn.
        if (dong < 0 || dong >= danhSach.size()) {
            return;
        }
        // Lấy bản ghi Java tương ứng với vị trí dòng trên bảng.
        dongDaChon = danhSach.get(dong);
        // Hiển thị tên tài sản trên form.
        txtTenTaiSan.setText(dongDaChon.getTenTaiSan());
        // Hiển thị vị trí trên form.
        txtViTri.setText(dongDaChon.getViTri());
        // Hiển thị số lượng trên form.
        spnSoLuong.setValue(dongDaChon.getSoLuong());
        // Hiển thị tình trạng trên form.
        cboTinhTrang.setSelectedItem(dongDaChon.getTinhTrang());
        // Hiển thị ghi chú trên form.
        txtGhiChu.setText(dongDaChon.getGhiChu());
    }

    // Đọc ô nhập, kiểm tra dữ liệu và tạo đối tượng để lưu.
    private TaiSan docForm() {
        // Tạo đối tượng sẽ nhận các giá trị từ ô nhập.
        TaiSan duLieu = new TaiSan();
        // Đọc tên tài sản và bỏ khoảng trắng ở hai đầu.
        String tenTaiSan = txtTenTaiSan.getText().trim();
        // Yêu cầu tên tài sản có từ 1 đến 100 ký tự.
        if (tenTaiSan.isEmpty() || tenTaiSan.length() > 100) {
            throw new IllegalArgumentException("Tên tài sản cần từ 1 đến 100 ký tự.");
        }
        // Gán tên tài sản vào đối tượng trước khi lưu.
        duLieu.setTenTaiSan(tenTaiSan);
        // Đọc vị trí và bỏ khoảng trắng ở hai đầu.
        String viTri = txtViTri.getText().trim();
        // Yêu cầu vị trí có từ 1 đến 100 ký tự.
        if (viTri.isEmpty() || viTri.length() > 100) {
            throw new IllegalArgumentException("Vị trí cần từ 1 đến 100 ký tự.");
        }
        // Gán vị trí vào đối tượng trước khi lưu.
        duLieu.setViTri(viTri);
        // Gán số lượng vào đối tượng trước khi lưu.
        duLieu.setSoLuong(((Number) spnSoLuong.getValue()).intValue());
        // Gán tình trạng vào đối tượng trước khi lưu.
        duLieu.setTinhTrang((String) cboTinhTrang.getSelectedItem());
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
            // Đọc số lượng người dùng vừa gõ vào spinner trước khi lưu.
            spnSoLuong.commitEdit();
            // Kiểm tra các ô và chuyển dữ liệu nhập thành đối tượng.
            TaiSan duLieu = docForm();
            boolean daLuu;
            // Nhánh sửa dùng khóa cũ để cập nhật đúng bản ghi.
            if (dangSua) {
                // Giữ lại mã của dòng đã chọn để sửa đúng bản ghi.
                duLieu.setMaTaiSan(dongDaChon.getMaTaiSan());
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
        } catch (java.text.ParseException | ArithmeticException loi) {
            // Bắt lỗi nhập số hoặc lỗi độ chính xác của số.
            // Hiện thông báo kết quả hoặc lỗi cho người dùng.
            JOptionPane.showMessageDialog(this, "Kiểm tra giá trị số đã nhập.");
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
            if (!dao.xoa(dongDaChon.getMaTaiSan())) {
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
        tblTaiSan.clearSelection();
        // Làm trống ô tên tài sản.
        txtTenTaiSan.setText("");
        // Làm trống ô vị trí.
        txtViTri.setText("");
        // Hiển thị số lượng trên form.
        spnSoLuong.setValue(1);
        // Danh sách có dữ liệu thì có thể chọn lại mục đầu.
        if (cboTinhTrang.getItemCount() > 0) {
            // Chọn mục đầu tiên cho tình trạng.
            cboTinhTrang.setSelectedIndex(0);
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
        JOptionPane.showMessageDialog(this, thongBao, "Tài sản chung", JOptionPane.ERROR_MESSAGE);
    }

    // NetBeans tạo giao diện ở đây theo thiết kế của tệp .form. Chỉnh bằng tab Design.
    // new tạo thành phần, add gắn vào vùng chứa và setBounds đặt vị trí, kích thước.
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlThongTin = new javax.swing.JPanel();
        lblTenTaiSan = new javax.swing.JLabel();
        txtTenTaiSan = new javax.swing.JTextField();
        lblViTri = new javax.swing.JLabel();
        txtViTri = new javax.swing.JTextField();
        lblSoLuong = new javax.swing.JLabel();
        spnSoLuong = new javax.swing.JSpinner();
        lblTinhTrang = new javax.swing.JLabel();
        cboTinhTrang = new javax.swing.JComboBox<>();
        lblGhiChu = new javax.swing.JLabel();
        txtGhiChu = new javax.swing.JTextField();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTimKiem = new javax.swing.JLabel();
        txtTimKiem = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        scrTaiSan = new javax.swing.JScrollPane();
        tblTaiSan = new javax.swing.JTable();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setLayout(new java.awt.BorderLayout(8, 8));
        pnlThongTin.setBorder(javax.swing.BorderFactory.createTitledBorder("Tài sản chung"));
        pnlThongTin.setPreferredSize(new java.awt.Dimension(805, 189));
        pnlThongTin.setLayout(null);

        lblTenTaiSan.setText("Tên tài sản");
        pnlThongTin.add(lblTenTaiSan);
        lblTenTaiSan.setBounds(15, 25, 154, 28);

        pnlThongTin.add(txtTenTaiSan);
        txtTenTaiSan.setBounds(170, 25, 224, 28);

        lblViTri.setText("Vị trí");
        pnlThongTin.add(lblViTri);
        lblViTri.setBounds(405, 25, 154, 28);

        pnlThongTin.add(txtViTri);
        txtViTri.setBounds(560, 25, 224, 28);

        lblSoLuong.setText("Số lượng");
        pnlThongTin.add(lblSoLuong);
        lblSoLuong.setBounds(15, 63, 154, 28);

        pnlThongTin.add(spnSoLuong);
        spnSoLuong.setBounds(170, 63, 224, 28);

        lblTinhTrang.setText("Tình trạng");
        pnlThongTin.add(lblTinhTrang);
        lblTinhTrang.setBounds(405, 63, 154, 28);

        cboTinhTrang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Tốt", "Cần sửa", "Hỏng", "Ngừng sử dụng"}));
        pnlThongTin.add(cboTinhTrang);
        cboTinhTrang.setBounds(560, 63, 224, 28);

        lblGhiChu.setText("Ghi chú");
        pnlThongTin.add(lblGhiChu);
        lblGhiChu.setBounds(15, 101, 154, 28);

        pnlThongTin.add(txtGhiChu);
        txtGhiChu.setBounds(170, 101, 224, 28);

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
        scrTaiSan.setViewportView(tblTaiSan);
        add(scrTaiSan, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Các biến dưới đây là thành phần được tạo trong initComponents.
    // lbl là nhãn, txt là ô nhập, cbo là danh sách chọn, spn là ô số hoặc ngày.
    // btn là nút, pnl là panel, tbl là bảng và scr là vùng cuộn.
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlThongTin;
    private javax.swing.JLabel lblTenTaiSan;
    private javax.swing.JTextField txtTenTaiSan;
    private javax.swing.JLabel lblViTri;
    private javax.swing.JTextField txtViTri;
    private javax.swing.JLabel lblSoLuong;
    private javax.swing.JSpinner spnSoLuong;
    private javax.swing.JLabel lblTinhTrang;
    private javax.swing.JComboBox<String> cboTinhTrang;
    private javax.swing.JLabel lblGhiChu;
    private javax.swing.JTextField txtGhiChu;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnXoa;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JLabel lblTimKiem;
    private javax.swing.JTextField txtTimKiem;
    private javax.swing.JButton btnTim;
    private javax.swing.JScrollPane scrTaiSan;
    private javax.swing.JTable tblTaiSan;
    // End of variables declaration//GEN-END:variables
}
