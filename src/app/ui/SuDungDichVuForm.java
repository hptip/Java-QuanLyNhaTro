package app.ui;

// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.dao.DichVuDAO;
import app.dao.PhongDAO;
import app.dao.SuDungDichVuDAO;
import app.model.DichVu;
import app.model.Phong;
import app.model.SuDungDichVu;
// Dùng các lớp thư viện chuẩn của Java.
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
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
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;

// Form kế thừa JPanel để hiển thị và thao tác với dữ liệu lượt sử dụng dịch vụ.
public class SuDungDichVuForm extends JPanel {
    // Đối tượng DAO để làm việc với dữ liệu lượt sử dụng dịch vụ.
    private final SuDungDichVuDAO suDungDichVuDAO = new SuDungDichVuDAO();
    // Đối tượng DAO để làm việc với dữ liệu phòng.
    private final PhongDAO phongDAO = new PhongDAO();
    // Đối tượng DAO để làm việc với dữ liệu dịch vụ.
    private final DichVuDAO dichVuDAO = new DichVuDAO();
    // Giữ các bản ghi theo thứ tự đang hiển thị trong bảng.
    private List<SuDungDichVu> danhSachSuDung = new ArrayList<>();
    // Giữ mã của bản ghi đang chọn. Giá trị 0 nghĩa là chưa chọn.
    private int maSuDungDangChon;
    // Giữ mã dịch vụ của lượt đã lưu để tiếp tục nhận diện hoặc đọc lại bản ghi đã lưu.
    private int maDichVuBanDau;
    // Giữ đơn giá của lượt đã lưu để tiếp tục nhận diện hoặc đọc lại bản ghi đã lưu.
    private BigDecimal donGiaBanDau;
    // Giữ đơn vị của lượt đã lưu để tiếp tục nhận diện hoặc đọc lại bản ghi đã lưu.
    private String donViTinhBanDau;

