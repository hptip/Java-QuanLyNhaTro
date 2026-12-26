package app.ui;
import app.dao.*;
import app.model.*;
import java.awt.*;
import java.math.*;
import java.sql.SQLException;
import java.time.*;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
public class HopDongForm extends JPanel {
    private final HopDongDAO hopDongDAO=new HopDongDAO();
    private final PhongDAO phongDAO=new PhongDAO();
    private final NguoiThueDAO nguoiThueDAO=new NguoiThueDAO();
    private java.util.List<HopDong> danhSachHopDong=new ArrayList<>();
    private java.util.List<NguoiThue> danhSachNguoiThue=new ArrayList<>();
    private int soPhongCu;
    private String cccdBanDau;
    private LocalDate ngayBatDauCu;

    public HopDongForm() {
        initComponents();
        spnNgayBatDau.setModel(new javax.swing.SpinnerDateModel());
        spnNgayBatDau.setEditor(new JSpinner.DateEditor(spnNgayBatDau, "yyyy-MM-dd"));
        spnNgayKetThuc.setModel(new javax.swing.SpinnerDateModel());
        spnNgayKetThuc.setEditor(new JSpinner.DateEditor(spnNgayKetThuc, "yyyy-MM-dd"));
        spnTienDatCoc.setModel(new SpinnerNumberModel(0.0, 0.0, 1_000_000_000.0, 1.0));
        spnGiaThue.setModel(new SpinnerNumberModel(0.0, 0.0, 1_000_000_000.0, 1.0));
        modelBang=taoBang("Phòng","CCCD","Ngày bắt đầu","Ngày kết thúc","Đặt cọc","Giá thuê","Trạng thái");
        tblHopDong.setModel(modelBang);
        txtTenNguoiThue.setEditable(false);
        tblHopDong.getSelectionModel().addListSelectionListener(suKien-> {
            if(!suKien.getValueIsAdjusting())chonDong();
        });
        cboPhong.addActionListener(suKien->capNhatGia());
        btnThem.addActionListener(suKien->luuDuLieu(false));
        btnSua.addActionListener(suKien->luuDuLieu(true));
        btnXoa.addActionListener(suKien->xoaDong());
        btnLamMoi.addActionListener(suKien-> {
            txtTimKiem.setText("");napDanhSachLienQuan();napBang();
        });
        btnTim.addActionListener(suKien->napBang());
        txtTimKiem.addActionListener(suKien->napBang());
        cboCCCD.addActionListener(suKien->capNhatTenNguoiThue());
        if (java.beans.Beans.isDesignTime()) {
            return;
        }
        napDanhSachLienQuan();
        napBang();
    }

