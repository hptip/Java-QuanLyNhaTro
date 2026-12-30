package app.ui;

import app.dao.DichVuDAO;
import app.dao.PhongDAO;
import app.dao.SuDungDichVuDAO;
import app.model.DichVu;
import app.model.Phong;
import app.model.SuDungDichVu;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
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
import javax.swing.SpinnerNumberModel;
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;

public class SuDungDichVuForm extends JPanel {
    private final SuDungDichVuDAO suDungDichVuDAO = new SuDungDichVuDAO();
    private final PhongDAO phongDAO = new PhongDAO();
    private final DichVuDAO dichVuDAO = new DichVuDAO();
    private List<SuDungDichVu> danhSachSuDung = new ArrayList<>();
    private int maSuDungDangChon;
    private int maDichVuBanDau;
    private BigDecimal donGiaBanDau;
    private String donViTinhBanDau;

    public SuDungDichVuForm() {
        initComponents();
        spnNgaySuDung.setModel(new SpinnerDateModel());
        spnNgaySuDung.setEditor(new JSpinner.DateEditor(spnNgaySuDung, "yyyy-MM-dd"));
        spnSoLuong.setModel(new SpinnerNumberModel(1.0, 0.01, 1_000_000.0, 1.0));
        spnDonGia.setModel(new SpinnerNumberModel(0.0, 0.0, 1_000_000_000.0, 1.0));
        spnDonGia.setEnabled(false);
        modelBang = taoBang("Mã", "Phòng", "Dịch vụ / đơn vị", "Ngày dùng", "Số lượng",
                "Đơn giá áp dụng", "Thành tiền");
        tblSuDung.setModel(modelBang);

        cboDichVu.addActionListener(suKien -> capNhatDonGia());
        tblSuDung.getSelectionModel().addListSelectionListener(suKien -> {
            if (!suKien.getValueIsAdjusting()) {
                chonDong();
            }
        });
        btnThem.addActionListener(suKien -> luuDuLieu(false));
        btnSua.addActionListener(suKien -> luuDuLieu(true));
        btnXoa.addActionListener(suKien -> xoaDong());
        btnLamMoi.addActionListener(suKien -> {
            txtTimKiem.setText("");
            napDanhSachPhong();
            napDanhSachDichVu();
            napBang();
        });
        btnTim.addActionListener(suKien -> napBang());
        txtTimKiem.addActionListener(suKien -> napBang());

        if (java.beans.Beans.isDesignTime()) {
            return;
        }
        napDanhSachPhong();
        napDanhSachDichVu();
        napBang();
    }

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

    private void napDanhSachPhong() {
        try {
            cboPhong.removeAllItems();
            for (Phong phong : phongDAO.layTatCa()) {
                cboPhong.addItem(phong);
            }
        } catch (SQLException loi) {
            baoLoi(loi);
        }
    }

    private void napDanhSachDichVu() {
        try {
            cboDichVu.removeAllItems();
            for (DichVu dichVu : dichVuDAO.layTatCa()) {
                cboDichVu.addItem(dichVu);
            }
            capNhatDonGia();
        } catch (SQLException loi) {
            baoLoi(loi);
        }
    }

    private void capNhatDonGia() {
        DichVu dichVu = (DichVu) cboDichVu.getSelectedItem();
        if (dichVu == null) {
            spnDonGia.setValue(0.0);
        } else if (maSuDungDangChon > 0 && dichVu.getMaDichVu() == maDichVuBanDau) {
            spnDonGia.setValue(donGiaBanDau.doubleValue());
        } else {
            spnDonGia.setValue(dichVu.getDonGia().doubleValue());
        }
    }

    private void napBang() {
        try {
            danhSachSuDung = suDungDichVuDAO.timKiem(txtTimKiem.getText().trim());
            modelBang.setRowCount(0);
            for (SuDungDichVu suDung : danhSachSuDung) {
                BigDecimal thanhTien = suDung.getSoLuong().multiply(suDung.getDonGiaApDung());
                modelBang.addRow(new Object[] {suDung.getMaSuDung(), suDung.getTenPhong(),
                    suDung.getTenDichVu() + " (" + suDung.getDonViTinh() + ")",
                    suDung.getNgaySuDung(), suDung.getSoLuong(),
                    suDung.getDonGiaApDung(), thanhTien});
            }
            lamMoiForm();
        } catch (SQLException loi) {
            baoLoi(loi);
        }
    }