    // Hàm khởi tạo giao diện, gắn sự kiện và nạp dữ liệu ban đầu.
    public SuDungDichVuForm() {
        // Tạo các thành phần giao diện từ mã NetBeans sinh.
        initComponents();
        // Dùng spinner kiểu ngày để chọn ngày sử dụng.
        spnNgaySuDung.setModel(new SpinnerDateModel());
        // Đặt cách hiển thị ngày cho ô ngày sử dụng.
        spnNgaySuDung.setEditor(new JSpinner.DateEditor(spnNgaySuDung, "yyyy-MM-dd"));
        // Đặt giá trị đầu, giới hạn và bước tăng cho số lượng.
        spnSoLuong.setModel(new SpinnerNumberModel(1.0, 0.01, 1_000_000.0, 1.0));
        // Đặt giá trị đầu, giới hạn và bước tăng cho đơn giá.
        spnDonGia.setModel(new SpinnerNumberModel(0.0, 0.0, 1_000_000_000.0, 1.0));
        // Khóa ô đơn giá vì giá trị được chương trình điền hoặc tính.
        spnDonGia.setEnabled(false);
        // Khai báo tên cột và mô hình dữ liệu của bảng.
        modelBang = taoBang("Mã", "Phòng", "Dịch vụ / đơn vị", "Ngày dùng", "Số lượng",
                "Đơn giá áp dụng", "Thành tiền");
        // Dùng model làm nguồn dữ liệu hiển thị của JTable.
        tblSuDung.setModel(modelBang);

        // Khi đổi dịch vụ, nạp lại giá đang hiển thị.
        cboDichVu.addActionListener(suKien -> capNhatDonGia());
        // Lắng nghe khi người dùng đổi dòng đang chọn trong bảng.
        tblSuDung.getSelectionModel().addListSelectionListener(suKien -> {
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
            napDanhSachPhong();
            napDanhSachDichVu();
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
        napDanhSachPhong();
        napDanhSachDichVu();
        // Nạp lại bảng để hiển thị kết quả mới nhất.
        napBang();
    }

    // NetBeans tạo giao diện ở đây theo thiết kế của tệp .form. Chỉnh bằng tab Design.
    // new tạo thành phần, add gắn vào vùng chứa và setBounds đặt vị trí, kích thước.
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlThongTin = new JPanel(null);
        lblPhong = new JLabel("Phòng:");
        cboPhong = new JComboBox<>();
        lblDichVu = new JLabel("Dịch vụ:");
        cboDichVu = new JComboBox<>();
        lblNgaySuDung = new JLabel("Ngày dùng:");
        spnNgaySuDung = new JSpinner();
        lblSoLuong = new JLabel("Số lượng:");
        spnSoLuong = new JSpinner();
        lblDonGia = new JLabel("Đơn giá (đ):");
        spnDonGia = new JSpinner();
        btnThem = new JButton("Thêm");
        btnSua = new JButton("Sửa");
        btnXoa = new JButton("Xóa");
        btnLamMoi = new JButton("Làm mới");
        lblTimKiem = new JLabel("Tìm phòng/dịch vụ:");
        txtTimKiem = new JTextField();
        btnTim = new JButton("Tìm");
        tblSuDung = new JTable();
        scrSuDung = new JScrollPane(tblSuDung);

        pnlThongTin.setBorder(BorderFactory.createTitledBorder("Ghi nhận sử dụng dịch vụ"));
        pnlThongTin.setPreferredSize(new Dimension(850, 190));
        lblPhong.setBounds(20, 25, 90, 30);
        cboPhong.setBounds(112, 25, 260, 30);
        lblDichVu.setBounds(405, 25, 90, 30);
        cboDichVu.setBounds(500, 25, 260, 30);
        lblNgaySuDung.setBounds(20, 65, 90, 30);
        spnNgaySuDung.setBounds(112, 65, 260, 30);
        lblSoLuong.setBounds(405, 65, 90, 30);
        spnSoLuong.setBounds(500, 65, 260, 30);
        lblDonGia.setBounds(20, 105, 90, 30);
        spnDonGia.setBounds(112, 105, 260, 30);
        btnThem.setBounds(405, 105, 90, 30);
        btnSua.setBounds(501, 105, 90, 30);
        btnXoa.setBounds(597, 105, 90, 30);
        btnLamMoi.setBounds(693, 105, 90, 30);
        lblTimKiem.setBounds(20, 145, 130, 28);
        txtTimKiem.setBounds(155, 145, 300, 28);
        btnTim.setBounds(463, 145, 70, 28);

        pnlThongTin.add(lblPhong);
        pnlThongTin.add(cboPhong);
        pnlThongTin.add(lblDichVu);
        pnlThongTin.add(cboDichVu);
        pnlThongTin.add(lblNgaySuDung);
        pnlThongTin.add(spnNgaySuDung);
        pnlThongTin.add(lblSoLuong);
        pnlThongTin.add(spnSoLuong);
        pnlThongTin.add(lblDonGia);
        pnlThongTin.add(spnDonGia);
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
        add(scrSuDung, BorderLayout.CENTER);
    }//GEN-END:initComponents
    // </editor-fold>

    // Nạp các phòng hiện có vào danh sách chọn.
    private void napDanhSachPhong() {
        try {
            // Xóa các mục phòng trước khi nạp lại.
            cboPhong.removeAllItems();
            // Đọc từng bản ghi từ danh mục liên quan.
            for (Phong phong : phongDAO.layTatCa()) {
                // Thêm một mục vào danh sách chọn phòng.
                cboPhong.addItem(phong);
            }
        } catch (SQLException loi) {
            // Nhận lỗi từ DAO và đưa thông báo lên form.
            baoLoi(loi);
        }
    }

    // Nạp danh mục để người dùng chọn dịch vụ cho lượt sử dụng.
    private void napDanhSachDichVu() {
        try {
            // Xóa các mục dịch vụ trước khi nạp lại.
            cboDichVu.removeAllItems();
            // Đọc từng bản ghi từ danh mục liên quan.
            for (DichVu dichVu : dichVuDAO.layTatCa()) {
                // Thêm một mục vào danh sách chọn dịch vụ.
                cboDichVu.addItem(dichVu);
            }
            capNhatDonGia();
        } catch (SQLException loi) {
            // Nhận lỗi từ DAO và đưa thông báo lên form.
            baoLoi(loi);
        }
    }

    // Hiển thị giá đang áp dụng cho dịch vụ hoặc lượt đã chọn.
    private void capNhatDonGia() {
        // Đọc dịch vụ đang chọn trong combo box.
        DichVu dichVu = (DichVu) cboDichVu.getSelectedItem();
        // Xử lý trường hợp chưa có dịch vụ.
        if (dichVu == null) {
            // Hiển thị đơn giá trên form.
            spnDonGia.setValue(0.0);
        } else if (maSuDungDangChon > 0 && dichVu.getMaDichVu() == maDichVuBanDau) {
            // Hiển thị đơn giá trên form.
            spnDonGia.setValue(donGiaBanDau.doubleValue());
        } else {
            // Hiển thị đơn giá trên form.
            spnDonGia.setValue(dichVu.getDonGia().doubleValue());
        }
    }

    // Tìm dữ liệu theo ô Tìm kiếm và thay các dòng đang hiển thị.
    private void napBang() {
        try {
            // Lấy từ khóa từ ô nhập và tìm trong cơ sở dữ liệu.
            danhSachSuDung = suDungDichVuDAO.timKiem(txtTimKiem.getText().trim());
            // Xóa các dòng đang hiển thị trước khi nạp kết quả mới.
            modelBang.setRowCount(0);
            // Duyệt từng bản ghi trong danh sách.
            for (SuDungDichVu suDung : danhSachSuDung) {
                BigDecimal thanhTien = suDung.getSoLuong().multiply(suDung.getDonGiaApDung());
                // Đưa các giá trị lên bảng theo thứ tự các cột.
                modelBang.addRow(new Object[] {suDung.getMaSuDung(), suDung.getTenPhong(),
                    suDung.getTenDichVu() + " (" + suDung.getDonViTinh() + ")",
                    suDung.getNgaySuDung(), suDung.getSoLuong(),
                    suDung.getDonGiaApDung(), thanhTien});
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
        int dong = tblSuDung.getSelectedRow();
        // Bỏ qua khi chưa có dòng hợp lệ được chọn.
        if (dong < 0 || dong >= danhSachSuDung.size()) {
            return;
        }
        // Lấy bản ghi Java tương ứng với vị trí dòng trên bảng.
        SuDungDichVu suDung = danhSachSuDung.get(dong);
        maSuDungDangChon = suDung.getMaSuDung();
        // Giữ mã dịch vụ của lượt đã lưu để dùng lại khi lưu hoặc xóa.
        maDichVuBanDau = suDung.getMaDichVu();
        donGiaBanDau = suDung.getDonGiaApDung();
        donViTinhBanDau = suDung.getDonViTinh();
        // Duyệt các mục trong danh sách chọn.
        for (int i = 0; i < cboPhong.getItemCount(); i++) {
            // So sánh khóa để chọn đúng mục tương ứng.
            if (cboPhong.getItemAt(i).getTenPhong() == suDung.getTenPhong()) {
                cboPhong.setSelectedIndex(i);
                break;
            }
        }
        // Duyệt các mục trong danh sách chọn.
        for (int i = 0; i < cboDichVu.getItemCount(); i++) {
            if (cboDichVu.getItemAt(i).getMaDichVu() == maDichVuBanDau) {
                cboDichVu.setSelectedIndex(i);
                break;
            }
        }
        // Hiển thị ngày sử dụng trên form.
        spnNgaySuDung.setValue(Date.from(suDung.getNgaySuDung()
                // Tạo thời điểm đầu ngày để đưa giá trị trở lại spinner.
                .atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()));
        // Hiển thị số lượng trên form.
        spnSoLuong.setValue(suDung.getSoLuong().doubleValue());
        // Hiển thị đơn giá trên form.
        spnDonGia.setValue(donGiaBanDau.doubleValue());
    }

    // Lưu lượt dùng và giữ đơn giá cũ khi sửa mà vẫn chọn cùng dịch vụ.
    private void luuDuLieu(boolean dangSua) {
        try {
            // Đọc phòng đang chọn trong combo box.
            Phong phong = (Phong) cboPhong.getSelectedItem();
            // Đọc dịch vụ đang chọn trong combo box.
            DichVu dichVu = (DichVu) cboDichVu.getSelectedItem();
            // Xử lý trường hợp chưa có phòng.
            if (phong == null || dichVu == null) {
                throw new IllegalArgumentException("Cần có phòng và dịch vụ trước.");
            }
            // Dịch vụ đã ngừng chỉ còn dùng để tra hoặc sửa lượt cũ của nó.
            if (!"Đang phục vụ".equals(dichVu.getTrangThai())
                    && (!dangSua || dichVu.getMaDichVu() != maDichVuBanDau)) {
                throw new IllegalArgumentException("Không thể ghi lượt mới cho dịch vụ đã ngừng phục vụ.");
            }
            // Sửa cần có khóa của dòng đã chọn trước đó.
            if (dangSua && maSuDungDangChon <= 0) {
                throw new IllegalArgumentException("Chọn lượt sử dụng cần sửa.");
            }

            // Chuyển ngày của spinner về múi giờ máy để lấy đúng ngày.
            LocalDate ngay = ((Date) spnNgaySuDung.getValue()).toInstant()
                    .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
            BigDecimal soLuong = BigDecimal.valueOf(
                    ((Number) spnSoLuong.getValue()).doubleValue());
            BigDecimal donGia = dangSua && dichVu.getMaDichVu() == maDichVuBanDau
                    ? donGiaBanDau : dichVu.getDonGia();
            String donViTinh = dangSua && dichVu.getMaDichVu() == maDichVuBanDau
                    ? donViTinhBanDau : dichVu.getDonViTinh();

            // Tạo đối tượng sẽ nhận các giá trị từ ô nhập.
            SuDungDichVu suDung = new SuDungDichVu();
            // Gán mã lượt sử dụng vào đối tượng trước khi lưu.
            suDung.setMaSuDung(maSuDungDangChon);
            // Gán số phòng vào đối tượng trước khi lưu.
            suDung.setTenPhong(phong.getTenPhong());
            // Gán mã dịch vụ vào đối tượng trước khi lưu.
            suDung.setMaDichVu(dichVu.getMaDichVu());
            // Gán ngày sử dụng vào đối tượng trước khi lưu.
            suDung.setNgaySuDung(ngay);
            // Gán số lượng vào đối tượng trước khi lưu.
            suDung.setSoLuong(soLuong);
            // Gán đơn giá đã áp dụng vào đối tượng trước khi lưu.
            suDung.setDonGiaApDung(donGia);
            // Gán đơn vị tính vào đối tượng trước khi lưu.
            suDung.setDonViTinh(donViTinh);
            // Nhánh sửa dùng khóa cũ để cập nhật đúng bản ghi.
            if (dangSua) {
                // Gọi DAO để ghi thay đổi vào dòng đã chọn.
                suDungDichVuDAO.sua(suDung);
            } else {
                // Gọi DAO để thêm bản ghi mới.
                suDungDichVuDAO.them(suDung);
            }
            // Nạp lại bảng để hiển thị kết quả mới nhất.
            napBang();
            // Hiện thông báo kết quả hoặc lỗi cho người dùng.
            JOptionPane.showMessageDialog(this, "Đã lưu lượt sử dụng dịch vụ.");
        } catch (Exception loi) {
            // Đưa lỗi xử lý về thông báo của màn hình.
            baoLoi(loi);
        }
    }

    // Xác nhận xóa bản ghi đang chọn và nạp lại bảng.
    private void xoaDong() {
        // Lấy vị trí của dòng đang chọn. Giá trị -1 nghĩa là chưa chọn.
        int dong = tblSuDung.getSelectedRow();
        // Bỏ qua khi chưa có dòng hợp lệ được chọn.
        if (dong < 0) {
            return;
        }
        // Hiện câu hỏi xác nhận trước khi xóa.
        int luaChon = JOptionPane.showConfirmDialog(this,
                "Xóa lượt sử dụng dịch vụ đã chọn?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        // Chỉ xóa dữ liệu khi người dùng đã xác nhận.
        if (luaChon != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            // Gọi DAO để xóa đúng dòng theo khóa.
            suDungDichVuDAO.xoa(danhSachSuDung.get(dong).getMaSuDung());
            // Nạp lại bảng để hiển thị kết quả mới nhất.
            napBang();
        } catch (SQLException loi) {
            // Nhận lỗi từ DAO và đưa thông báo lên form.
            baoLoi(loi);
        }
    }

    // Đặt lại vùng nhập liệu để có thể thêm một bản ghi mới.
    private void lamMoiForm() {
        // Bỏ chọn dòng hiện tại khi làm mới form.
        tblSuDung.clearSelection();
        maSuDungDangChon = 0;
        // Giữ mã dịch vụ của lượt đã lưu để dùng lại khi lưu hoặc xóa.
        maDichVuBanDau = 0;
        donGiaBanDau = BigDecimal.ZERO;
        donViTinhBanDau = null;
        // Danh sách có dữ liệu thì có thể chọn lại mục đầu.
        if (cboPhong.getItemCount() > 0) {
            // Chọn mục đầu tiên cho phòng.
            cboPhong.setSelectedIndex(0);
        }
        // Danh sách có dữ liệu thì có thể chọn lại mục đầu.
        if (cboDichVu.getItemCount() > 0) {
            // Chọn mục đầu tiên cho dịch vụ.
            cboDichVu.setSelectedIndex(0);
        }
        // Hiển thị ngày sử dụng trên form.
        spnNgaySuDung.setValue(new Date());
        // Hiển thị số lượng trên form.
        spnSoLuong.setValue(1.0);
        capNhatDonGia();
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
            thongDiep = "Phòng hoặc dịch vụ không hợp lệ; kiểm tra dữ liệu liên kết.";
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
    private JComboBox<DichVu> cboDichVu;
    private JComboBox<Phong> cboPhong;
    private JLabel lblDichVu;
    private JLabel lblDonGia;
    private JLabel lblNgaySuDung;
    private JLabel lblPhong;
    private JLabel lblSoLuong;
    private JLabel lblTimKiem;
    private DefaultTableModel modelBang;
    private JPanel pnlThongTin;
    private JScrollPane scrSuDung;
    private JSpinner spnDonGia;
    private JSpinner spnNgaySuDung;
    private JSpinner spnSoLuong;
    private JTable tblSuDung;
    private JTextField txtTimKiem;
    // End of variables declaration//GEN-END:variables
}
