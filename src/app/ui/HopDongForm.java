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
// Form kế thừa JPanel để hiển thị và thao tác với dữ liệu hợp đồng.
public class HopDongForm extends JPanel {
    // Đối tượng DAO để làm việc với dữ liệu hợp đồng.
    private final HopDongDAO hopDongDAO=new HopDongDAO();
    // Đối tượng DAO để làm việc với dữ liệu phòng.
    private final PhongDAO phongDAO=new PhongDAO();
    // Đối tượng DAO để làm việc với dữ liệu người thuê.
    private final NguoiThueDAO nguoiThueDAO=new NguoiThueDAO();
    // Giữ các bản ghi theo thứ tự đang hiển thị trong bảng.
    private java.util.List<HopDong> danhSachHopDong=new ArrayList<>();
    // Giữ danh sách người thuê để tra họ tên từ CCCD.
    private java.util.List<NguoiThue> danhSachNguoiThue=new ArrayList<>();
    private int soPhongCu;
    // Giữ CCCD trước khi sửa để tiếp tục nhận diện hoặc đọc lại bản ghi đã lưu.
    private String cccdBanDau;
    // Giữ ngày bắt đầu trước khi sửa để tiếp tục nhận diện hoặc đọc lại bản ghi đã lưu.
    private LocalDate ngayBatDauCu;

    // Hàm khởi tạo giao diện, gắn sự kiện và nạp dữ liệu ban đầu.
    public HopDongForm() {
        // Tạo các thành phần giao diện từ mã NetBeans sinh.
        initComponents();
        // Dùng spinner kiểu ngày để chọn ngày bắt đầu.
        spnNgayBatDau.setModel(new javax.swing.SpinnerDateModel());
        // Đặt cách hiển thị ngày cho ô ngày bắt đầu.
        spnNgayBatDau.setEditor(new JSpinner.DateEditor(spnNgayBatDau, "yyyy-MM-dd"));
        // Dùng spinner kiểu ngày để chọn ngày kết thúc.
        spnNgayKetThuc.setModel(new javax.swing.SpinnerDateModel());
        // Đặt cách hiển thị ngày cho ô ngày kết thúc.
        spnNgayKetThuc.setEditor(new JSpinner.DateEditor(spnNgayKetThuc, "yyyy-MM-dd"));
        // Đặt giá trị đầu, giới hạn và bước tăng cho tiền đặt cọc.
        spnTienDatCoc.setModel(new SpinnerNumberModel(0.0, 0.0, 1_000_000_000.0, 1.0));
        // Đặt giá trị đầu, giới hạn và bước tăng cho giá thuê.
        spnGiaThue.setModel(new SpinnerNumberModel(0.0, 0.0, 1_000_000_000.0, 1.0));
        // Khai báo tên cột và mô hình dữ liệu của bảng.
        modelBang=taoBang("Phòng","CCCD","Ngày bắt đầu","Ngày kết thúc","Đặt cọc","Giá thuê","Trạng thái");
        // Dùng model làm nguồn dữ liệu hiển thị của JTable.
        tblHopDong.setModel(modelBang);
        // Khóa ô tên người thuê vì giá trị được chương trình điền hoặc tính.
        txtTenNguoiThue.setEditable(false);
        // Lắng nghe khi người dùng đổi dòng đang chọn trong bảng.
        tblHopDong.getSelectionModel().addListSelectionListener(suKien-> {
            // Chỉ đọc dòng sau khi thao tác chọn đã ổn định.
            if(!suKien.getValueIsAdjusting())chonDong();
        });
        // Khi đổi phòng, cập nhật dữ liệu gợi ý theo phòng đã chọn.
        cboPhong.addActionListener(suKien->capNhatGia());
        // Bấm Thêm để lưu một bản ghi mới.
        btnThem.addActionListener(suKien->luuDuLieu(false));
        // Bấm Sửa để lưu các thay đổi trên dòng đang chọn.
        btnSua.addActionListener(suKien->luuDuLieu(true));
        // Bấm Xóa để bắt đầu xác nhận và xóa dòng đã chọn.
        btnXoa.addActionListener(suKien->xoaDong());
        // Bấm Làm mới để tải lại danh sách và đặt lại form.
        btnLamMoi.addActionListener(suKien-> {
            // Làm trống ô từ khóa tìm kiếm.
            txtTimKiem.setText("");napDanhSachLienQuan();napBang();
        });
        // Bấm Tìm để chạy lại truy vấn với từ khóa đang nhập.
        btnTim.addActionListener(suKien->napBang());
        // Nhấn Enter trong ô tìm kiếm cũng nạp lại bảng.
        txtTimKiem.addActionListener(suKien->napBang());
        // Khi đổi CCCD, cập nhật ô tên người thuê.
        cboCCCD.addActionListener(suKien->capNhatTenNguoiThue());
        // Ở chế độ Design, dựng giao diện mà không cần truy vấn database.
        if (java.beans.Beans.isDesignTime()) {
            return;
        }
        napDanhSachLienQuan();
        // Nạp lại bảng để hiển thị kết quả mới nhất.
        napBang();
    }

