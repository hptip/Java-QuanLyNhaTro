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
public class HoaDonForm extends JPanel {
    private final HoaDonDAO hoaDonDAO=new HoaDonDAO();
    private final PhongDAO phongDAO=new PhongDAO();
    private java.util.List<HoaDon> danhSachHoaDon=new ArrayList<>();
    private LocalDate kyGhiBanDau;
    private int soPhongBanDau;


    public HoaDonForm() {
        initComponents();
        spnTienPhong.setModel(new SpinnerNumberModel(0.0, 0.0, 1_000_000_000.0, 1.0));
        spnTienDien.setModel(new SpinnerNumberModel(0.0, 0.0, 1_000_000_000.0, 1.0));
        spnTienNuoc.setModel(new SpinnerNumberModel(0.0, 0.0, 1_000_000_000.0, 1.0));
        spnTienDichVu.setModel(new SpinnerNumberModel(0.0, 0.0, 1_000_000_000.0, 1.0));
        modelBang=taoBang("Kỳ ghi","Phòng","Tiền phòng","Điện","Nước","Dịch vụ","Tổng tiền","Trạng thái");
        tblHoaDon.setModel(modelBang);
        for(int i=1;i<=12;i++)cboThang.addItem(i);
        for(int i=LocalDate.now().getYear()-3;i<=LocalDate.now().getYear()+3;i++)cboNam.addItem(i);
        tblHoaDon.getSelectionModel().addListSelectionListener(suKien-> {
            if(!suKien.getValueIsAdjusting())chonDong();
        });
        btnThem.addActionListener(suKien->luuDuLieu(false));
        btnSua.addActionListener(suKien->luuDuLieu(true));
        btnXoa.addActionListener(suKien->xoaDong());
        btnLamMoi.addActionListener(suKien-> {
            txtTimKiem.setText("");napDanhSachPhong();napBang();
        });
        btnTim.addActionListener(suKien->napBang());
        txtTimKiem.addActionListener(suKien->napBang());
        napDanhSachPhong();
        napBang();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlThongTin=new JPanel(null);
        lblThang=new JLabel("Tháng:"); lblNam=new JLabel("Năm:"); lblPhong=new JLabel("Phòng:");
        lblTienPhong=new JLabel("Tiền phòng (đ):"); lblTienDien=new JLabel("Tiền điện (đ):");
        lblTienNuoc=new JLabel("Tiền nước (đ):"); lblTienDichVu=new JLabel("Tiền dịch vụ (đ):");
        lblTrangThai=new JLabel("Trạng thái:"); lblTimKiem=new JLabel("Tìm kỳ/phòng:");
        cboThang=new JComboBox<>(); cboNam=new JComboBox<>(); cboPhong=new JComboBox<>();
        spnTienPhong=new JSpinner();
        spnTienDien=new JSpinner();
        spnTienNuoc=new JSpinner();
        spnTienDichVu=new JSpinner();
        txtTimKiem=new JTextField(12);
        cboTrangThai=new JComboBox<>(new String[] {"Chưa thanh toán","Đã thanh toán"});
        btnThem=new JButton("Thêm"); btnSua=new JButton("Sửa"); btnXoa=new JButton("Xóa");
        btnLamMoi=new JButton("Tải lại"); btnTim=new JButton("Tìm");
        tblHoaDon=new JTable(); scrHoaDon=new JScrollPane(tblHoaDon);
        pnlThongTin.setBorder(BorderFactory.createTitledBorder("Thông tin hóa đơn"));
        pnlThongTin.setPreferredSize(new Dimension(850,397));
        lblThang.setBounds(24, 24, 145, 30);
        cboThang.setBounds(179, 24, 420, 30);
        pnlThongTin.add(lblThang);
        pnlThongTin.add(cboThang); lblNam.setBounds(24, 64, 145, 30);
        cboNam.setBounds(179, 64, 420, 30);
        pnlThongTin.add(lblNam);
        pnlThongTin.add(cboNam);
        lblPhong.setBounds(24, 104, 145, 30);
        cboPhong.setBounds(179, 104, 420, 30);
        pnlThongTin.add(lblPhong);
        pnlThongTin.add(cboPhong); lblTienPhong.setBounds(24, 144, 145, 30);
        spnTienPhong.setBounds(179, 144, 420, 30);
        pnlThongTin.add(lblTienPhong);
        pnlThongTin.add(spnTienPhong);
        lblTienDien.setBounds(24, 184, 145, 30);
        spnTienDien.setBounds(179, 184, 420, 30);
        pnlThongTin.add(lblTienDien);
        pnlThongTin.add(spnTienDien); lblTienNuoc.setBounds(24, 224, 145, 30);
        spnTienNuoc.setBounds(179, 224, 420, 30);
        pnlThongTin.add(lblTienNuoc);
        pnlThongTin.add(spnTienNuoc);
        lblTienDichVu.setBounds(24, 264, 145, 30);
        spnTienDichVu.setBounds(179, 264, 420, 30);
        pnlThongTin.add(lblTienDichVu);
        pnlThongTin.add(spnTienDichVu); lblTrangThai.setBounds(24, 304, 145, 30);
        cboTrangThai.setBounds(179, 304, 420, 30);
        pnlThongTin.add(lblTrangThai);
        pnlThongTin.add(cboTrangThai);
        btnThem.setBounds(24,350,88,28); btnSua.setBounds(120,350,88,28);
        btnXoa.setBounds(216,350,88,28); btnLamMoi.setBounds(312,350,100,28);
        lblTimKiem.setBounds(455,350,95,28); txtTimKiem.setBounds(553,350,180,28); btnTim.setBounds(740,350,70,28);
        pnlThongTin.add(btnThem); pnlThongTin.add(btnSua); pnlThongTin.add(btnXoa);
        pnlThongTin.add(btnLamMoi); pnlThongTin.add(lblTimKiem); pnlThongTin.add(txtTimKiem); pnlThongTin.add(btnTim);
        setLayout(new BorderLayout(8,8)); setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        add(pnlThongTin,BorderLayout.NORTH); add(scrHoaDon,BorderLayout.CENTER);
    }//GEN-END:initComponents

