package app.ui;
// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.dao.*;
import app.model.*;
// Dùng các lớp thư viện chuẩn của Java.
import java.awt.*;
import java.math.*;
import java.sql.SQLException;
import java.time.*;
import java.util.*;
// Dùng các thành phần Swing để tạo giao diện.
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
// Form kế thừa JPanel để hiển thị và thao tác với dữ liệu hóa đơn.
public class HoaDonForm extends JPanel {
    // Đối tượng DAO để làm việc với dữ liệu hóa đơn.
    private final HoaDonDAO hoaDonDAO=new HoaDonDAO();
    // Đối tượng DAO để làm việc với dữ liệu phòng.
    private final PhongDAO phongDAO=new PhongDAO();
    // Đối tượng DAO để làm việc với dữ liệu chỉ số điện nước.
    private final ChiSoDienNuocDAO chiSoDienNuocDAO = new ChiSoDienNuocDAO();
    // Giữ các bản ghi theo thứ tự đang hiển thị trong bảng.
    private java.util.List<HoaDon> danhSachHoaDon=new ArrayList<>();
    // Giữ kỳ tháng trước khi sửa để tiếp tục nhận diện hoặc đọc lại bản ghi đã lưu.
    private LocalDate kyGhiBanDau;
    // Giữ số phòng trước khi sửa để tiếp tục nhận diện hoặc đọc lại bản ghi đã lưu.
    private int soPhongBanDau;
    // Mô hình giữ tên cột và các dòng của JTable.
    private DefaultTableModel modelBang;
    // Đánh dấu lúc điền dòng đã chọn để tránh tính xem trước nhiều lần.
    private boolean dangChonDong;


    // Hàm khởi tạo giao diện, gắn sự kiện và nạp dữ liệu ban đầu.
    public HoaDonForm() {
        // Tạo các thành phần giao diện từ mã NetBeans sinh.
        initComponents();
        // Đặt giá trị đầu, giới hạn và bước tăng cho tiền phòng.
        spnTienPhong.setModel(new SpinnerNumberModel(0.0, 0.0, 1_000_000_000.0, 1.0));
        // Đặt giá trị đầu, giới hạn và bước tăng cho tiền điện.
        spnTienDien.setModel(new SpinnerNumberModel(0.0, 0.0, 1_000_000_000.0, 1.0));
        // Đặt giá trị đầu, giới hạn và bước tăng cho tiền nước.
        spnTienNuoc.setModel(new SpinnerNumberModel(0.0, 0.0, 1_000_000_000.0, 1.0));
        // Đặt giá trị đầu, giới hạn và bước tăng cho tiền dịch vụ.
        spnTienDichVu.setModel(new SpinnerNumberModel(0.0, 0.0, 1_000_000_000.0, 1.0));
        // Khóa ô tiền điện vì giá trị được chương trình điền hoặc tính.
        spnTienDien.setEnabled(false);
        // Khóa ô tiền nước vì giá trị được chương trình điền hoặc tính.
        spnTienNuoc.setEnabled(false);
        // Khóa ô tiền dịch vụ vì giá trị được chương trình điền hoặc tính.
        spnTienDichVu.setEnabled(false);
        spnTienDichVu.setToolTipText("Tự cộng từ các lượt sử dụng dịch vụ trong phòng và tháng đã chọn.");
        // Khai báo tên cột và mô hình dữ liệu của bảng.
        modelBang=taoBang("Kỳ ghi","Phòng","Tiền phòng","Điện","Nước","Dịch vụ","Tổng tiền","Trạng thái");
        // Dùng model làm nguồn dữ liệu hiển thị của JTable.
        tblHoaDon.setModel(modelBang);
        // Đưa đủ tháng 1 đến 12 vào danh sách chọn.
        for(int i=1;i<=12;i++)cboThang.addItem(i);
        // Nạp khoảng năm quanh năm hiện tại để chọn kỳ.
        for(int i=LocalDate.now().getYear()-3;i<=LocalDate.now().getYear()+3;i++)cboNam.addItem(i);
        // Lắng nghe khi người dùng đổi dòng đang chọn trong bảng.
        tblHoaDon.getSelectionModel().addListSelectionListener(suKien-> {
            // Chỉ đọc dòng sau khi thao tác chọn đã ổn định.
            if(!suKien.getValueIsAdjusting())chonDong();
        });
        // Bấm Thêm để lưu một bản ghi mới.
        btnThem.addActionListener(suKien->luuDuLieu(false));
        // Bấm Sửa để lưu các thay đổi trên dòng đang chọn.
        btnSua.addActionListener(suKien->luuDuLieu(true));
        // Bấm Xóa để bắt đầu xác nhận và xóa dòng đã chọn.
        btnXoa.addActionListener(suKien->xoaDong());
        // Bấm Làm mới để tải lại danh sách và đặt lại form.
        btnLamMoi.addActionListener(suKien-> {
            // Làm trống ô từ khóa tìm kiếm.
            txtTimKiem.setText("");napDanhSachPhong();napBang();
        });
        // Bấm Tìm để chạy lại truy vấn với từ khóa đang nhập.
        btnTim.addActionListener(suKien->napBang());
        // Nhấn Enter trong ô tìm kiếm cũng nạp lại bảng.
        txtTimKiem.addActionListener(suKien->napBang());
        // Ở chế độ Design, dựng giao diện mà không cần truy vấn database.
        if (java.beans.Beans.isDesignTime()) {
            return;
        }
        napDanhSachPhong();
        // Nạp lại bảng để hiển thị kết quả mới nhất.
        napBang();
        // Khi đổi phòng, cập nhật dữ liệu gợi ý theo phòng đã chọn.
        cboPhong.addActionListener(suKien -> capNhatTienTuDong());
        // Khi đổi tháng, tính lại phần tiền xem trước.
        cboThang.addActionListener(suKien -> capNhatTienTuDong());
        // Khi đổi năm, tính lại phần tiền xem trước.
        cboNam.addActionListener(suKien -> capNhatTienTuDong());
    }

