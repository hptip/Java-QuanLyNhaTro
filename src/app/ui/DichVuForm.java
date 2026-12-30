package app.ui;

import app.dao.DichVuDAO;
import app.model.DichVu;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.math.BigDecimal;
import java.sql.SQLException;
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
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

public class DichVuForm extends JPanel {
    private final DichVuDAO dichVuDAO = new DichVuDAO();
    private List<DichVu> danhSachDichVu = new ArrayList<>();
    private int maDichVuDangChon;

    public DichVuForm() {
        initComponents();
        spnDonGia.setModel(new SpinnerNumberModel(0.0, 0.0, 1_000_000_000.0, 10_000.0));
        modelBang = taoBang("Mã", "Tên dịch vụ", "Đơn vị tính", "Đơn giá", "Trạng thái");
        tblDichVu.setModel(modelBang);

        tblDichVu.getSelectionModel().addListSelectionListener(suKien -> {
            if (!suKien.getValueIsAdjusting()) {
                chonDong();
            }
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

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlThongTin = new JPanel(null);
        lblTenDichVu = new JLabel("Tên dịch vụ:");
        txtTenDichVu = new JTextField();
        lblDonViTinh = new JLabel("Đơn vị tính:");
        txtDonViTinh = new JTextField();
        lblDonGia = new JLabel("Đơn giá (đ):");
        spnDonGia = new JSpinner();
        lblTrangThai = new JLabel("Trạng thái:");
        cboTrangThai = new JComboBox<>(new String[] {"Đang phục vụ", "Ngừng phục vụ"});
        btnThem = new JButton("Thêm");
        btnSua = new JButton("Sửa");
        btnXoa = new JButton("Xóa");
        btnLamMoi = new JButton("Làm mới");
        lblTimKiem = new JLabel("Tìm dịch vụ:");
        txtTimKiem = new JTextField();
        btnTim = new JButton("Tìm");
        tblDichVu = new JTable();
        scrDichVu = new JScrollPane(tblDichVu);

        pnlThongTin.setBorder(BorderFactory.createTitledBorder("Thông tin dịch vụ"));
        pnlThongTin.setPreferredSize(new Dimension(850, 155));
        lblTenDichVu.setBounds(20, 25, 95, 30);
        txtTenDichVu.setBounds(120, 25, 260, 30);
        lblDonViTinh.setBounds(400, 25, 90, 30);
        txtDonViTinh.setBounds(495, 25, 260, 30);
        lblDonGia.setBounds(20, 65, 95, 30);
        spnDonGia.setBounds(120, 65, 260, 30);
        lblTrangThai.setBounds(400, 65, 90, 30);
        cboTrangThai.setBounds(495, 65, 260, 30);
        btnThem.setBounds(20, 108, 82, 28);
        btnSua.setBounds(108, 108, 82, 28);
        btnXoa.setBounds(196, 108, 82, 28);
        btnLamMoi.setBounds(284, 108, 92, 28);
        lblTimKiem.setBounds(400, 108, 90, 28);
        txtTimKiem.setBounds(495, 108, 220, 28);
        btnTim.setBounds(723, 108, 60, 28);

        pnlThongTin.add(lblTenDichVu);
        pnlThongTin.add(txtTenDichVu);
        pnlThongTin.add(lblDonViTinh);
        pnlThongTin.add(txtDonViTinh);
        pnlThongTin.add(lblDonGia);
        pnlThongTin.add(spnDonGia);
        pnlThongTin.add(lblTrangThai);
        pnlThongTin.add(cboTrangThai);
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
        add(scrDichVu, BorderLayout.CENTER);
    }//GEN-END:initComponents
    // </editor-fold>

    private void napBang() {
        try {
            danhSachDichVu = dichVuDAO.timKiem(txtTimKiem.getText().trim());
            modelBang.setRowCount(0);
            for (DichVu dichVu : danhSachDichVu) {
                modelBang.addRow(new Object[] {dichVu.getMaDichVu(), dichVu.getTenDichVu(),
                    dichVu.getDonViTinh(), dichVu.getDonGia(), dichVu.getTrangThai()});
            }
            lamMoiForm();
        } catch (SQLException loi) {
            baoLoi(loi);
        }
    }

    private void chonDong() {
        int dong = tblDichVu.getSelectedRow();
        if (dong < 0 || dong >= danhSachDichVu.size()) {
            return;
        }
        DichVu dichVu = danhSachDichVu.get(dong);
        maDichVuDangChon = dichVu.getMaDichVu();
        txtTenDichVu.setText(dichVu.getTenDichVu());
        txtDonViTinh.setText(dichVu.getDonViTinh());
        spnDonGia.setValue(dichVu.getDonGia().doubleValue());
        cboTrangThai.setSelectedItem(dichVu.getTrangThai());
    }

    private void luuDuLieu(boolean dangSua) {
        try {
            String ten = txtTenDichVu.getText().trim();
            String donVi = txtDonViTinh.getText().trim();
            if (ten.isEmpty() || donVi.isEmpty()) {
                throw new IllegalArgumentException("Nhập tên dịch vụ và đơn vị tính.");
            }
            if (dangSua && maDichVuDangChon <= 0) {
                throw new IllegalArgumentException("Chọn dịch vụ cần sửa.");
            }

            DichVu dichVu = new DichVu(maDichVuDangChon, ten, donVi,
                    BigDecimal.valueOf(((Number) spnDonGia.getValue()).doubleValue()),
                    (String) cboTrangThai.getSelectedItem());
            if (dangSua) {
                dichVuDAO.sua(dichVu);
            } else {
                dichVuDAO.them(dichVu);
            }
            napBang();
            JOptionPane.showMessageDialog(this, "Đã lưu dịch vụ.");
        } catch (Exception loi) {
            baoLoi(loi);
        }
    }

    private void lamMoiForm() {
        tblDichVu.clearSelection();
        maDichVuDangChon = 0;
        txtTenDichVu.setText("");
        txtDonViTinh.setText("");
        spnDonGia.setValue(0.0);
        cboTrangThai.setSelectedIndex(0);
    }

    private void xoaDong() {
        if (maDichVuDangChon <= 0) {
            JOptionPane.showMessageDialog(this, "Chọn dịch vụ cần xóa.",
                    "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int luaChon = JOptionPane.showConfirmDialog(this,
                "Xóa dịch vụ đã chọn?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (luaChon != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dichVuDAO.xoa(maDichVuDangChon);
            napBang();
        } catch (java.sql.SQLIntegrityConstraintViolationException loi) {
            JOptionPane.showMessageDialog(this,
                    "Dịch vụ đã có lịch sử sử dụng nên không thể xóa."
                    + " Hãy chuyển trạng thái sang Ngừng phục vụ.",
                    "Không thể xóa", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException loi) {
            baoLoi(loi);
        }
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
            thongDiep = "Tên dịch vụ đã tồn tại hoặc dịch vụ đang được sử dụng.";
        }
        JOptionPane.showMessageDialog(this, thongDiep, "Thông báo", JOptionPane.ERROR_MESSAGE);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JButton btnLamMoi;
    private JButton btnSua;
    private JButton btnThem;
    private JButton btnTim;
    private JButton btnXoa;
    private JComboBox<String> cboTrangThai;
    private JLabel lblDonGia;
    private JLabel lblDonViTinh;
    private JLabel lblTenDichVu;
    private JLabel lblTimKiem;
    private JLabel lblTrangThai;
    private DefaultTableModel modelBang;
    private JPanel pnlThongTin;
    private JScrollPane scrDichVu;
    private JSpinner spnDonGia;
    private JTable tblDichVu;
    private JTextField txtDonViTinh;
    private JTextField txtTenDichVu;
    private JTextField txtTimKiem;
    // End of variables declaration//GEN-END:variables
}
