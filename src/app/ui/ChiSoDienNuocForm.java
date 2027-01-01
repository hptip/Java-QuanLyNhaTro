package app.ui;

// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.dao.ChiSoDienNuocDAO;
import app.model.ChiSoDienNuoc;
import app.dao.PhongDAO;
import app.model.Phong;
import app.dao.DonGiaDienNuocDAO;
import app.model.DonGiaDienNuoc;
// Dùng các lớp thư viện chuẩn của Java.
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.YearMonth;
import java.sql.SQLException;
import java.util.List;
// Dùng các thành phần Swing để tạo giao diện.
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

// Form kế thừa JPanel để hiển thị và thao tác với dữ liệu chỉ số điện nước.
public class ChiSoDienNuocForm extends JPanel {
    // Hằng định dạng tháng và năm dùng trên form.
    private static final DateTimeFormatter DINH_DANG_KY = DateTimeFormatter.ofPattern("MM/uuuu");
    // Đối tượng DAO để làm việc với dữ liệu chỉ số điện nước.
    private final ChiSoDienNuocDAO dao = new ChiSoDienNuocDAO();
    // Đối tượng DAO để làm việc với dữ liệu phòng.
    private final PhongDAO phongDAO = new PhongDAO();
    // Đối tượng DAO để làm việc với dữ liệu đơn giá điện nước.
    private final DonGiaDienNuocDAO donGiaDAO = new DonGiaDienNuocDAO();
    // Giữ các bản ghi theo thứ tự đang hiển thị trong bảng.
    private List<ChiSoDienNuoc> danhSach = List.of();
    // Giữ bản ghi đang chọn để Sửa hoặc Xóa đúng dòng.
    private ChiSoDienNuoc dongDaChon;
    // Mô hình giữ tên cột và các dòng của JTable.
    private final DefaultTableModel modelBang;