    private BigDecimal tienTu(JSpinner oTien) {
        return BigDecimal.valueOf(((Number)oTien.getValue()).doubleValue());
    }
    private void napDanhSachPhong() {
        try {
            cboPhong.removeAllItems();
            for(Phong phongDuocChon:phongDAO.layTatCa())cboPhong.addItem(phongDuocChon);
        }
        catch(SQLException loi) {
            baoLoi(loi);
        }
    }
    private void napBang() {
        try {
            danhSachHoaDon=hoaDonDAO.timKiem(txtTimKiem.getText().trim());
            modelBang.setRowCount(0);
            for(HoaDon hoaDonDuocChon:danhSachHoaDon) {
                BigDecimal tongTien=hoaDonDuocChon.getTienPhong().add(hoaDonDuocChon.getTienDien()).add(hoaDonDuocChon.getTienNuoc()).add(hoaDonDuocChon.getTienDichVu());
                modelBang.addRow(new Object[] {
                    hoaDonDuocChon.getKyGhi(),hoaDonDuocChon.getTenPhong(),hoaDonDuocChon.getTienPhong(),hoaDonDuocChon.getTienDien(),hoaDonDuocChon.getTienNuoc(),hoaDonDuocChon.getTienDichVu(),tongTien,hoaDonDuocChon.getTrangThai()
                });
            }
            lamMoiForm();
        }
        catch(SQLException loi) {
            baoLoi(loi);
        }
    }
    private void chonDong() {
        int dongDuocChon=tblHoaDon.getSelectedRow();
        if(dongDuocChon<0||dongDuocChon>=danhSachHoaDon.size())return;
        HoaDon hoaDonDuocChon=danhSachHoaDon.get(dongDuocChon);
        kyGhiBanDau=hoaDonDuocChon.getKyGhi();
        soPhongBanDau=hoaDonDuocChon.getTenPhong();
        cboThang.setSelectedItem(kyGhiBanDau.getMonthValue());
        cboNam.setSelectedItem(kyGhiBanDau.getYear());
        for(int i=0;i<cboPhong.getItemCount();i++)if(cboPhong.getItemAt(i).getTenPhong()==soPhongBanDau)cboPhong.setSelectedIndex(i);
        spnTienPhong.setValue(hoaDonDuocChon.getTienPhong().doubleValue());
        spnTienDien.setValue(hoaDonDuocChon.getTienDien().doubleValue());
        spnTienNuoc.setValue(hoaDonDuocChon.getTienNuoc().doubleValue());
        spnTienDichVu.setValue(hoaDonDuocChon.getTienDichVu().doubleValue());
        cboTrangThai.setSelectedItem(hoaDonDuocChon.getTrangThai());
    }
    private void luuDuLieu(boolean dangSua) {
        try {
            Phong phongDuocChon=(Phong)cboPhong.getSelectedItem();
            if(phongDuocChon==null)throw new IllegalArgumentException("Cần có ít nhất một phòng.");
            HoaDon hoaDonDuocChon=new HoaDon();
            hoaDonDuocChon.setKyGhi(LocalDate.of((Integer)cboNam.getSelectedItem(),(Integer)cboThang.getSelectedItem(),1));
            hoaDonDuocChon.setTenPhong(phongDuocChon.getTenPhong());
            hoaDonDuocChon.setTienPhong(tienTu(spnTienPhong));
            hoaDonDuocChon.setTienDien(tienTu(spnTienDien));
            hoaDonDuocChon.setTienNuoc(tienTu(spnTienNuoc));
            hoaDonDuocChon.setTienDichVu(tienTu(spnTienDichVu));
            hoaDonDuocChon.setTrangThai((String)cboTrangThai.getSelectedItem());
            if(dangSua) {
                if(kyGhiBanDau==null)throw new IllegalArgumentException("Chọn hóa đơn cần sửa.");
                hoaDonDAO.sua(hoaDonDuocChon,kyGhiBanDau,soPhongBanDau);
            }
            else hoaDonDAO.them(hoaDonDuocChon);
            napBang();
            JOptionPane.showMessageDialog(this, "Đã lưu dữ liệu.");
        }
        catch(Exception loi) {
            baoLoi(loi);
        }
    }
    private void xoaDong() {
        int dongDuocChon=tblHoaDon.getSelectedRow();
        if(dongDuocChon<0)return;
        if(!xacNhanXoa("hóa đơn"))return;
        HoaDon hoaDonDuocChon=danhSachHoaDon.get(dongDuocChon);
        try {
            hoaDonDAO.xoa(hoaDonDuocChon.getKyGhi(),hoaDonDuocChon.getTenPhong());
            napBang();
        }
        catch(SQLException loi) {
            baoLoi(loi);
        }
    }
    private void lamMoiForm() {
        tblHoaDon.clearSelection();
        kyGhiBanDau=null;
        soPhongBanDau=0;
        spnTienPhong.setValue(0.0);
        spnTienDien.setValue(0.0);
        spnTienNuoc.setValue(0.0);
        spnTienDichVu.setValue(0.0);
        cboTrangThai.setSelectedIndex(0);
        cboThang.setSelectedItem(LocalDate.now().getMonthValue());
        cboNam.setSelectedItem(LocalDate.now().getYear());
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JComboBox<Phong> cboPhong;
    private JComboBox<Integer> cboThang, cboNam;
    private JSpinner spnTienPhong, spnTienDien, spnTienNuoc, spnTienDichVu;
    private JTextField txtTimKiem;
    private JComboBox<String> cboTrangThai;
    private DefaultTableModel modelBang;
    private JTable tblHoaDon;
    private JPanel pnlThongTin;
    private JLabel lblThang, lblNam, lblPhong, lblTienPhong, lblTienDien, lblTienNuoc;
    private JLabel lblTienDichVu, lblTrangThai, lblTimKiem;
    private JButton btnThem, btnSua, btnXoa, btnLamMoi, btnTim;
    private JScrollPane scrHoaDon;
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
    }}





