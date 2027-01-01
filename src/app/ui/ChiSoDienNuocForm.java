package app.ui;

import app.dao.ChiSoDienNuocDAO;
import app.model.ChiSoDienNuoc;
import app.dao.PhongDAO;
import app.model.Phong;
import app.dao.DonGiaDienNuocDAO;
import app.model.DonGiaDienNuoc;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.YearMonth;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

public class ChiSoDienNuocForm extends JPanel {
    private static final DateTimeFormatter DINH_DANG_KY = DateTimeFormatter.ofPattern("MM/uuuu");
    private final ChiSoDienNuocDAO dao = new ChiSoDienNuocDAO();
    private final PhongDAO phongDAO = new PhongDAO();
    private final DonGiaDienNuocDAO donGiaDAO = new DonGiaDienNuocDAO();
    private List<ChiSoDienNuoc> danhSach = List.of();
    private ChiSoDienNuoc dongDaChon;
    private final DefaultTableModel modelBang;

    public ChiSoDienNuocForm() {
        initComponents();
        spnChiSoDienCu.setModel(new javax.swing.SpinnerNumberModel(0.0, 0.0, 99999999.99, 0.01));
        spnChiSoDienMoi.setModel(new javax.swing.SpinnerNumberModel(0.0, 0.0, 99999999.99, 0.01));
        spnChiSoNuocCu.setModel(new javax.swing.SpinnerNumberModel(0.0, 0.0, 99999999.99, 0.01));
        spnChiSoNuocMoi.setModel(new javax.swing.SpinnerNumberModel(0.0, 0.0, 99999999.99, 0.01));
        modelBang = new DefaultTableModel(new String[]{
            "Phòng", "Kỳ ghi (MM/yyyy)", "Điện cũ (kWh)", "Điện mới (kWh)", "Nước cũ (m³)", "Nước mới (m³)", "Ghi chú", "Tiền điện (đ)", "Tiền nước (đ)"
        }, 0) {
            @Override
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
        tblChiSoDienNuoc.setModel(modelBang);
        tblChiSoDienNuoc.getSelectionModel().addListSelectionListener(suKien -> {
            if (!suKien.getValueIsAdjusting()) {
                chonDong();
            }
        });
        btnThem.addActionListener(suKien -> luu(false));
        btnSua.addActionListener(suKien -> luu(true));
        btnXoa.addActionListener(suKien -> xoa());
        btnTim.addActionListener(suKien -> napBang());
        txtTimKiem.addActionListener(suKien -> napBang());
        btnLamMoi.addActionListener(suKien -> napLai());
        if (java.beans.Beans.isDesignTime()) {
            lamMoi();
        } else {
            napLai();
        }
    }

    private void napLai() {
        txtTimKiem.setText("");
        try {
            cboPhong.removeAllItems();
            for (Phong duLieu : phongDAO.layTatCa()) {
                cboPhong.addItem(duLieu);
            }
        } catch (SQLException loi) {
            baoLoi(loi);
            return;
        }
        napBang();
    }

    private void napBang() {
        try {
            danhSach = dao.timKiem(txtTimKiem.getText().trim());
            lamMoi();
            modelBang.setRowCount(0);
            java.util.Map<Integer, Phong> tenPhong = new java.util.HashMap<>();
            for (int i = 0; i < cboPhong.getItemCount(); i++) {
                Phong duLieu = cboPhong.getItemAt(i);
                tenPhong.put(duLieu.getTenPhong(), duLieu);
            }
            for (ChiSoDienNuoc duLieu : danhSach) {
                modelBang.addRow(new Object[]{
                    tenPhong.get(duLieu.getTenPhong()), duLieu.getKyGhi().format(DINH_DANG_KY), duLieu.getChiSoDienCu(),
                    duLieu.getChiSoDienMoi(), duLieu.getChiSoNuocCu(), duLieu.getChiSoNuocMoi(),
                    duLieu.getGhiChu(), duLieu.getTienDien(), duLieu.getTienNuoc()
                });
            }
        } catch (SQLException loi) {
            baoLoi(loi);
        }
    }

    private void chonDong() {
        int dong = tblChiSoDienNuoc.getSelectedRow();
        if (dong < 0 || dong >= danhSach.size()) {
            return;
        }
        dongDaChon = danhSach.get(dong);
        cboPhong.setSelectedIndex(-1);
        for (int i = 0; i < cboPhong.getItemCount(); i++) {
            Phong duLieu = cboPhong.getItemAt(i);
            if (duLieu.getTenPhong() == dongDaChon.getTenPhong()) {
                cboPhong.setSelectedIndex(i);
                break;
            }
        }
        txtKyGhi.setText(dongDaChon.getKyGhi().format(DINH_DANG_KY));
        spnChiSoDienCu.setValue(dongDaChon.getChiSoDienCu().doubleValue());
        spnChiSoDienMoi.setValue(dongDaChon.getChiSoDienMoi().doubleValue());
        spnChiSoNuocCu.setValue(dongDaChon.getChiSoNuocCu().doubleValue());
        spnChiSoNuocMoi.setValue(dongDaChon.getChiSoNuocMoi().doubleValue());
        txtGhiChu.setText(dongDaChon.getGhiChu());
    }

    private ChiSoDienNuoc docForm() {
        ChiSoDienNuoc duLieu = new ChiSoDienNuoc();
        Phong phong = (Phong) cboPhong.getSelectedItem();
        if (phong == null) {
            throw new IllegalArgumentException("Hãy chọn phòng.");
        }
        duLieu.setTenPhong(phong.getTenPhong());
        duLieu.setKyGhi(YearMonth.parse(txtKyGhi.getText().trim(), DINH_DANG_KY).atDay(1));
        duLieu.setChiSoDienCu(BigDecimal.valueOf(((Number) spnChiSoDienCu.getValue()).doubleValue()).setScale(2, java.math.RoundingMode.UNNECESSARY));
        duLieu.setChiSoDienMoi(BigDecimal.valueOf(((Number) spnChiSoDienMoi.getValue()).doubleValue()).setScale(2, java.math.RoundingMode.UNNECESSARY));
        duLieu.setChiSoNuocCu(BigDecimal.valueOf(((Number) spnChiSoNuocCu.getValue()).doubleValue()).setScale(2, java.math.RoundingMode.UNNECESSARY));
        duLieu.setChiSoNuocMoi(BigDecimal.valueOf(((Number) spnChiSoNuocMoi.getValue()).doubleValue()).setScale(2, java.math.RoundingMode.UNNECESSARY));
        String ghiChu = txtGhiChu.getText().trim();
        if (ghiChu.length() > 200) {
            throw new IllegalArgumentException("Ghi chú tối đa 200 ký tự.");
        }
        duLieu.setGhiChu(ghiChu);
        if (duLieu.getChiSoDienMoi().compareTo(duLieu.getChiSoDienCu()) < 0
                || duLieu.getChiSoNuocMoi().compareTo(duLieu.getChiSoNuocCu()) < 0) {
            throw new IllegalArgumentException("Chỉ số mới phải lớn hơn hoặc bằng chỉ số cũ.");
        }
        return duLieu;
    }

    private void luu(boolean dangSua) {
        if (dangSua && dongDaChon == null) {
            JOptionPane.showMessageDialog(this, "Chọn dòng cần sửa.");
            return;
        }
        try {
            spnChiSoDienCu.commitEdit();
            spnChiSoDienMoi.commitEdit();
            spnChiSoNuocCu.commitEdit();
            spnChiSoNuocMoi.commitEdit();
            ChiSoDienNuoc duLieu = docForm();
            DonGiaDienNuoc donGia = donGiaDAO.layTheoKy(duLieu.getKyGhi());
            if (donGia == null) {
                throw new IllegalArgumentException("Chưa có đơn giá điện nước cho kỳ này.");
            }
            duLieu.setDonGiaDien(donGia.getDonGiaDien());
            duLieu.setDonGiaNuoc(donGia.getDonGiaNuoc());
            boolean daLuu;
            if (dangSua) {
                duLieu.setMaChiSo(dongDaChon.getMaChiSo());
                daLuu = dao.sua(duLieu);
            } else {
                daLuu = dao.them(duLieu);
            }
            if (!daLuu) {
                throw new SQLException("Không tìm thấy dòng cần lưu. Hãy làm mới danh sách.");
            }
            napBang();
        } catch (DateTimeParseException loi) {
            JOptionPane.showMessageDialog(this, "Kỳ ghi cần đúng định dạng MM/yyyy.");
        } catch (java.text.ParseException | ArithmeticException loi) {
            JOptionPane.showMessageDialog(this, "Kiểm tra giá trị số đã nhập.");
        } catch (SQLException | IllegalArgumentException loi) {
            baoLoi(loi);
        }
    }

    private void xoa() {
        if (dongDaChon == null) {
            JOptionPane.showMessageDialog(this, "Chọn dòng cần xóa.");
            return;
        }
        int xacNhan = JOptionPane.showConfirmDialog(this, "Xóa dòng đã chọn?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (xacNhan != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (!dao.xoa(dongDaChon.getMaChiSo())) {
                throw new SQLException("Dòng đã bị xóa. Hãy làm mới danh sách.");
            }
            napBang();
        } catch (SQLException loi) {
            baoLoi(loi);
        }
    }

    private void lamMoi() {
        dongDaChon = null;
        tblChiSoDienNuoc.clearSelection();
        if (cboPhong.getItemCount() > 0) {
            cboPhong.setSelectedIndex(0);
        }
        txtKyGhi.setText(YearMonth.now().format(DINH_DANG_KY));
        spnChiSoDienCu.setValue(0.0);
        spnChiSoDienMoi.setValue(0.0);
        spnChiSoNuocCu.setValue(0.0);
        spnChiSoNuocMoi.setValue(0.0);
        txtGhiChu.setText("");
    }

    private void baoLoi(Exception loi) {
        String thongBao = loi.getMessage();
        if (loi instanceof SQLException) {
            SQLException loiSQL = (SQLException) loi;
            if (loiSQL.getErrorCode() == 1062) {
                thongBao = "Dữ liệu đã tồn tại. Kiểm tra lại thông tin bị trùng.";
            } else if (loiSQL.getErrorCode() == 1451) {
                thongBao = "Dữ liệu đang được sử dụng ở chức năng khác.";
            }
        }
        JOptionPane.showMessageDialog(this, thongBao, "Chỉ số điện nước", JOptionPane.ERROR_MESSAGE);
    }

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