    @SuppressWarnings("unchecked")
    // NetBeans tạo giao diện ở đây theo thiết kế của tệp .form. Chỉnh bằng tab Design.
    // new tạo thành phần, add gắn vào vùng chứa và setBounds đặt vị trí, kích thước.
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlThongTin = new javax.swing.JPanel();
        lblThang = new javax.swing.JLabel();
        cboThang = new javax.swing.JComboBox();
        lblNam = new javax.swing.JLabel();
        cboNam = new javax.swing.JComboBox();
        lblPhong = new javax.swing.JLabel();
        cboPhong = new javax.swing.JComboBox();
        lblTienPhong = new javax.swing.JLabel();
        spnTienPhong = new javax.swing.JSpinner();
        lblTienDien = new javax.swing.JLabel();
        spnTienDien = new javax.swing.JSpinner();
        lblTienNuoc = new javax.swing.JLabel();
        spnTienNuoc = new javax.swing.JSpinner();
        lblTienDichVu = new javax.swing.JLabel();
        spnTienDichVu = new javax.swing.JSpinner();
        lblTrangThai = new javax.swing.JLabel();
        cboTrangThai = new javax.swing.JComboBox(new String[] {"Chưa thanh toán", "Đã thanh toán"});
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTimKiem = new javax.swing.JLabel();
        txtTimKiem = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        scrHoaDon = new javax.swing.JScrollPane();
        tblHoaDon = new javax.swing.JTable();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setLayout(new java.awt.BorderLayout(8, 8));

        pnlThongTin.setPreferredSize(new java.awt.Dimension(850, 215));
        pnlThongTin.setLayout(null);

        lblThang.setText("Tháng:");
        pnlThongTin.add(lblThang);
        lblThang.setBounds(20, 25, 90, 30);
        pnlThongTin.add(cboThang);
        cboThang.setBounds(112, 25, 260, 30);

        lblNam.setText("Năm:");
        pnlThongTin.add(lblNam);
        lblNam.setBounds(405, 25, 90, 30);
        pnlThongTin.add(cboNam);
        cboNam.setBounds(500, 25, 260, 30);

        lblPhong.setText("Phòng:");
        pnlThongTin.add(lblPhong);
        lblPhong.setBounds(20, 62, 90, 30);
        pnlThongTin.add(cboPhong);
        cboPhong.setBounds(112, 62, 260, 30);

        lblTienPhong.setText("Tiền phòng (đ):");
        pnlThongTin.add(lblTienPhong);
        lblTienPhong.setBounds(405, 62, 90, 30);
        pnlThongTin.add(spnTienPhong);
        spnTienPhong.setBounds(500, 62, 260, 30);