    @SuppressWarnings("unchecked")
    // NetBeans tạo giao diện ở đây theo thiết kế của tệp .form. Chỉnh bằng tab Design.
    // new tạo thành phần, add gắn vào vùng chứa và setBounds đặt vị trí, kích thước.
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlThongTin=new JPanel(null);
        lblPhong=new JLabel("Phòng:"); lblCCCD=new JLabel("CCCD:");
        lblTenNguoiThue=new JLabel("Tên người thuê:");
        lblNgayBatDau=new JLabel("Ngày bắt đầu:"); lblNgayKetThuc=new JLabel("Ngày kết thúc:");
        lblTienDatCoc=new JLabel("Tiền đặt cọc (đ):"); lblGiaThue=new JLabel("Giá thuê chốt (đ):");
        lblTrangThai=new JLabel("Trạng thái:"); lblTimKiem=new JLabel("Tìm:");
        cboPhong=new JComboBox<>();
        cboCCCD=new JComboBox<>();
        txtTenNguoiThue=new JTextField();
        spnNgayBatDau=new JSpinner();
        spnNgayKetThuc=new JSpinner();
        spnTienDatCoc=new JSpinner();
        spnGiaThue=new JSpinner();
        txtTimKiem=new JTextField(12);
        cboTrangThai=new JComboBox<>(new String[] {"Có hiệu lực","Hết hiệu lực","Đã thanh lý"});
        btnThem=new JButton("Thêm");
        btnSua=new JButton("Sửa");
        btnXoa=new JButton("Xóa");
        btnLamMoi=new JButton("Tải lại");
        btnTim=new JButton("Tìm");
        tblHopDong=new JTable();
        scrHopDong=new JScrollPane(tblHopDong);
        pnlThongTin.setBorder(BorderFactory.createTitledBorder("Thông tin hợp đồng"));
        pnlThongTin.setPreferredSize(new Dimension(850, 215));
        lblPhong.setBounds(20, 25, 90, 30);
        cboPhong.setBounds(112, 25, 260, 30);
        pnlThongTin.add(lblPhong);
        pnlThongTin.add(cboPhong);
        lblCCCD.setBounds(405, 25, 90, 30);
        cboCCCD.setBounds(500, 25, 260, 30);
        pnlThongTin.add(lblCCCD);
        pnlThongTin.add(cboCCCD);
        lblTenNguoiThue.setBounds(20, 62, 90, 30);
        txtTenNguoiThue.setBounds(112, 62, 260, 30);
        pnlThongTin.add(lblTenNguoiThue);
        pnlThongTin.add(txtTenNguoiThue);
        lblNgayBatDau.setBounds(405, 62, 90, 30);
        spnNgayBatDau.setBounds(500, 62, 260, 30);
        pnlThongTin.add(lblNgayBatDau);
        pnlThongTin.add(spnNgayBatDau);
        lblNgayKetThuc.setBounds(20, 99, 90, 30);
        spnNgayKetThuc.setBounds(112, 99, 260, 30);
        pnlThongTin.add(lblNgayKetThuc);
        pnlThongTin.add(spnNgayKetThuc);
        lblTienDatCoc.setBounds(405, 99, 90, 30);
        spnTienDatCoc.setBounds(500, 99, 260, 30);
        pnlThongTin.add(lblTienDatCoc);
        pnlThongTin.add(spnTienDatCoc);
        lblGiaThue.setBounds(20, 136, 90, 30);
        spnGiaThue.setBounds(112, 136, 260, 30);
        pnlThongTin.add(lblGiaThue);
        pnlThongTin.add(spnGiaThue);
        lblTrangThai.setBounds(405, 136, 90, 30);
        cboTrangThai.setBounds(500, 136, 260, 30);
        pnlThongTin.add(lblTrangThai);
        pnlThongTin.add(cboTrangThai);
        btnThem.setBounds(20,174,82,28); btnSua.setBounds(108,174,82,28);
        btnXoa.setBounds(196,174,82,28); btnLamMoi.setBounds(284,174,92,28);
        lblTimKiem.setBounds(405,174,55,28);
        txtTimKiem.setBounds(463,174,240,28); btnTim.setBounds(710,174,60,28);
        pnlThongTin.add(btnThem); pnlThongTin.add(btnSua); pnlThongTin.add(btnXoa);
        pnlThongTin.add(btnLamMoi); pnlThongTin.add(lblTimKiem); pnlThongTin.add(txtTimKiem); pnlThongTin.add(btnTim);
        setLayout(new BorderLayout(8,8));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        add(pnlThongTin,BorderLayout.NORTH); add(scrHopDong,BorderLayout.CENTER);
    }//GEN-END:initComponents
    // Nạp danh sách phòng và CCCD để lập hợp đồng.
    private void napDanhSachLienQuan() {
        try {
            // Xóa các mục phòng trước khi nạp lại.
            cboPhong.removeAllItems();
            // Đọc từng bản ghi từ danh mục liên quan.
            for(Phong phongDuocChon:phongDAO.layTatCa())cboPhong.addItem(phongDuocChon);
            danhSachNguoiThue=nguoiThueDAO.layTatCa();
            // Xóa các mục số CCCD trước khi nạp lại.
            cboCCCD.removeAllItems();
            // Duyệt từng bản ghi trong danh sách.
            for(NguoiThue nguoiThue:danhSachNguoiThue)cboCCCD.addItem(nguoiThue.getCCCD());
            capNhatTenNguoiThue();
            capNhatGia();
        }
        catch(SQLException loi) {
            // Nhận lỗi từ DAO và đưa thông báo lên form.
            baoLoi(loi);
        }
    }
    // Đổi CCCD thì điền họ tên tương ứng vào ô chỉ đọc.
    private void capNhatTenNguoiThue() {
        // Đọc số CCCD đang chọn trong combo box.
        String cccd=(String)cboCCCD.getSelectedItem();
        // Làm trống ô tên người thuê.
        txtTenNguoiThue.setText("");
        // Duyệt từng bản ghi trong danh sách.
        for(NguoiThue nguoiThue:danhSachNguoiThue)if(nguoiThue.getCCCD().equals(cccd)) {
            // Hiển thị tên người thuê trên form.
            txtTenNguoiThue.setText(nguoiThue.getHoTen());
            break;
        }
    }
    // Gợi ý giá thuê từ phòng đang chọn khi tiền cọc vẫn bằng 0.
    private void capNhatGia() {
        // Đọc phòng đang chọn trong combo box.
        Phong phongDuocChon=(Phong)cboPhong.getSelectedItem();
        if(phongDuocChon!=null&&((Number)spnTienDatCoc.getValue()).doubleValue()==0)spnGiaThue.setValue(phongDuocChon.getGiaThue().doubleValue());
    }
    // Tìm dữ liệu theo ô Tìm kiếm và thay các dòng đang hiển thị.
    private void napBang() {
        try {
            // Lấy từ khóa từ ô nhập và tìm trong cơ sở dữ liệu.
            danhSachHopDong=hopDongDAO.timKiem(txtTimKiem.getText().trim());
            // Xóa các dòng đang hiển thị trước khi nạp kết quả mới.
            modelBang.setRowCount(0);
            // Thêm một hàng vào bảng cho mỗi bản ghi tìm được.
            for(HopDong hopDongDuocChon:danhSachHopDong)modelBang.addRow(new Object[] {
                hopDongDuocChon.getTenPhong(),hopDongDuocChon.getCCCD(),hopDongDuocChon.getNgayBatDau(),hopDongDuocChon.getNgayKetThuc(),hopDongDuocChon.getTienDatCoc(),hopDongDuocChon.getGiaThue(),hopDongDuocChon.getTrangThai()
            });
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
        int dongDuocChon=tblHopDong.getSelectedRow();
        // Bỏ qua khi chưa có dòng hợp lệ được chọn.
        if(dongDuocChon<0||dongDuocChon>=danhSachHopDong.size())return;
        // Lấy bản ghi Java tương ứng với vị trí dòng trên bảng.
        HopDong hopDongDuocChon=danhSachHopDong.get(dongDuocChon);
        // Giữ khóa hiện tại để dùng lại khi lưu hoặc xóa.
        soPhongCu=hopDongDuocChon.getTenPhong();
        // Giữ CCCD trước khi sửa để dùng lại khi lưu hoặc xóa.
        cccdBanDau=hopDongDuocChon.getCCCD();
        // Giữ ngày bắt đầu trước khi sửa để dùng lại khi lưu hoặc xóa.
        ngayBatDauCu=hopDongDuocChon.getNgayBatDau();
        chonPhong(soPhongCu);
        chonNguoi(cccdBanDau);
        ganNgay(spnNgayBatDau,hopDongDuocChon.getNgayBatDau());
        ganNgay(spnNgayKetThuc,hopDongDuocChon.getNgayKetThuc());
        // Hiển thị tiền đặt cọc trên form.
        spnTienDatCoc.setValue(hopDongDuocChon.getTienDatCoc().doubleValue());
        // Hiển thị giá thuê trên form.
        spnGiaThue.setValue(hopDongDuocChon.getGiaThue().doubleValue());
        // Hiển thị trạng thái trên form.
        cboTrangThai.setSelectedItem(hopDongDuocChon.getTrangThai());
    }
    // Tìm mục có số phòng đã lưu và chọn mục đó trên form.
    private void chonPhong(int id) {
        // Duyệt các mục trong danh sách chọn.
        for(int i=0;i<cboPhong.getItemCount();i++)if(cboPhong.getItemAt(i).getTenPhong()==id) {
            cboPhong.setSelectedIndex(i);
            break;
        }
    }
    // Tìm CCCD đã lưu và chọn đúng người thuê trên form.
    private void chonNguoi(String id) {
        // Duyệt các mục trong danh sách chọn.
        for(int i=0;i<cboCCCD.getItemCount();i++)if(cboCCCD.getItemAt(i).equals(id)) {
            cboCCCD.setSelectedIndex(i);
            break;
        }
    }
    // Kiểm tra phòng, người thuê và khoảng ngày trước khi lưu hợp đồng.
    private void luuDuLieu(boolean dangSua) {
        try {
            // Đọc phòng đang chọn trong combo box.
            Phong phongDuocChon=(Phong)cboPhong.getSelectedItem();
            // Đọc số CCCD đang chọn trong combo box.
            String cccd=(String)cboCCCD.getSelectedItem();
            NguoiThue nguoiThueDuocChon=null;
            // Duyệt từng bản ghi trong danh sách.
            for(NguoiThue nguoiThue:danhSachNguoiThue) {
                // So sánh khóa để chọn đúng mục tương ứng.
                if(nguoiThue.getCCCD().equals(cccd)) {
                    nguoiThueDuocChon=nguoiThue;
                    break;
                }
            }
            // Xử lý trường hợp chưa có phòng.
            if(phongDuocChon==null||nguoiThueDuocChon==null)throw new IllegalArgumentException("Tạo phòng và người thuê trước.");
            // Khi lập hợp đồng mới, phòng phải đang sử dụng.
            if(!dangSua&&"Ngừng sử dụng".equals(phongDuocChon.getTrangThai()))throw new IllegalArgumentException("Không lập hợp đồng cho phòng ngừng sử dụng.");
            // Tạo đối tượng sẽ nhận các giá trị từ ô nhập.
            HopDong hopDongDuocChon=new HopDong();
            // Gán số phòng vào đối tượng trước khi lưu.
            hopDongDuocChon.setTenPhong(phongDuocChon.getTenPhong());
            // Gán số CCCD vào đối tượng trước khi lưu.
            hopDongDuocChon.setCCCD(nguoiThueDuocChon.getCCCD());
            // Gán ngày bắt đầu vào đối tượng trước khi lưu.
            hopDongDuocChon.setNgayBatDau(docNgay(spnNgayBatDau));
            // Gán ngày kết thúc vào đối tượng trước khi lưu.
            hopDongDuocChon.setNgayKetThuc(docNgay(spnNgayKetThuc));
            // Gán tiền đặt cọc vào đối tượng trước khi lưu.
            hopDongDuocChon.setTienDatCoc(BigDecimal.valueOf(((Number)spnTienDatCoc.getValue()).doubleValue()));
            // Gán giá thuê vào đối tượng trước khi lưu.
            hopDongDuocChon.setGiaThue(BigDecimal.valueOf(((Number)spnGiaThue.getValue()).doubleValue()));
            // Gán trạng thái vào đối tượng trước khi lưu.
            hopDongDuocChon.setTrangThai((String)cboTrangThai.getSelectedItem());
            // Ngày kết thúc phải sau ngày bắt đầu.
            if(!hopDongDuocChon.getNgayKetThuc().isAfter(hopDongDuocChon.getNgayBatDau()))throw new IllegalArgumentException("Ngày kết thúc phải sau ngày bắt đầu.");
            // Nhánh sửa dùng khóa cũ để cập nhật đúng bản ghi.
            if(dangSua) {
                // Kiểm tra dữ liệu cần thiết có tồn tại trước khi dùng.
                if(ngayBatDauCu==null)throw new IllegalArgumentException("Chọn hợp đồng cần sửa.");
                // Gọi DAO để ghi thay đổi vào dòng đã chọn.
                hopDongDAO.sua(hopDongDuocChon,soPhongCu,cccdBanDau,ngayBatDauCu);
            }
            // Gọi DAO để thêm bản ghi mới.
            else hopDongDAO.them(hopDongDuocChon);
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
        int dongDuocChon=tblHopDong.getSelectedRow();
        // Bỏ qua khi chưa có dòng hợp lệ được chọn.
        if(dongDuocChon<0)return;
        // Chỉ xóa dữ liệu khi người dùng đã xác nhận.
        if(!xacNhanXoa("hợp đồng"))return;
        // Lấy bản ghi Java tương ứng với vị trí dòng trên bảng.
        HopDong hopDongDuocChon=danhSachHopDong.get(dongDuocChon);
        try {
            // Gọi DAO để xóa đúng dòng theo khóa.
            hopDongDAO.xoa(hopDongDuocChon.getTenPhong(),hopDongDuocChon.getCCCD(),hopDongDuocChon.getNgayBatDau());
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
        tblHopDong.clearSelection();
        // Giữ khóa hiện tại để dùng lại khi lưu hoặc xóa.
        soPhongCu=0;
        // Giữ CCCD trước khi sửa để dùng lại khi lưu hoặc xóa.
        cccdBanDau=null;
        // Giữ ngày bắt đầu trước khi sửa để dùng lại khi lưu hoặc xóa.
        ngayBatDauCu=null;
        // Hiển thị tiền đặt cọc trên form.
        spnTienDatCoc.setValue(0.0);
        // Chọn mục đầu tiên cho trạng thái.
        cboTrangThai.setSelectedIndex(0);
        ganNgay(spnNgayBatDau,LocalDate.now());
        ganNgay(spnNgayKetThuc,LocalDate.now().plusMonths(6));
        capNhatGia();
    }

    // Các biến dưới đây là thành phần được tạo trong initComponents.
    // lbl là nhãn, txt là ô nhập, cbo là danh sách chọn, spn là ô số hoặc ngày.
    // btn là nút, pnl là panel, tbl là bảng và scr là vùng cuộn.
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JComboBox<Phong> cboPhong;
    private JComboBox<String> cboCCCD;
    private JTextField txtTenNguoiThue;
    private JSpinner spnNgayBatDau, spnNgayKetThuc;
    private JSpinner spnTienDatCoc, spnGiaThue;
    private JTextField txtTimKiem;
    private JComboBox<String> cboTrangThai;
    private DefaultTableModel modelBang;
    private JTable tblHopDong;
    private JPanel pnlThongTin;
    private JLabel lblPhong, lblCCCD, lblTenNguoiThue, lblNgayBatDau, lblNgayKetThuc;
    private JLabel lblTienDatCoc, lblGiaThue, lblTrangThai, lblTimKiem;
    private JButton btnThem, btnSua, btnXoa, btnLamMoi, btnTim;
    private JScrollPane scrHopDong;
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




