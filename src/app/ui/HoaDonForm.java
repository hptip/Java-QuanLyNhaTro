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
    private final ChiSoDienNuocDAO chiSoDienNuocDAO = new ChiSoDienNuocDAO();
    private java.util.List<HoaDon> danhSachHoaDon=new ArrayList<>();
    private LocalDate kyGhiBanDau;
    private int soPhongBanDau;
    private DefaultTableModel modelBang;
    private boolean dangChonDong;


    public HoaDonForm() {
        initComponents();
        spnTienPhong.setModel(new SpinnerNumberModel(0.0, 0.0, 1_000_000_000.0, 1.0));
        spnTienDien.setModel(new SpinnerNumberModel(0.0, 0.0, 1_000_000_000.0, 1.0));
        spnTienNuoc.setModel(new SpinnerNumberModel(0.0, 0.0, 1_000_000_000.0, 1.0));
        spnTienDichVu.setModel(new SpinnerNumberModel(0.0, 0.0, 1_000_000_000.0, 1.0));
        spnTienDien.setEnabled(false);
        spnTienNuoc.setEnabled(false);
        spnTienDichVu.setEnabled(false);
        spnTienDichVu.setToolTipText("Tự cộng từ các lượt sử dụng dịch vụ trong phòng và tháng đã chọn.");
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
        if (java.beans.Beans.isDesignTime()) {
            return;
        }
        napDanhSachPhong();
        napBang();
        cboPhong.addActionListener(suKien -> capNhatTienTuDong());
        cboThang.addActionListener(suKien -> capNhatTienTuDong());
        cboNam.addActionListener(suKien -> capNhatTienTuDong());
    }

    @SuppressWarnings("unchecked")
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
    private void capNhatTienTuDong() {
        if (dangChonDong) {
            return;
        }
        Phong phong = (Phong) cboPhong.getSelectedItem();
        Integer thang = (Integer) cboThang.getSelectedItem();
        Integer nam = (Integer) cboNam.getSelectedItem();
        if (phong == null || thang == null || nam == null) {
            return;
        }
        try {
            LocalDate kyGhi = LocalDate.of(nam, thang, 1);
            ChiSoDienNuoc chiSo = chiSoDienNuocDAO.layTheoKy(phong.getTenPhong(), kyGhi);
            spnTienDien.setValue(chiSo == null ? 0.0 : chiSo.getTienDien().doubleValue());
            spnTienNuoc.setValue(chiSo == null ? 0.0 : chiSo.getTienNuoc().doubleValue());
            String ghiChu = chiSo == null ? "Chưa có chỉ số điện nước của phòng trong kỳ này."
                    : "Tự lấy từ chỉ số của phòng và tháng đã chọn.";
            spnTienDien.setToolTipText(ghiChu);
            spnTienNuoc.setToolTipText(ghiChu);
            BigDecimal tienDichVu = hoaDonDAO.tinhTienDichVu(phong.getTenPhong(), kyGhi);
            spnTienDichVu.setValue(tienDichVu.doubleValue());
        } catch (SQLException loi) {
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
        dangChonDong = true;
        try {
            cboThang.setSelectedItem(kyGhiBanDau.getMonthValue());
            boolean coNam = false;
            for (int i = 0; i < cboNam.getItemCount(); i++) {
                if (cboNam.getItemAt(i).equals(kyGhiBanDau.getYear())) {
                    coNam = true;
                    break;
                }
            }
            if (!coNam) {
                cboNam.addItem(kyGhiBanDau.getYear());
            }
            cboNam.setSelectedItem(kyGhiBanDau.getYear());
            for (int i = 0; i < cboPhong.getItemCount(); i++) {
                if (((Phong) cboPhong.getItemAt(i)).getTenPhong() == soPhongBanDau) {
                    cboPhong.setSelectedIndex(i);
                    break;
                }
            }
        } finally {
            dangChonDong = false;
        }
        spnTienPhong.setValue(hoaDonDuocChon.getTienPhong().doubleValue());
        spnTienDien.setValue(hoaDonDuocChon.getTienDien().doubleValue());
        spnTienNuoc.setValue(hoaDonDuocChon.getTienNuoc().doubleValue());
        spnTienDichVu.setValue(hoaDonDuocChon.getTienDichVu().doubleValue());
        spnTienDien.setToolTipText("Tiền điện đã lưu trên hóa đơn.");
        spnTienNuoc.setToolTipText("Tiền nước đã lưu trên hóa đơn.");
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
            hoaDonDuocChon.setTrangThai((String)cboTrangThai.getSelectedItem());
            boolean daLuu;
            if(dangSua) {
                if(kyGhiBanDau==null)throw new IllegalArgumentException("Chọn hóa đơn cần sửa.");
                daLuu = hoaDonDAO.sua(hoaDonDuocChon, kyGhiBanDau, soPhongBanDau);
            } else {
                daLuu = hoaDonDAO.them(hoaDonDuocChon);
            }
            if (!daLuu) {
                throw new SQLException("Không tìm thấy hóa đơn cần lưu. Hãy làm mới danh sách.");
            }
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
        dangChonDong = true;
        try {
            cboThang.setSelectedItem(LocalDate.now().getMonthValue());
            cboNam.setSelectedItem(LocalDate.now().getYear());
        } finally {
            dangChonDong = false;
        }
        capNhatTienTuDong();
    }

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