        lblTienDien.setText("Tiền điện (đ):");
        pnlThongTin.add(lblTienDien);
        lblTienDien.setBounds(20, 99, 90, 30);
        pnlThongTin.add(spnTienDien);
        spnTienDien.setBounds(112, 99, 260, 30);

        lblTienNuoc.setText("Tiền nước (đ):");
        pnlThongTin.add(lblTienNuoc);
        lblTienNuoc.setBounds(405, 99, 90, 30);
        pnlThongTin.add(spnTienNuoc);
        spnTienNuoc.setBounds(500, 99, 260, 30);

        lblTienDichVu.setText("Dịch vụ (đ):");
        pnlThongTin.add(lblTienDichVu);
        lblTienDichVu.setBounds(20, 136, 90, 30);
        pnlThongTin.add(spnTienDichVu);
        spnTienDichVu.setBounds(112, 136, 260, 30);

        lblTrangThai.setText("Trạng thái:");
        pnlThongTin.add(lblTrangThai);
        lblTrangThai.setBounds(405, 136, 90, 30);
        pnlThongTin.add(cboTrangThai);
        cboTrangThai.setBounds(500, 136, 260, 30);

        btnThem.setText("Thêm");
        pnlThongTin.add(btnThem);
        btnThem.setBounds(20, 174, 82, 28);

        btnSua.setText("Sửa");
        pnlThongTin.add(btnSua);
        btnSua.setBounds(108, 174, 82, 28);

        btnXoa.setText("Xóa");
        pnlThongTin.add(btnXoa);
        btnXoa.setBounds(196, 174, 82, 28);

        btnLamMoi.setText("Tải lại");
        pnlThongTin.add(btnLamMoi);
        btnLamMoi.setBounds(284, 174, 92, 28);

        lblTimKiem.setText("Tìm kỳ/phòng:");
        pnlThongTin.add(lblTimKiem);
        lblTimKiem.setBounds(405, 174, 95, 28);
        pnlThongTin.add(txtTimKiem);
        txtTimKiem.setBounds(502, 174, 200, 28);

        btnTim.setText("Tìm");
        pnlThongTin.add(btnTim);
        btnTim.setBounds(710, 174, 60, 28);

        add(pnlThongTin, java.awt.BorderLayout.NORTH);

        scrHoaDon.setViewportView(tblHoaDon);

