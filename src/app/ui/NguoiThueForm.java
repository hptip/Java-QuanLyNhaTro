package app.ui;

import app.dao.NguoiThueDAO;
import app.model.NguoiThue;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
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
import javax.swing.table.DefaultTableModel;

public class NguoiThueForm extends JPanel {
    private final NguoiThueDAO nguoiThueDAO = new NguoiThueDAO();
    private List<NguoiThue> danhSachNguoiThue = new ArrayList<>();
    private String cccdBanDau;



    public NguoiThueForm() {
        initComponents();
        spnNgaySinh.setModel(new javax.swing.SpinnerDateModel());
        spnNgaySinh.setEditor(new JSpinner.DateEditor(spnNgaySinh, "yyyy-MM-dd"));
        modelBang = taoBang("CCCD", "Họ tên", "Số điện thoại", "Giới tính", "Ngày sinh");
        tblNguoiThue.setModel(modelBang);

        tblNguoiThue.getSelectionModel().addListSelectionListener(suKien -> {
            if (!suKien.getValueIsAdjusting()) chonDong();
        });
        btnThem.addActionListener(suKien -> luuDuLieu(false));
        btnSua.addActionListener(suKien -> luuDuLieu(true));
        btnXoa.addActionListener(suKien -> xoaDong());
        btnLamMoi.addActionListener(suKien -> {
            txtTimKiem.setText("");
            napBang();
        });
        btnTim.addActionListener(suKien -> napBang());
        txtTimKiem.addActionListener(suKien -> napBang());
        if (java.beans.Beans.isDesignTime()) {
            return;
        }
        napBang();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlThongTin = new JPanel(null);
        lblCCCD = new JLabel("CCCD:");
        lblHoTen = new JLabel("Họ tên:");
        lblSoDienThoai = new JLabel("Số điện thoại:");
        lblGioiTinh = new JLabel("Giới tính:");
        lblNgaySinh = new JLabel("Ngày sinh:");
        lblTimKiem = new JLabel("Tìm:");
        txtCCCD = new JTextField();
        txtHoTen = new JTextField();
        txtSoDienThoai = new JTextField();
        txtTimKiem = new JTextField(13);
        cboGioiTinh = new JComboBox<>(new String[] {"Nam", "Nữ", "Khác"});
        spnNgaySinh = new JSpinner();
        btnThem = new JButton("Thêm");
        btnSua = new JButton("Sửa");
        btnXoa = new JButton("Xóa");
        btnLamMoi = new JButton("Làm mới");
        btnTim = new JButton("Tìm");
        tblNguoiThue = new JTable();
        scrNguoiThue = new JScrollPane(tblNguoiThue);

        pnlThongTin.setBorder(BorderFactory.createTitledBorder("Thông tin người thuê"));
        pnlThongTin.setPreferredSize(new Dimension(850, 185));
        lblCCCD.setBounds(20, 25, 90, 30);
        txtCCCD.setBounds(112, 25, 260, 30);
        pnlThongTin.add(lblCCCD);
        pnlThongTin.add(txtCCCD);
        lblHoTen.setBounds(405, 25, 90, 30);
        txtHoTen.setBounds(500, 25, 260, 30);
        pnlThongTin.add(lblHoTen);
        pnlThongTin.add(txtHoTen);
        lblSoDienThoai.setBounds(20, 63, 90, 30);
        txtSoDienThoai.setBounds(112, 63, 260, 30);
        pnlThongTin.add(lblSoDienThoai);
        pnlThongTin.add(txtSoDienThoai);
        lblGioiTinh.setBounds(405, 63, 90, 30);
        cboGioiTinh.setBounds(500, 63, 260, 30);
        pnlThongTin.add(lblGioiTinh);
        pnlThongTin.add(cboGioiTinh);
        lblNgaySinh.setBounds(20, 101, 90, 30);
        spnNgaySinh.setBounds(112, 101, 260, 30);
        pnlThongTin.add(lblNgaySinh);
        pnlThongTin.add(spnNgaySinh);
        btnThem.setBounds(20, 145, 82, 28);
        btnSua.setBounds(108, 145, 82, 28);
        btnXoa.setBounds(196, 145, 82, 28);
        btnLamMoi.setBounds(284, 145, 92, 28);
        lblTimKiem.setBounds(405, 145, 55, 28);
        txtTimKiem.setBounds(463, 145, 240, 28);
        btnTim.setBounds(710, 145, 60, 28);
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
        add(scrNguoiThue, BorderLayout.CENTER);
    }//GEN-END:initComponents