    // Hàm khởi tạo giao diện, gắn sự kiện và nạp dữ liệu ban đầu.
    public ChiSoDienNuocForm() {
        // Tạo các thành phần giao diện từ mã NetBeans sinh.
        initComponents();
        // Đặt giá trị đầu, giới hạn và bước tăng cho chỉ số điện cũ.
        spnChiSoDienCu.setModel(new javax.swing.SpinnerNumberModel(0.0, 0.0, 99999999.99, 0.01));
        // Đặt giá trị đầu, giới hạn và bước tăng cho chỉ số điện mới.
        spnChiSoDienMoi.setModel(new javax.swing.SpinnerNumberModel(0.0, 0.0, 99999999.99, 0.01));
        // Đặt giá trị đầu, giới hạn và bước tăng cho chỉ số nước cũ.
        spnChiSoNuocCu.setModel(new javax.swing.SpinnerNumberModel(0.0, 0.0, 99999999.99, 0.01));
        // Đặt giá trị đầu, giới hạn và bước tăng cho chỉ số nước mới.
        spnChiSoNuocMoi.setModel(new javax.swing.SpinnerNumberModel(0.0, 0.0, 99999999.99, 0.01));
        // Khai báo tên cột và mô hình dữ liệu của bảng.
        modelBang = new DefaultTableModel(new String[]{
            "Phòng", "Kỳ ghi (MM/yyyy)", "Điện cũ (kWh)", "Điện mới (kWh)", "Nước cũ (m³)", "Nước mới (m³)", "Ghi chú", "Tiền điện (đ)", "Tiền nước (đ)"
        }, 0) {
            @Override
            // Quy định ô trong bảng có thể sửa trực tiếp hay không.
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
        // Dùng model làm nguồn dữ liệu hiển thị của JTable.
        tblChiSoDienNuoc.setModel(modelBang);
        // Lắng nghe khi người dùng đổi dòng đang chọn trong bảng.
        tblChiSoDienNuoc.getSelectionModel().addListSelectionListener(suKien -> {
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
        try {
            // Xóa các mục phòng trước khi nạp lại.
            cboPhong.removeAllItems();
            // Đọc từng bản ghi từ danh mục liên quan.
            for (Phong duLieu : phongDAO.layTatCa()) {
                // Thêm một mục vào danh sách chọn phòng.
                cboPhong.addItem(duLieu);
            }
        } catch (SQLException loi) {
            // Nhận lỗi từ DAO và đưa thông báo lên form.
            baoLoi(loi);
            return;
        }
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
            java.util.Map<Integer, Phong> tenPhong = new java.util.HashMap<>();
            // Duyệt các mục trong danh sách chọn.
            for (int i = 0; i < cboPhong.getItemCount(); i++) {
                Phong duLieu = cboPhong.getItemAt(i);
                tenPhong.put(duLieu.getTenPhong(), duLieu);
            }
            // Duyệt từng bản ghi trong danh sách.
            for (ChiSoDienNuoc duLieu : danhSach) {
                // Đưa các giá trị lên bảng theo thứ tự các cột.
                modelBang.addRow(new Object[]{
                    tenPhong.get(duLieu.getTenPhong()), duLieu.getKyGhi().format(DINH_DANG_KY), duLieu.getChiSoDienCu(),
                    duLieu.getChiSoDienMoi(), duLieu.getChiSoNuocCu(), duLieu.getChiSoNuocMoi(),
                    duLieu.getGhiChu(), duLieu.getTienDien(), duLieu.getTienNuoc()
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
        int dong = tblChiSoDienNuoc.getSelectedRow();
        // Bỏ qua khi chưa có dòng hợp lệ được chọn.
        if (dong < 0 || dong >= danhSach.size()) {
            return;
        }
        // Lấy bản ghi Java tương ứng với vị trí dòng trên bảng.
        dongDaChon = danhSach.get(dong);
        // Bỏ lựa chọn cũ trong danh sách phòng.
        cboPhong.setSelectedIndex(-1);
        // Duyệt các mục trong danh sách chọn.
        for (int i = 0; i < cboPhong.getItemCount(); i++) {
            Phong duLieu = cboPhong.getItemAt(i);
            // So sánh khóa để chọn đúng mục tương ứng.
            if (duLieu.getTenPhong() == dongDaChon.getTenPhong()) {
                cboPhong.setSelectedIndex(i);
                break;
            }
        }
        // Hiển thị kỳ tháng trên form.
        txtKyGhi.setText(dongDaChon.getKyGhi().format(DINH_DANG_KY));
        // Hiển thị chỉ số điện cũ trên form.
        spnChiSoDienCu.setValue(dongDaChon.getChiSoDienCu().doubleValue());
        // Hiển thị chỉ số điện mới trên form.
        spnChiSoDienMoi.setValue(dongDaChon.getChiSoDienMoi().doubleValue());
        // Hiển thị chỉ số nước cũ trên form.
        spnChiSoNuocCu.setValue(dongDaChon.getChiSoNuocCu().doubleValue());
        // Hiển thị chỉ số nước mới trên form.
        spnChiSoNuocMoi.setValue(dongDaChon.getChiSoNuocMoi().doubleValue());
        // Hiển thị ghi chú trên form.
        txtGhiChu.setText(dongDaChon.getGhiChu());
    }

    // Đọc ô nhập, kiểm tra dữ liệu và tạo đối tượng để lưu.
    private ChiSoDienNuoc docForm() {
        // Tạo đối tượng sẽ nhận các giá trị từ ô nhập.
        ChiSoDienNuoc duLieu = new ChiSoDienNuoc();
        // Đọc phòng đang chọn trong combo box.
        Phong phong = (Phong) cboPhong.getSelectedItem();
        // Xử lý trường hợp chưa có phòng.
        if (phong == null) {
            throw new IllegalArgumentException("Hãy chọn phòng.");
        }
        // Gán số phòng vào đối tượng trước khi lưu.
        duLieu.setTenPhong(phong.getTenPhong());
        // Đọc kỳ tháng và bỏ khoảng trắng ở hai đầu.
        duLieu.setKyGhi(YearMonth.parse(txtKyGhi.getText().trim(), DINH_DANG_KY).atDay(1));
        // Gán chỉ số điện cũ vào đối tượng trước khi lưu.
        duLieu.setChiSoDienCu(BigDecimal.valueOf(((Number) spnChiSoDienCu.getValue()).doubleValue()).setScale(2, java.math.RoundingMode.UNNECESSARY));
        // Gán chỉ số điện mới vào đối tượng trước khi lưu.
        duLieu.setChiSoDienMoi(BigDecimal.valueOf(((Number) spnChiSoDienMoi.getValue()).doubleValue()).setScale(2, java.math.RoundingMode.UNNECESSARY));
        // Gán chỉ số nước cũ vào đối tượng trước khi lưu.
        duLieu.setChiSoNuocCu(BigDecimal.valueOf(((Number) spnChiSoNuocCu.getValue()).doubleValue()).setScale(2, java.math.RoundingMode.UNNECESSARY));
        // Gán chỉ số nước mới vào đối tượng trước khi lưu.
        duLieu.setChiSoNuocMoi(BigDecimal.valueOf(((Number) spnChiSoNuocMoi.getValue()).doubleValue()).setScale(2, java.math.RoundingMode.UNNECESSARY));
        // Đọc ghi chú và bỏ khoảng trắng ở hai đầu.
        String ghiChu = txtGhiChu.getText().trim();
        // Giới hạn ghi chú trong 200 ký tự.
        if (ghiChu.length() > 200) {
            throw new IllegalArgumentException("Ghi chú tối đa 200 ký tự.");
        }
        // Gán ghi chú vào đối tượng trước khi lưu.
        duLieu.setGhiChu(ghiChu);
        // Chỉ số mới không được nhỏ hơn chỉ số đã ghi trước đó.
        if (duLieu.getChiSoDienMoi().compareTo(duLieu.getChiSoDienCu()) < 0
                || duLieu.getChiSoNuocMoi().compareTo(duLieu.getChiSoNuocCu()) < 0) {
            throw new IllegalArgumentException("Chỉ số mới phải lớn hơn hoặc bằng chỉ số cũ.");
        }
        // Trả đối tượng đã đọc xong để chuyển xuống DAO.
        return duLieu;
    }

    // Tra đơn giá tháng, lưu đơn giá áp dụng cùng bản chốt và nạp lại bảng.
    private void luu(boolean dangSua) {
        // Sửa cần có khóa của dòng đã chọn trước đó.
        if (dangSua && dongDaChon == null) {
            // Hiện thông báo kết quả hoặc lỗi cho người dùng.
            JOptionPane.showMessageDialog(this, "Chọn dòng cần sửa.");
            return;
        }
        try {
            // Đọc chỉ số điện cũ người dùng vừa gõ vào spinner trước khi lưu.
            spnChiSoDienCu.commitEdit();
            // Đọc chỉ số điện mới người dùng vừa gõ vào spinner trước khi lưu.
            spnChiSoDienMoi.commitEdit();
            // Đọc chỉ số nước cũ người dùng vừa gõ vào spinner trước khi lưu.
            spnChiSoNuocCu.commitEdit();
            // Đọc chỉ số nước mới người dùng vừa gõ vào spinner trước khi lưu.
            spnChiSoNuocMoi.commitEdit();
            // Kiểm tra các ô và chuyển dữ liệu nhập thành đối tượng.
            ChiSoDienNuoc duLieu = docForm();
            // Lấy đơn giá đúng tháng để lưu cùng bản chốt.
            DonGiaDienNuoc donGia = donGiaDAO.layTheoKy(duLieu.getKyGhi());
            // Xử lý trường hợp chưa có đơn giá đúng kỳ.
            if (donGia == null) {
                throw new IllegalArgumentException("Chưa có đơn giá điện nước cho kỳ này.");
            }
            // Gán giá điện vào đối tượng trước khi lưu.
            duLieu.setDonGiaDien(donGia.getDonGiaDien());
            // Gán giá nước vào đối tượng trước khi lưu.
            duLieu.setDonGiaNuoc(donGia.getDonGiaNuoc());
            boolean daLuu;
            // Nhánh sửa dùng khóa cũ để cập nhật đúng bản ghi.
            if (dangSua) {
                // Giữ lại mã của dòng đã chọn để sửa đúng bản ghi.
                duLieu.setMaChiSo(dongDaChon.getMaChiSo());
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
            JOptionPane.showMessageDialog(this, "Kỳ ghi cần đúng định dạng MM/yyyy.");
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
            if (!dao.xoa(dongDaChon.getMaChiSo())) {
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
        tblChiSoDienNuoc.clearSelection();
        // Danh sách có dữ liệu thì có thể chọn lại mục đầu.
        if (cboPhong.getItemCount() > 0) {
            // Chọn mục đầu tiên cho phòng.
            cboPhong.setSelectedIndex(0);
        }
        // Đặt kỳ tháng về ngày hoặc kỳ hiện tại.
        txtKyGhi.setText(YearMonth.now().format(DINH_DANG_KY));
        // Hiển thị chỉ số điện cũ trên form.
        spnChiSoDienCu.setValue(0.0);
        // Hiển thị chỉ số điện mới trên form.
        spnChiSoDienMoi.setValue(0.0);
        // Hiển thị chỉ số nước cũ trên form.
        spnChiSoNuocCu.setValue(0.0);
        // Hiển thị chỉ số nước mới trên form.
        spnChiSoNuocMoi.setValue(0.0);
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
        JOptionPane.showMessageDialog(this, thongBao, "Chỉ số điện nước", JOptionPane.ERROR_MESSAGE);
    }

    // NetBeans tạo giao diện ở đây theo thiết kế của tệp .form. Chỉnh bằng tab Design.
    // new tạo thành phần, add gắn vào vùng chứa và setBounds đặt vị trí, kích thước.
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlThongTin = new javax.swing.JPanel();
        lblTenPhong = new javax.swing.JLabel();
        cboPhong = new javax.swing.JComboBox<>();
        lblKyGhi = new javax.swing.JLabel();
        txtKyGhi = new javax.swing.JTextField();
        lblChiSoDienCu = new javax.swing.JLabel();
        spnChiSoDienCu = new javax.swing.JSpinner();
        lblChiSoDienMoi = new javax.swing.JLabel();
        spnChiSoDienMoi = new javax.swing.JSpinner();
        lblChiSoNuocCu = new javax.swing.JLabel();
        spnChiSoNuocCu = new javax.swing.JSpinner();
        lblChiSoNuocMoi = new javax.swing.JLabel();
        spnChiSoNuocMoi = new javax.swing.JSpinner();
        lblGhiChu = new javax.swing.JLabel();
        txtGhiChu = new javax.swing.JTextField();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTimKiem = new javax.swing.JLabel();
        txtTimKiem = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        scrChiSoDienNuoc = new javax.swing.JScrollPane();
        tblChiSoDienNuoc = new javax.swing.JTable();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setLayout(new java.awt.BorderLayout(8, 8));
        pnlThongTin.setBorder(javax.swing.BorderFactory.createTitledBorder("Chỉ số điện nước"));
        pnlThongTin.setPreferredSize(new java.awt.Dimension(805, 227));
        pnlThongTin.setLayout(null);

        lblTenPhong.setText("Phòng");
        pnlThongTin.add(lblTenPhong);
        lblTenPhong.setBounds(15, 25, 154, 28);

        pnlThongTin.add(cboPhong);
        cboPhong.setBounds(170, 25, 224, 28);

        lblKyGhi.setText("Kỳ ghi (MM/yyyy)");
        pnlThongTin.add(lblKyGhi);
        lblKyGhi.setBounds(405, 25, 154, 28);

        pnlThongTin.add(txtKyGhi);
        txtKyGhi.setBounds(560, 25, 224, 28);

        lblChiSoDienCu.setText("Điện cũ (kWh)");
        pnlThongTin.add(lblChiSoDienCu);
        lblChiSoDienCu.setBounds(15, 63, 154, 28);

        pnlThongTin.add(spnChiSoDienCu);
        spnChiSoDienCu.setBounds(170, 63, 224, 28);

        lblChiSoDienMoi.setText("Điện mới (kWh)");
        pnlThongTin.add(lblChiSoDienMoi);
        lblChiSoDienMoi.setBounds(405, 63, 154, 28);

        pnlThongTin.add(spnChiSoDienMoi);
        spnChiSoDienMoi.setBounds(560, 63, 224, 28);

        lblChiSoNuocCu.setText("Nước cũ (m³)");
        pnlThongTin.add(lblChiSoNuocCu);
        lblChiSoNuocCu.setBounds(15, 101, 154, 28);

        pnlThongTin.add(spnChiSoNuocCu);
        spnChiSoNuocCu.setBounds(170, 101, 224, 28);

        lblChiSoNuocMoi.setText("Nước mới (m³)");
        pnlThongTin.add(lblChiSoNuocMoi);
        lblChiSoNuocMoi.setBounds(405, 101, 154, 28);

        pnlThongTin.add(spnChiSoNuocMoi);
        spnChiSoNuocMoi.setBounds(560, 101, 224, 28);

        lblGhiChu.setText("Ghi chú");
        pnlThongTin.add(lblGhiChu);
        lblGhiChu.setBounds(15, 139, 154, 28);

        pnlThongTin.add(txtGhiChu);
        txtGhiChu.setBounds(170, 139, 224, 28);

        btnThem.setText("Thêm");
        pnlThongTin.add(btnThem);
        btnThem.setBounds(15, 182, 75, 28);

        btnSua.setText("Sửa");
        pnlThongTin.add(btnSua);
        btnSua.setBounds(97, 182, 75, 28);

        btnXoa.setText("Xóa");
        pnlThongTin.add(btnXoa);
        btnXoa.setBounds(179, 182, 75, 28);

        btnLamMoi.setText("Làm mới");
        pnlThongTin.add(btnLamMoi);
        btnLamMoi.setBounds(261, 182, 94, 28);

        lblTimKiem.setText("Tìm kiếm:");
        pnlThongTin.add(lblTimKiem);
        lblTimKiem.setBounds(405, 182, 70, 28);

        pnlThongTin.add(txtTimKiem);
        txtTimKiem.setBounds(480, 182, 225, 28);

        btnTim.setText("Tìm");
        pnlThongTin.add(btnTim);
        btnTim.setBounds(713, 182, 71, 28);

        add(pnlThongTin, java.awt.BorderLayout.NORTH);
        scrChiSoDienNuoc.setViewportView(tblChiSoDienNuoc);
        add(scrChiSoDienNuoc, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Các biến dưới đây là thành phần được tạo trong initComponents.
    // lbl là nhãn, txt là ô nhập, cbo là danh sách chọn, spn là ô số hoặc ngày.
    // btn là nút, pnl là panel, tbl là bảng và scr là vùng cuộn.
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlThongTin;
    private javax.swing.JLabel lblTenPhong;
    private javax.swing.JComboBox<Phong> cboPhong;
    private javax.swing.JLabel lblKyGhi;
    private javax.swing.JTextField txtKyGhi;
    private javax.swing.JLabel lblChiSoDienCu;
    private javax.swing.JSpinner spnChiSoDienCu;
    private javax.swing.JLabel lblChiSoDienMoi;
    private javax.swing.JSpinner spnChiSoDienMoi;
    private javax.swing.JLabel lblChiSoNuocCu;
    private javax.swing.JSpinner spnChiSoNuocCu;
    private javax.swing.JLabel lblChiSoNuocMoi;
    private javax.swing.JSpinner spnChiSoNuocMoi;
    private javax.swing.JLabel lblGhiChu;
    private javax.swing.JTextField txtGhiChu;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnXoa;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JLabel lblTimKiem;
    private javax.swing.JTextField txtTimKiem;
    private javax.swing.JButton btnTim;
    private javax.swing.JScrollPane scrChiSoDienNuoc;
    private javax.swing.JTable tblChiSoDienNuoc;
    // End of variables declaration//GEN-END:variables
}
