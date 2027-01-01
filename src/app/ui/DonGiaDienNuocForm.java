package app.ui;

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

public class DonGiaDienNuocForm extends JPanel {
    private static final DateTimeFormatter DINH_DANG_KY = DateTimeFormatter.ofPattern("MM/uuuu");
    private final DonGiaDienNuocDAO dao = new DonGiaDienNuocDAO();
    private List<DonGiaDienNuoc> danhSach = List.of();
    private DonGiaDienNuoc dongDaChon;
    private final DefaultTableModel modelBang;

    public DonGiaDienNuocForm() {
        initComponents();
        spnDonGiaDien.setModel(new javax.swing.SpinnerNumberModel(0, 0, 1000000000, 100));
        spnDonGiaNuoc.setModel(new javax.swing.SpinnerNumberModel(0, 0, 1000000000, 100));
        modelBang = new DefaultTableModel(new String[]{
            "Kỳ ghi (MM/yyyy)", "Giá điện (đ/kWh)", "Giá nước (đ/m³)"
        }, 0) {
            @Override
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
        tblDonGiaDienNuoc.setModel(modelBang);
        tblDonGiaDienNuoc.getSelectionModel().addListSelectionListener(suKien -> {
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
        napBang();
    }

    private void napBang() {
        try {
            danhSach = dao.timKiem(txtTimKiem.getText().trim());
            lamMoi();
            modelBang.setRowCount(0);
            for (DonGiaDienNuoc duLieu : danhSach) {
                modelBang.addRow(new Object[]{
                    duLieu.getKyGhi().format(DINH_DANG_KY), duLieu.getDonGiaDien(), duLieu.getDonGiaNuoc()
                });
            }
        } catch (SQLException loi) {
            baoLoi(loi);
        }
    }

    private void chonDong() {
        int dong = tblDonGiaDienNuoc.getSelectedRow();
        if (dong < 0 || dong >= danhSach.size()) {
            return;
        }
        dongDaChon = danhSach.get(dong);
        txtKyGhi.setText(dongDaChon.getKyGhi().format(DINH_DANG_KY));
        spnDonGiaDien.setValue(dongDaChon.getDonGiaDien().intValueExact());
        spnDonGiaNuoc.setValue(dongDaChon.getDonGiaNuoc().intValueExact());
    }

    private DonGiaDienNuoc docForm() {
        DonGiaDienNuoc duLieu = new DonGiaDienNuoc();
        duLieu.setKyGhi(YearMonth.parse(txtKyGhi.getText().trim(), DINH_DANG_KY).atDay(1));
        duLieu.setDonGiaDien(BigDecimal.valueOf(((Number) spnDonGiaDien.getValue()).longValue()));
        duLieu.setDonGiaNuoc(BigDecimal.valueOf(((Number) spnDonGiaNuoc.getValue()).longValue()));
        return duLieu;
    }

    private void luu(boolean dangSua) {
        if (dangSua && dongDaChon == null) {
            JOptionPane.showMessageDialog(this, "Chọn dòng cần sửa.");
            return;
        }
        try {
            spnDonGiaDien.commitEdit();
            spnDonGiaNuoc.commitEdit();
            DonGiaDienNuoc duLieu = docForm();
            boolean daLuu;
            if (dangSua) {
                duLieu.setMaDonGia(dongDaChon.getMaDonGia());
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
            if (!dao.xoa(dongDaChon.getMaDonGia())) {
                throw new SQLException("Dòng đã bị xóa. Hãy làm mới danh sách.");
            }
            napBang();
        } catch (SQLException loi) {
            baoLoi(loi);
        }
    }

    private void lamMoi() {
        dongDaChon = null;
        tblDonGiaDienNuoc.clearSelection();
        txtKyGhi.setText(YearMonth.now().format(DINH_DANG_KY));
        spnDonGiaDien.setValue(0);
        spnDonGiaNuoc.setValue(0);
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
        JOptionPane.showMessageDialog(this, thongBao, "Đơn giá điện nước", JOptionPane.ERROR_MESSAGE);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlThongTin = new javax.swing.JPanel();
        lblKyGhi = new javax.swing.JLabel();
        txtKyGhi = new javax.swing.JTextField();
        lblDonGiaDien = new javax.swing.JLabel();
        spnDonGiaDien = new javax.swing.JSpinner();
        lblDonGiaNuoc = new javax.swing.JLabel();
        spnDonGiaNuoc = new javax.swing.JSpinner();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTimKiem = new javax.swing.JLabel();
        txtTimKiem = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        scrDonGiaDienNuoc = new javax.swing.JScrollPane();
        tblDonGiaDienNuoc = new javax.swing.JTable();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setLayout(new java.awt.BorderLayout(8, 8));
        pnlThongTin.setBorder(javax.swing.BorderFactory.createTitledBorder("Đơn giá điện nước"));
        pnlThongTin.setPreferredSize(new java.awt.Dimension(805, 151));
        pnlThongTin.setLayout(null);

        lblKyGhi.setText("Kỳ ghi (MM/yyyy)");
        pnlThongTin.add(lblKyGhi);
        lblKyGhi.setBounds(15, 25, 154, 28);

        pnlThongTin.add(txtKyGhi);
        txtKyGhi.setBounds(170, 25, 224, 28);

        lblDonGiaDien.setText("Giá điện (đ/kWh)");
        pnlThongTin.add(lblDonGiaDien);
        lblDonGiaDien.setBounds(405, 25, 154, 28);

        pnlThongTin.add(spnDonGiaDien);
        spnDonGiaDien.setBounds(560, 25, 224, 28);

        lblDonGiaNuoc.setText("Giá nước (đ/m³)");
        pnlThongTin.add(lblDonGiaNuoc);
        lblDonGiaNuoc.setBounds(15, 63, 154, 28);

        pnlThongTin.add(spnDonGiaNuoc);
        spnDonGiaNuoc.setBounds(170, 63, 224, 28);

        btnThem.setText("Thêm");
        pnlThongTin.add(btnThem);
        btnThem.setBounds(15, 106, 75, 28);

        btnSua.setText("Sửa");
        pnlThongTin.add(btnSua);
        btnSua.setBounds(97, 106, 75, 28);

        btnXoa.setText("Xóa");
        pnlThongTin.add(btnXoa);
        btnXoa.setBounds(179, 106, 75, 28);

        btnLamMoi.setText("Làm mới");
        pnlThongTin.add(btnLamMoi);
        btnLamMoi.setBounds(261, 106, 94, 28);

        lblTimKiem.setText("Tìm kiếm:");
        pnlThongTin.add(lblTimKiem);
        lblTimKiem.setBounds(405, 106, 70, 28);

        pnlThongTin.add(txtTimKiem);
        txtTimKiem.setBounds(480, 106, 225, 28);

        btnTim.setText("Tìm");
        pnlThongTin.add(btnTim);
        btnTim.setBounds(713, 106, 71, 28);

        add(pnlThongTin, java.awt.BorderLayout.NORTH);
        scrDonGiaDienNuoc.setViewportView(tblDonGiaDienNuoc);
        add(scrDonGiaDienNuoc, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlThongTin;
    private javax.swing.JLabel lblKyGhi;
    private javax.swing.JTextField txtKyGhi;
    private javax.swing.JLabel lblDonGiaDien;
    private javax.swing.JSpinner spnDonGiaDien;
    private javax.swing.JLabel lblDonGiaNuoc;
    private javax.swing.JSpinner spnDonGiaNuoc;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnXoa;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JLabel lblTimKiem;
    private javax.swing.JTextField txtTimKiem;
    private javax.swing.JButton btnTim;
    private javax.swing.JScrollPane scrDonGiaDienNuoc;
    private javax.swing.JTable tblDonGiaDienNuoc;
    // End of variables declaration//GEN-END:variables
}