    private void napBang() {
        try {
            danhSachNguoiThue = nguoiThueDAO.timKiem(txtTimKiem.getText().trim());
            modelBang.setRowCount(0);
            for (NguoiThue nguoiThue : danhSachNguoiThue) {
                modelBang.addRow(new Object[] {
                    nguoiThue.getCCCD(), nguoiThue.getHoTen(), nguoiThue.getSoDienThoai(),
                    nguoiThue.getGioiTinh(), nguoiThue.getNgaySinh()
                });
            }
            lamMoiForm();
        } catch (SQLException loi) {
            baoLoi(loi);
        }
    }

    private void chonDong() {
        int viTriDong = tblNguoiThue.getSelectedRow();
        if (viTriDong < 0 || viTriDong >= danhSachNguoiThue.size()) return;
        NguoiThue nguoiThue = danhSachNguoiThue.get(viTriDong);
        cccdBanDau = nguoiThue.getCCCD();
        txtCCCD.setText(nguoiThue.getCCCD());
        txtHoTen.setText(nguoiThue.getHoTen());
        txtSoDienThoai.setText(nguoiThue.getSoDienThoai());
        cboGioiTinh.setSelectedItem(nguoiThue.getGioiTinh());
        ganNgay(spnNgaySinh, nguoiThue.getNgaySinh());
    }

    private void luuDuLieu(boolean dangSua) {
        try {
            String cccd = txtCCCD.getText().trim();
            String hoTen = txtHoTen.getText().trim();
            String soDienThoai = txtSoDienThoai.getText().trim();
            if (cccd.length() != 12 || hoTen.isEmpty() || soDienThoai.length() != 10) {
                throw new IllegalArgumentException("Nhập CCCD 12 số, họ tên và số điện thoại 10 số.");
            }
            NguoiThue nguoiThue = new NguoiThue(cccd, hoTen, soDienThoai,
                    (String) cboGioiTinh.getSelectedItem(), docNgay(spnNgaySinh));
            if (dangSua && cccdBanDau == null) throw new IllegalArgumentException("Chọn người thuê cần sửa.");
            if (dangSua) nguoiThueDAO.sua(nguoiThue, cccdBanDau);
            else nguoiThueDAO.them(nguoiThue);
            napBang();
            JOptionPane.showMessageDialog(this, "Đã lưu dữ liệu.");
        } catch (Exception loi) {
            baoLoi(loi);
        }
    }

    private void xoaDong() {
        int viTriDong = tblNguoiThue.getSelectedRow();
        if (viTriDong < 0 || !xacNhanXoa("người thuê")) return;
        try {
            nguoiThueDAO.xoa(danhSachNguoiThue.get(viTriDong).getCCCD());
            napBang();
        } catch (SQLException loi) {
            if (loi.getErrorCode() == 1451) {
                baoLoi(new SQLException("Không thể xóa người thuê vì đang có dữ liệu liên quan."));
            } else {
                baoLoi(loi);
            }
        }
    }

    private void lamMoiForm() {
        tblNguoiThue.clearSelection();
        cccdBanDau = null;
        txtCCCD.setText("");
        txtHoTen.setText("");
        txtSoDienThoai.setText("");
        cboGioiTinh.setSelectedIndex(0);
        ganNgay(spnNgaySinh, LocalDate.now().minusYears(25));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JPanel pnlThongTin;
    private JLabel lblCCCD, lblHoTen, lblSoDienThoai, lblGioiTinh, lblNgaySinh, lblTimKiem;
    private JTextField txtCCCD, txtHoTen, txtSoDienThoai, txtTimKiem;
    private JComboBox<String> cboGioiTinh;
    private JSpinner spnNgaySinh;
    private JButton btnThem, btnSua, btnXoa, btnLamMoi, btnTim;
    private JTable tblNguoiThue;
    private JScrollPane scrNguoiThue;
    private DefaultTableModel modelBang;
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