    private void chonDong() {
        int dong = tblSuDung.getSelectedRow();
        if (dong < 0 || dong >= danhSachSuDung.size()) {
            return;
        }
        SuDungDichVu suDung = danhSachSuDung.get(dong);
        maSuDungDangChon = suDung.getMaSuDung();
        maDichVuBanDau = suDung.getMaDichVu();
        donGiaBanDau = suDung.getDonGiaApDung();
        donViTinhBanDau = suDung.getDonViTinh();
        for (int i = 0; i < cboPhong.getItemCount(); i++) {
            if (cboPhong.getItemAt(i).getTenPhong() == suDung.getTenPhong()) {
                cboPhong.setSelectedIndex(i);
                break;
            }
        }
        for (int i = 0; i < cboDichVu.getItemCount(); i++) {
            if (cboDichVu.getItemAt(i).getMaDichVu() == maDichVuBanDau) {
                cboDichVu.setSelectedIndex(i);
                break;
            }
        }
        spnNgaySuDung.setValue(Date.from(suDung.getNgaySuDung()
                .atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()));
        spnSoLuong.setValue(suDung.getSoLuong().doubleValue());
        spnDonGia.setValue(donGiaBanDau.doubleValue());
    }

    private void luuDuLieu(boolean dangSua) {
        try {
            Phong phong = (Phong) cboPhong.getSelectedItem();
            DichVu dichVu = (DichVu) cboDichVu.getSelectedItem();
            if (phong == null || dichVu == null) {
                throw new IllegalArgumentException("Cần có phòng và dịch vụ trước.");
            }
            if (!"Đang phục vụ".equals(dichVu.getTrangThai())
                    && (!dangSua || dichVu.getMaDichVu() != maDichVuBanDau)) {
                throw new IllegalArgumentException("Không thể ghi lượt mới cho dịch vụ đã ngừng phục vụ.");
            }
            if (dangSua && maSuDungDangChon <= 0) {
                throw new IllegalArgumentException("Chọn lượt sử dụng cần sửa.");
            }

            LocalDate ngay = ((Date) spnNgaySuDung.getValue()).toInstant()
                    .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
            BigDecimal soLuong = BigDecimal.valueOf(
                    ((Number) spnSoLuong.getValue()).doubleValue());
            BigDecimal donGia = dangSua && dichVu.getMaDichVu() == maDichVuBanDau
                    ? donGiaBanDau : dichVu.getDonGia();
            String donViTinh = dangSua && dichVu.getMaDichVu() == maDichVuBanDau
                    ? donViTinhBanDau : dichVu.getDonViTinh();

            SuDungDichVu suDung = new SuDungDichVu();
            suDung.setMaSuDung(maSuDungDangChon);
            suDung.setTenPhong(phong.getTenPhong());
            suDung.setMaDichVu(dichVu.getMaDichVu());
            suDung.setNgaySuDung(ngay);
            suDung.setSoLuong(soLuong);
            suDung.setDonGiaApDung(donGia);
            suDung.setDonViTinh(donViTinh);
            if (dangSua) {
                suDungDichVuDAO.sua(suDung);
            } else {
                suDungDichVuDAO.them(suDung);
            }
            napBang();
            JOptionPane.showMessageDialog(this, "Đã lưu lượt sử dụng dịch vụ.");
        } catch (Exception loi) {
            baoLoi(loi);
        }
    }

    private void xoaDong() {
        int dong = tblSuDung.getSelectedRow();
        if (dong < 0) {
            return;
        }
        int luaChon = JOptionPane.showConfirmDialog(this,
                "Xóa lượt sử dụng dịch vụ đã chọn?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (luaChon != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            suDungDichVuDAO.xoa(danhSachSuDung.get(dong).getMaSuDung());
            napBang();
        } catch (SQLException loi) {
            baoLoi(loi);
        }
    }

    private void lamMoiForm() {
        tblSuDung.clearSelection();
        maSuDungDangChon = 0;
        maDichVuBanDau = 0;
        donGiaBanDau = BigDecimal.ZERO;
        donViTinhBanDau = null;
        if (cboPhong.getItemCount() > 0) {
            cboPhong.setSelectedIndex(0);
        }
        if (cboDichVu.getItemCount() > 0) {
            cboDichVu.setSelectedIndex(0);
        }
        spnNgaySuDung.setValue(new Date());
        spnSoLuong.setValue(1.0);
        capNhatDonGia();
    }

    private DefaultTableModel taoBang(String... tenCot) {
        return new DefaultTableModel(tenCot, 0) {
            @Override
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
    }

    private void baoLoi(Exception loi) {
        String thongDiep = loi.getMessage() == null ? "Thao tác không thành công." : loi.getMessage();
        if (loi instanceof java.sql.SQLIntegrityConstraintViolationException) {
            thongDiep = "Phòng hoặc dịch vụ không hợp lệ; kiểm tra dữ liệu liên kết.";
        }
        JOptionPane.showMessageDialog(this, thongDiep, "Thông báo", JOptionPane.ERROR_MESSAGE);
    }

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