        add(scrHoaDon, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Chuyển số trong spinner sang BigDecimal để dùng cho tiền.
    private BigDecimal tienTu(JSpinner oTien) {
        // Đổi số của spinner sang BigDecimal trước khi chuyển xuống DAO.
        return BigDecimal.valueOf(((Number)oTien.getValue()).doubleValue());
    }
    // Nạp các phòng hiện có vào danh sách chọn.
    private void napDanhSachPhong() {
        try {
            // Xóa các mục phòng trước khi nạp lại.
            cboPhong.removeAllItems();
            // Đọc từng bản ghi từ danh mục liên quan.
            for(Phong phongDuocChon:phongDAO.layTatCa())cboPhong.addItem(phongDuocChon);
        }
        catch(SQLException loi) {
            // Nhận lỗi từ DAO và đưa thông báo lên form.
            baoLoi(loi);
        }
    }
    // Cho xem trước tiền điện, nước và dịch vụ của phòng trong kỳ đã chọn.
    private void capNhatTienTuDong() {
        // Bỏ qua tính xem trước trong lúc điền dữ liệu của dòng đã chọn.
        if (dangChonDong) {
            return;
        }
        // Đọc phòng đang chọn trong combo box.
        Phong phong = (Phong) cboPhong.getSelectedItem();
        // Đọc tháng đang chọn trong combo box.
        Integer thang = (Integer) cboThang.getSelectedItem();
        // Đọc năm đang chọn trong combo box.
        Integer nam = (Integer) cboNam.getSelectedItem();
        // Cần chọn đủ phòng, tháng và năm mới tính được tiền.
        if (phong == null || thang == null || nam == null) {
            return;
        }
        try {
            // Biểu diễn kỳ hóa đơn bằng ngày đầu tháng đã chọn.
            LocalDate kyGhi = LocalDate.of(nam, thang, 1);
            // Lấy bản chốt của đúng phòng và kỳ.
            ChiSoDienNuoc chiSo = chiSoDienNuocDAO.layTheoKy(phong.getTenPhong(), kyGhi);
            // Hiển thị tiền điện trên form.
            spnTienDien.setValue(chiSo == null ? 0.0 : chiSo.getTienDien().doubleValue());
            // Hiển thị tiền nước trên form.
            spnTienNuoc.setValue(chiSo == null ? 0.0 : chiSo.getTienNuoc().doubleValue());
            // Tạo chú thích cho biết kỳ này đã có chỉ số hay chưa.
            String ghiChu = chiSo == null ? "Chưa có chỉ số điện nước của phòng trong kỳ này."
                    : "Tự lấy từ chỉ số của phòng và tháng đã chọn.";
            // Hiện chú thích khi rê chuột lên ô tiền.
            spnTienDien.setToolTipText(ghiChu);
            // Hiện chú thích khi rê chuột lên ô tiền.
            spnTienNuoc.setToolTipText(ghiChu);
            // Cộng tiền dịch vụ đã ghi trong đúng phòng và kỳ.
            BigDecimal tienDichVu = hoaDonDAO.tinhTienDichVu(phong.getTenPhong(), kyGhi);
            // Hiển thị tiền dịch vụ trên form.
            spnTienDichVu.setValue(tienDichVu.doubleValue());
        } catch (SQLException loi) {
            // Nhận lỗi từ DAO và đưa thông báo lên form.
            baoLoi(loi);
        }
    }
    // Tìm dữ liệu theo ô Tìm kiếm và thay các dòng đang hiển thị.
    private void napBang() {
        try {
            // Lấy từ khóa từ ô nhập và tìm trong cơ sở dữ liệu.
            danhSachHoaDon=hoaDonDAO.timKiem(txtTimKiem.getText().trim());
            // Xóa các dòng đang hiển thị trước khi nạp kết quả mới.
            modelBang.setRowCount(0);
            // Duyệt từng bản ghi trong danh sách.
            for(HoaDon hoaDonDuocChon:danhSachHoaDon) {
                // Tính tổng từ tiền phòng, điện, nước và dịch vụ.
                BigDecimal tongTien=hoaDonDuocChon.getTienPhong().add(hoaDonDuocChon.getTienDien()).add(hoaDonDuocChon.getTienNuoc()).add(hoaDonDuocChon.getTienDichVu());
                // Đưa các giá trị lên bảng theo thứ tự các cột.
                modelBang.addRow(new Object[] {
                    hoaDonDuocChon.getKyGhi(),hoaDonDuocChon.getTenPhong(),hoaDonDuocChon.getTienPhong(),hoaDonDuocChon.getTienDien(),hoaDonDuocChon.getTienNuoc(),hoaDonDuocChon.getTienDichVu(),tongTien,hoaDonDuocChon.getTrangThai()
                });
            }
            // Đặt lại ô nhập và bỏ trạng thái chọn dòng.
            lamMoiForm();
        }
        catch(SQLException loi) {
            // Nhận lỗi từ DAO và đưa thông báo lên form.
            baoLoi(loi);
        }
    }
    // Lấy bản ghi của dòng được chọn và điền ngược lên các ô nhập.
    private void chonDong() {
        // Lấy vị trí của dòng đang chọn. Giá trị -1 nghĩa là chưa chọn.
        int dongDuocChon=tblHoaDon.getSelectedRow();
        // Bỏ qua khi chưa có dòng hợp lệ được chọn.
        if(dongDuocChon<0||dongDuocChon>=danhSachHoaDon.size())return;
        // Lấy bản ghi Java tương ứng với vị trí dòng trên bảng.
        HoaDon hoaDonDuocChon=danhSachHoaDon.get(dongDuocChon);
        // Giữ kỳ tháng trước khi sửa để dùng lại khi lưu hoặc xóa.
        kyGhiBanDau=hoaDonDuocChon.getKyGhi();
        // Giữ số phòng trước khi sửa để dùng lại khi lưu hoặc xóa.
        soPhongBanDau=hoaDonDuocChon.getTenPhong();
        // Tạm dừng cập nhật xem trước khi thay nhiều ô cùng lúc.
        dangChonDong = true;
        try {
            // Hiển thị tháng trên form.
            cboThang.setSelectedItem(kyGhiBanDau.getMonthValue());
            boolean coNam = false;
            // Duyệt các mục trong danh sách chọn.
            for (int i = 0; i < cboNam.getItemCount(); i++) {
                if (cboNam.getItemAt(i).equals(kyGhiBanDau.getYear())) {
                    coNam = true;
                    break;
                }
            }
            // Thêm năm của hóa đơn cũ nếu nó nằm ngoài danh sách mặc định.
            if (!coNam) {
                // Thêm một mục vào danh sách chọn năm.
                cboNam.addItem(kyGhiBanDau.getYear());
            }
            // Hiển thị năm trên form.
            cboNam.setSelectedItem(kyGhiBanDau.getYear());
            // Duyệt các mục trong danh sách chọn.
            for (int i = 0; i < cboPhong.getItemCount(); i++) {
                // So sánh khóa để chọn đúng mục tương ứng.
                if (((Phong) cboPhong.getItemAt(i)).getTenPhong() == soPhongBanDau) {
                    cboPhong.setSelectedIndex(i);
                    break;
                }
            }
        } finally {
            // Cho phép tính lại khi người dùng đổi ô lần sau.
            dangChonDong = false;
        }
        // Hiển thị tiền phòng trên form.
        spnTienPhong.setValue(hoaDonDuocChon.getTienPhong().doubleValue());
        // Hiển thị tiền điện trên form.
        spnTienDien.setValue(hoaDonDuocChon.getTienDien().doubleValue());
        // Hiển thị tiền nước trên form.
        spnTienNuoc.setValue(hoaDonDuocChon.getTienNuoc().doubleValue());
        // Hiển thị tiền dịch vụ trên form.
        spnTienDichVu.setValue(hoaDonDuocChon.getTienDichVu().doubleValue());
        spnTienDien.setToolTipText("Tiền điện đã lưu trên hóa đơn.");
        spnTienNuoc.setToolTipText("Tiền nước đã lưu trên hóa đơn.");
        // Hiển thị trạng thái trên form.
        cboTrangThai.setSelectedItem(hoaDonDuocChon.getTrangThai());
    }
    // Đọc phòng, kỳ, tiền phòng và trạng thái rồi để DAO tính các khoản tự động.
    private void luuDuLieu(boolean dangSua) {
        try {
            // Đọc phòng đang chọn trong combo box.
            Phong phongDuocChon=(Phong)cboPhong.getSelectedItem();
            // Xử lý trường hợp chưa có phòng.
            if(phongDuocChon==null)throw new IllegalArgumentException("Cần có ít nhất một phòng.");
            // Tạo đối tượng sẽ nhận các giá trị từ ô nhập.
            HoaDon hoaDonDuocChon=new HoaDon();
            // Biểu diễn kỳ hóa đơn bằng ngày đầu tháng đã chọn.
            hoaDonDuocChon.setKyGhi(LocalDate.of((Integer)cboNam.getSelectedItem(),(Integer)cboThang.getSelectedItem(),1));
            // Gán số phòng vào đối tượng trước khi lưu.
            hoaDonDuocChon.setTenPhong(phongDuocChon.getTenPhong());
            // Gán tiền phòng vào đối tượng trước khi lưu.
            hoaDonDuocChon.setTienPhong(tienTu(spnTienPhong));
            // Gán trạng thái vào đối tượng trước khi lưu.
            hoaDonDuocChon.setTrangThai((String)cboTrangThai.getSelectedItem());
            boolean daLuu;
            // Nhánh sửa dùng khóa cũ để cập nhật đúng bản ghi.
            if(dangSua) {
                // Kiểm tra dữ liệu cần thiết có tồn tại trước khi dùng.
                if(kyGhiBanDau==null)throw new IllegalArgumentException("Chọn hóa đơn cần sửa.");
                // Gọi DAO để ghi thay đổi vào dòng đã chọn.
                daLuu = hoaDonDAO.sua(hoaDonDuocChon, kyGhiBanDau, soPhongBanDau);
            } else {
                // Gọi DAO để thêm bản ghi mới.
                daLuu = hoaDonDAO.them(hoaDonDuocChon);
            }
            // Báo lỗi nếu thao tác ghi không tác động dòng nào.
            if (!daLuu) {
                throw new SQLException("Không tìm thấy hóa đơn cần lưu. Hãy làm mới danh sách.");
            }
            // Nạp lại bảng để hiển thị kết quả mới nhất.
            napBang();
            // Hiện thông báo kết quả hoặc lỗi cho người dùng.
            JOptionPane.showMessageDialog(this, "Đã lưu dữ liệu.");
        }
        catch(Exception loi) {
            // Đưa lỗi xử lý về thông báo của màn hình.
            baoLoi(loi);
        }
    }
    // Xác nhận xóa bản ghi đang chọn và nạp lại bảng.
    private void xoaDong() {
        // Lấy vị trí của dòng đang chọn. Giá trị -1 nghĩa là chưa chọn.
        int dongDuocChon=tblHoaDon.getSelectedRow();
        // Bỏ qua khi chưa có dòng hợp lệ được chọn.
        if(dongDuocChon<0)return;
        // Chỉ xóa dữ liệu khi người dùng đã xác nhận.
        if(!xacNhanXoa("hóa đơn"))return;
        // Lấy bản ghi Java tương ứng với vị trí dòng trên bảng.
        HoaDon hoaDonDuocChon=danhSachHoaDon.get(dongDuocChon);
        try {
            // Gọi DAO để xóa đúng dòng theo khóa.
            hoaDonDAO.xoa(hoaDonDuocChon.getKyGhi(),hoaDonDuocChon.getTenPhong());
            // Nạp lại bảng để hiển thị kết quả mới nhất.
            napBang();
        }
        catch(SQLException loi) {
            // Nhận lỗi từ DAO và đưa thông báo lên form.
            baoLoi(loi);
        }
    }
    // Đặt lại vùng nhập liệu để có thể thêm một bản ghi mới.
    private void lamMoiForm() {
        // Bỏ chọn dòng hiện tại khi làm mới form.
        tblHoaDon.clearSelection();
        // Giữ kỳ tháng trước khi sửa để dùng lại khi lưu hoặc xóa.
        kyGhiBanDau=null;
        // Giữ số phòng trước khi sửa để dùng lại khi lưu hoặc xóa.
        soPhongBanDau=0;
        // Hiển thị tiền phòng trên form.
        spnTienPhong.setValue(0.0);
        // Hiển thị tiền điện trên form.
        spnTienDien.setValue(0.0);
        // Hiển thị tiền nước trên form.
        spnTienNuoc.setValue(0.0);
        // Hiển thị tiền dịch vụ trên form.
        spnTienDichVu.setValue(0.0);
        // Chọn mục đầu tiên cho trạng thái.
        cboTrangThai.setSelectedIndex(0);
        // Tạm dừng cập nhật xem trước khi thay nhiều ô cùng lúc.
        dangChonDong = true;
        try {
            // Đặt tháng về ngày hoặc kỳ hiện tại.
            cboThang.setSelectedItem(LocalDate.now().getMonthValue());
            // Đặt năm về ngày hoặc kỳ hiện tại.
            cboNam.setSelectedItem(LocalDate.now().getYear());
        } finally {
            // Cho phép tính lại khi người dùng đổi ô lần sau.
            dangChonDong = false;
        }
        capNhatTienTuDong();
    }

    // Các biến dưới đây là thành phần được tạo trong initComponents.
    // lbl là nhãn, txt là ô nhập, cbo là danh sách chọn, spn là ô số hoặc ngày.
    // btn là nút, pnl là panel, tbl là bảng và scr là vùng cuộn.
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTim;
    private javax.swing.JButton btnXoa;
    private javax.swing.JComboBox cboNam;
    private javax.swing.JComboBox cboPhong;
    private javax.swing.JComboBox cboThang;
    private javax.swing.JComboBox cboTrangThai;
    private javax.swing.JLabel lblNam;
    private javax.swing.JLabel lblPhong;
    private javax.swing.JLabel lblThang;
    private javax.swing.JLabel lblTienDichVu;
    private javax.swing.JLabel lblTienDien;
    private javax.swing.JLabel lblTienNuoc;
    private javax.swing.JLabel lblTienPhong;
    private javax.swing.JLabel lblTimKiem;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JPanel pnlThongTin;
    private javax.swing.JScrollPane scrHoaDon;
    private javax.swing.JSpinner spnTienDichVu;
    private javax.swing.JSpinner spnTienDien;
    private javax.swing.JSpinner spnTienNuoc;
    private javax.swing.JSpinner spnTienPhong;
    private javax.swing.JTable tblHoaDon;
    private javax.swing.JTextField txtTimKiem;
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