    @SuppressWarnings("unchecked")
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
    private void napDanhSachLienQuan() {
        try {
            cboPhong.removeAllItems();
            for(Phong phongDuocChon:phongDAO.layTatCa())cboPhong.addItem(phongDuocChon);
            danhSachNguoiThue=nguoiThueDAO.layTatCa();
            cboCCCD.removeAllItems();
            for(NguoiThue nguoiThue:danhSachNguoiThue)cboCCCD.addItem(nguoiThue.getCCCD());
            capNhatTenNguoiThue();
            capNhatGia();
        }
        catch(SQLException loi) {
            baoLoi(loi);
        }
    }
    private void capNhatTenNguoiThue() {
        String cccd=(String)cboCCCD.getSelectedItem();
        txtTenNguoiThue.setText("");
        for(NguoiThue nguoiThue:danhSachNguoiThue)if(nguoiThue.getCCCD().equals(cccd)) {
            txtTenNguoiThue.setText(nguoiThue.getHoTen());
            break;
        }
    }
    private void capNhatGia() {
        Phong phongDuocChon=(Phong)cboPhong.getSelectedItem();
        if(phongDuocChon!=null&&((Number)spnTienDatCoc.getValue()).doubleValue()==0)spnGiaThue.setValue(phongDuocChon.getGiaThue().doubleValue());
    }
    private void napBang() {
        try {
            danhSachHopDong=hopDongDAO.timKiem(txtTimKiem.getText().trim());
            modelBang.setRowCount(0);
            for(HopDong hopDongDuocChon:danhSachHopDong)modelBang.addRow(new Object[] {
                hopDongDuocChon.getTenPhong(),hopDongDuocChon.getCCCD(),hopDongDuocChon.getNgayBatDau(),hopDongDuocChon.getNgayKetThuc(),hopDongDuocChon.getTienDatCoc(),hopDongDuocChon.getGiaThue(),hopDongDuocChon.getTrangThai()
            });
            lamMoiForm();
        }
        catch(SQLException loi) {
            baoLoi(loi);
        }
    }
    private void chonDong() {
        int dongDuocChon=tblHopDong.getSelectedRow();
        if(dongDuocChon<0||dongDuocChon>=danhSachHopDong.size())return;
        HopDong hopDongDuocChon=danhSachHopDong.get(dongDuocChon);
        soPhongCu=hopDongDuocChon.getTenPhong();
        cccdBanDau=hopDongDuocChon.getCCCD();
        ngayBatDauCu=hopDongDuocChon.getNgayBatDau();
        chonPhong(soPhongCu);
        chonNguoi(cccdBanDau);
        ganNgay(spnNgayBatDau,hopDongDuocChon.getNgayBatDau());
        ganNgay(spnNgayKetThuc,hopDongDuocChon.getNgayKetThuc());
        spnTienDatCoc.setValue(hopDongDuocChon.getTienDatCoc().doubleValue());
        spnGiaThue.setValue(hopDongDuocChon.getGiaThue().doubleValue());
        cboTrangThai.setSelectedItem(hopDongDuocChon.getTrangThai());
    }
    private void chonPhong(int id) {
        for(int i=0;i<cboPhong.getItemCount();i++)if(cboPhong.getItemAt(i).getTenPhong()==id) {
            cboPhong.setSelectedIndex(i);
            break;
        }
    }
    private void chonNguoi(String id) {
        for(int i=0;i<cboCCCD.getItemCount();i++)if(cboCCCD.getItemAt(i).equals(id)) {
            cboCCCD.setSelectedIndex(i);
            break;
        }
    }
    private void luuDuLieu(boolean dangSua) {
        try {
            Phong phongDuocChon=(Phong)cboPhong.getSelectedItem();
            String cccd=(String)cboCCCD.getSelectedItem();
            NguoiThue nguoiThueDuocChon=null;
            for(NguoiThue nguoiThue:danhSachNguoiThue) {
                if(nguoiThue.getCCCD().equals(cccd)) {
                    nguoiThueDuocChon=nguoiThue;
                    break;
                }
            }
            if(phongDuocChon==null||nguoiThueDuocChon==null)throw new IllegalArgumentException("Tạo phòng và người thuê trước.");
            if(!dangSua&&"Ngừng sử dụng".equals(phongDuocChon.getTrangThai()))throw new IllegalArgumentException("Không lập hợp đồng cho phòng ngừng sử dụng.");
            HopDong hopDongDuocChon=new HopDong();
            hopDongDuocChon.setTenPhong(phongDuocChon.getTenPhong());
            hopDongDuocChon.setCCCD(nguoiThueDuocChon.getCCCD());
            hopDongDuocChon.setNgayBatDau(docNgay(spnNgayBatDau));
            hopDongDuocChon.setNgayKetThuc(docNgay(spnNgayKetThuc));
            hopDongDuocChon.setTienDatCoc(BigDecimal.valueOf(((Number)spnTienDatCoc.getValue()).doubleValue()));
            hopDongDuocChon.setGiaThue(BigDecimal.valueOf(((Number)spnGiaThue.getValue()).doubleValue()));
            hopDongDuocChon.setTrangThai((String)cboTrangThai.getSelectedItem());
            if(!hopDongDuocChon.getNgayKetThuc().isAfter(hopDongDuocChon.getNgayBatDau()))throw new IllegalArgumentException("Ngày kết thúc phải sau ngày bắt đầu.");
            if(dangSua) {
                if(ngayBatDauCu==null)throw new IllegalArgumentException("Chọn hợp đồng cần sửa.");
                hopDongDAO.sua(hopDongDuocChon,soPhongCu,cccdBanDau,ngayBatDauCu);
            }
            else hopDongDAO.them(hopDongDuocChon);
            napBang();
            JOptionPane.showMessageDialog(this, "Đã lưu dữ liệu.");
        }
        catch(Exception loi) {
            baoLoi(loi);
        }
    }
    private void xoaDong() {
        int dongDuocChon=tblHopDong.getSelectedRow();
        if(dongDuocChon<0)return;
        if(!xacNhanXoa("hợp đồng"))return;
        HopDong hopDongDuocChon=danhSachHopDong.get(dongDuocChon);
        try {
            hopDongDAO.xoa(hopDongDuocChon.getTenPhong(),hopDongDuocChon.getCCCD(),hopDongDuocChon.getNgayBatDau());
            napBang();
        }
        catch(SQLException loi) {
            baoLoi(loi);
        }
    }
    private void lamMoiForm() {
        tblHopDong.clearSelection();
        soPhongCu=0;
        cccdBanDau=null;
        ngayBatDauCu=null;
        spnTienDatCoc.setValue(0.0);
        cboTrangThai.setSelectedIndex(0);
        ganNgay(spnNgayBatDau,LocalDate.now());
        ganNgay(spnNgayKetThuc,LocalDate.now().plusMonths(6));
        capNhatGia();
    }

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

    private DefaultTableModel taoBang(String... tenCot) {
        return new DefaultTableModel(tenCot, 0) {
            @Override
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
    }

    private void baoLoi(Exception loi) {
        String thongDiep = loi.getMessage();
        if (loi instanceof java.sql.SQLIntegrityConstraintViolationException) {
            thongDiep = "Dữ liệu bị trùng hoặc đang được bản ghi khác tham chiếu."
                    + " Kiểm tra khóa chính và khóa ngoại rồi thử lại.";
        }
        if (thongDiep == null) {
            thongDiep = "Thao tác không thành công.";
        }
        JOptionPane.showMessageDialog(this, thongDiep, "Thông báo",
                JOptionPane.ERROR_MESSAGE);
    }

    private boolean xacNhanXoa(String tenBanGhi) {
        int luaChon = JOptionPane.showConfirmDialog(this,
                "Xóa " + tenBanGhi + " đã chọn?", "Xác nhận",
                JOptionPane.YES_NO_OPTION);
        return luaChon == JOptionPane.YES_OPTION;
    }
    private java.time.LocalDate docNgay(JSpinner oNgay) {
        java.util.Date ngay = (java.util.Date) oNgay.getValue();
        return ngay.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
    }

    private void ganNgay(JSpinner oNgay, java.time.LocalDate ngay) {
        java.util.Date giaTriNgay = java.util.Date.from(
                ngay.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant());
        oNgay.setValue(giaTriNgay);
    }}




