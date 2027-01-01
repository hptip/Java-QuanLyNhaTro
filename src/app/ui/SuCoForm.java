package app.ui;
// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.dao.*;
import app.model.*;
// Dùng các lớp thư viện chuẩn của Java.
import java.awt.*;
import java.sql.SQLException;
import java.time.*;
import java.util.*;
// Dùng các thành phần Swing để tạo giao diện.
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
// Form kế thừa JPanel để hiển thị và thao tác với dữ liệu sự cố.
public class SuCoForm extends JPanel {
    // Đối tượng DAO để làm việc với dữ liệu sự cố.
    private final SuCoDAO suCoDAO=new SuCoDAO();
    // Đối tượng DAO để làm việc với dữ liệu phòng.
    private final PhongDAO phongDAO=new PhongDAO();
    // Giữ các bản ghi theo thứ tự đang hiển thị trong bảng.
    private java.util.List<SuCo> danhSachSuCo=new ArrayList<>();
    // Giữ mã của bản ghi đang chọn. Giá trị 0 nghĩa là chưa chọn.
    private int maSuCoDangChon;


    // Hàm khởi tạo giao diện, gắn sự kiện và nạp dữ liệu ban đầu.
    public SuCoForm() {
        // Tạo các thành phần giao diện từ mã NetBeans sinh.
        initComponents();
        // Dùng spinner kiểu ngày để chọn ngày ghi nhận.
        spnNgayGhiNhan.setModel(new javax.swing.SpinnerDateModel());
        // Đặt cách hiển thị ngày cho ô ngày ghi nhận.
        spnNgayGhiNhan.setEditor(new JSpinner.DateEditor(spnNgayGhiNhan, "yyyy-MM-dd"));
        // Khai báo tên cột và mô hình dữ liệu của bảng.
        modelBang=taoBang("Mã","Phòng","Loại","Ngày ghi nhận","Trạng thái","Mô tả");
        // Dùng model làm nguồn dữ liệu hiển thị của JTable.
        tblSuCo.setModel(modelBang);
        // Lắng nghe khi người dùng đổi dòng đang chọn trong bảng.
        tblSuCo.getSelectionModel().addListSelectionListener(suKien-> {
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
    }

    @SuppressWarnings("unchecked")
    // NetBeans tạo giao diện ở đây theo thiết kế của tệp .form. Chỉnh bằng tab Design.
    // new tạo thành phần, add gắn vào vùng chứa và setBounds đặt vị trí, kích thước.
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlThongTin=new JPanel(null);
        lblPhong=new JLabel("Phòng:"); lblLoaiSuCo=new JLabel("Loại sự cố:");
        lblNgayGhiNhan=new JLabel("Ngày ghi nhận:"); lblTrangThai=new JLabel("Trạng thái:");
        lblMoTa=new JLabel("Mô tả:"); lblTimKiem=new JLabel("Tìm phòng/loại:");
        cboPhong=new JComboBox<>(); cboLoaiSuCo=new JComboBox<>(new String[] {"Điện","Nước","Khác"});
        cboTrangThai=new JComboBox<>(new String[] {"Chưa xử lý","Đã xử lý"});
        spnNgayGhiNhan=new JSpinner(); txtMoTa=new JTextField(); txtTimKiem=new JTextField(12);
        btnThem=new JButton("Thêm"); btnSua=new JButton("Sửa"); btnXoa=new JButton("Xóa");
        btnLamMoi=new JButton("Tải lại"); btnTim=new JButton("Tìm");
        tblSuCo=new JTable(); scrSuCo=new JScrollPane(tblSuCo);
        pnlThongTin.setBorder(BorderFactory.createTitledBorder("Thông tin sự cố"));
        pnlThongTin.setPreferredSize(new Dimension(850,185));
        lblPhong.setBounds(20, 25, 90, 30);
        cboPhong.setBounds(112, 25, 260, 30);
        pnlThongTin.add(lblPhong);
        pnlThongTin.add(cboPhong); lblLoaiSuCo.setBounds(405, 25, 90, 30);
        cboLoaiSuCo.setBounds(500, 25, 260, 30);
        pnlThongTin.add(lblLoaiSuCo);
        pnlThongTin.add(cboLoaiSuCo);
        lblNgayGhiNhan.setBounds(20, 63, 90, 30);
        spnNgayGhiNhan.setBounds(112, 63, 260, 30);
        pnlThongTin.add(lblNgayGhiNhan);
        pnlThongTin.add(spnNgayGhiNhan); lblTrangThai.setBounds(405, 63, 90, 30);
        cboTrangThai.setBounds(500, 63, 260, 30);
        pnlThongTin.add(lblTrangThai);
        pnlThongTin.add(cboTrangThai);
        lblMoTa.setBounds(20, 101, 90, 30);
        txtMoTa.setBounds(112, 101, 648, 30);
        pnlThongTin.add(lblMoTa);
        pnlThongTin.add(txtMoTa);
        btnThem.setBounds(20,145,82,28); btnSua.setBounds(108,145,82,28);
        btnXoa.setBounds(196,145,82,28); btnLamMoi.setBounds(284,145,92,28);
        lblTimKiem.setBounds(405,145,120,28); txtTimKiem.setBounds(528,145,175,28); btnTim.setBounds(710,145,60,28);
        pnlThongTin.add(btnThem); pnlThongTin.add(btnSua); pnlThongTin.add(btnXoa);
        pnlThongTin.add(btnLamMoi); pnlThongTin.add(lblTimKiem); pnlThongTin.add(txtTimKiem); pnlThongTin.add(btnTim);
        setLayout(new BorderLayout(8,8)); setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        add(pnlThongTin,BorderLayout.NORTH); add(scrSuCo,BorderLayout.CENTER);
    }//GEN-END:initComponents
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
    // Tìm dữ liệu theo ô Tìm kiếm và thay các dòng đang hiển thị.
    private void napBang() {
        try {
            // Lấy từ khóa từ ô nhập và tìm trong cơ sở dữ liệu.
            danhSachSuCo=suCoDAO.timKiem(txtTimKiem.getText().trim());
            // Xóa các dòng đang hiển thị trước khi nạp kết quả mới.
            modelBang.setRowCount(0);
            // Thêm một hàng vào bảng cho mỗi bản ghi tìm được.
            for(SuCo suCoDuocChon:danhSachSuCo)modelBang.addRow(new Object[] {
                suCoDuocChon.getMaSuCo(),suCoDuocChon.getTenPhong(),suCoDuocChon.getLoaiSuCo(),suCoDuocChon.getNgayGhiNhan(),suCoDuocChon.getTrangThai(),suCoDuocChon.getMoTa()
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
        int dongDuocChon=tblSuCo.getSelectedRow();
        // Bỏ qua khi chưa có dòng hợp lệ được chọn.
        if(dongDuocChon<0||dongDuocChon>=danhSachSuCo.size())return;
        // Lấy bản ghi Java tương ứng với vị trí dòng trên bảng.
        SuCo suCoDuocChon=danhSachSuCo.get(dongDuocChon);
        maSuCoDangChon=suCoDuocChon.getMaSuCo();
        // Duyệt các mục trong danh sách chọn.
        for(int i=0;i<cboPhong.getItemCount();i++)if(cboPhong.getItemAt(i).getTenPhong()==suCoDuocChon.getTenPhong())cboPhong.setSelectedIndex(i);
        // Hiển thị loại sự cố trên form.
        cboLoaiSuCo.setSelectedItem(suCoDuocChon.getLoaiSuCo());
        ganNgay(spnNgayGhiNhan,suCoDuocChon.getNgayGhiNhan());
        // Hiển thị trạng thái trên form.
        cboTrangThai.setSelectedItem(suCoDuocChon.getTrangThai());
        // Hiển thị mô tả trên form.
        txtMoTa.setText(suCoDuocChon.getMoTa()==null?"":suCoDuocChon.getMoTa());
    }
    // Đọc dữ liệu từ form và gọi DAO theo thao tác Thêm hoặc Sửa.
    private void luuDuLieu(boolean dangSua) {
        try {
            // Đọc phòng đang chọn trong combo box.
            Phong phongDuocChon=(Phong)cboPhong.getSelectedItem();
            // Xử lý trường hợp chưa có phòng.
            if(phongDuocChon==null)throw new IllegalArgumentException("Cần có ít nhất một phòng.");
            // Tạo đối tượng sẽ nhận các giá trị từ ô nhập.
            SuCo suCoDuocChon=new SuCo();
            // Gán số phòng vào đối tượng trước khi lưu.
            suCoDuocChon.setTenPhong(phongDuocChon.getTenPhong());
            // Gán loại sự cố vào đối tượng trước khi lưu.
            suCoDuocChon.setLoaiSuCo((String)cboLoaiSuCo.getSelectedItem());
            // Gán ngày ghi nhận vào đối tượng trước khi lưu.
            suCoDuocChon.setNgayGhiNhan(docNgay(spnNgayGhiNhan));
            // Gán trạng thái vào đối tượng trước khi lưu.
            suCoDuocChon.setTrangThai((String)cboTrangThai.getSelectedItem());
            // Đọc mô tả và bỏ khoảng trắng ở hai đầu.
            suCoDuocChon.setMoTa(txtMoTa.getText().trim());
            // Nhánh sửa dùng khóa cũ để cập nhật đúng bản ghi.
            if(dangSua) {
                if(maSuCoDangChon<=0)throw new IllegalArgumentException("Chọn sự cố cần sửa.");
                // Gán mã sự cố vào đối tượng trước khi lưu.
                suCoDuocChon.setMaSuCo(maSuCoDangChon);
                // Gọi DAO để ghi thay đổi vào dòng đã chọn.
                suCoDAO.sua(suCoDuocChon);
            }
            // Gọi DAO để thêm bản ghi mới.
            else suCoDAO.them(suCoDuocChon);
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
        int dongDuocChon=tblSuCo.getSelectedRow();
        // Bỏ qua khi chưa có dòng hợp lệ được chọn.
        if(dongDuocChon<0)return;
        // Chỉ xóa dữ liệu khi người dùng đã xác nhận.
        if(!xacNhanXoa("sự cố"))return;
        try {
            // Gọi DAO để xóa đúng dòng theo khóa.
            suCoDAO.xoa(danhSachSuCo.get(dongDuocChon).getMaSuCo());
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
        tblSuCo.clearSelection();
        maSuCoDangChon=0;
        // Làm trống ô mô tả.
        txtMoTa.setText("");
        // Chọn mục đầu tiên cho loại sự cố.
        cboLoaiSuCo.setSelectedIndex(0);
        // Chọn mục đầu tiên cho trạng thái.
        cboTrangThai.setSelectedIndex(0);
        ganNgay(spnNgayGhiNhan,LocalDate.now());
    }

    // Các biến dưới đây là thành phần được tạo trong initComponents.
    // lbl là nhãn, txt là ô nhập, cbo là danh sách chọn, spn là ô số hoặc ngày.
    // btn là nút, pnl là panel, tbl là bảng và scr là vùng cuộn.
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JComboBox<Phong> cboPhong;
    private JComboBox<String> cboLoaiSuCo, cboTrangThai;
    private JSpinner spnNgayGhiNhan;
    private JTextField txtMoTa, txtTimKiem;
    private DefaultTableModel modelBang;
    private JTable tblSuCo;
    private JPanel pnlThongTin;
    private JLabel lblPhong, lblLoaiSuCo, lblNgayGhiNhan, lblTrangThai, lblMoTa, lblTimKiem;
    private JButton btnThem, btnSua, btnXoa, btnLamMoi, btnTim;
    private JScrollPane scrSuCo;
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



