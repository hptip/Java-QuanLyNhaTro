package app.ui;

import app.dao.ViPhamNoiQuyDAO;
import app.model.ViPhamNoiQuy;
import app.dao.NguoiThueDAO;
import app.model.NguoiThue;
import app.dao.NoiQuyDAO;
import app.model.NoiQuy;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

public class ViPhamNoiQuyForm extends JPanel {
    private static final DateTimeFormatter DINH_DANG_NGAY =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private final ViPhamNoiQuyDAO dao = new ViPhamNoiQuyDAO();
    private final NguoiThueDAO nguoiThueDAO = new NguoiThueDAO();
    private final NoiQuyDAO noiQuyDAO = new NoiQuyDAO();
    private final Map<String, String> tenTheoCCCD = new HashMap<>();
    private List<ViPhamNoiQuy> danhSach = List.of();
    private ViPhamNoiQuy dongDaChon;
    private final DefaultTableModel modelBang;

    public ViPhamNoiQuyForm() {
        initComponents();
        modelBang = new DefaultTableModel(new String[]{
            "CCCD", "Tên người thuê", "Nội quy", "Ngày vi phạm", "Mô tả"
        }, 0) {
            @Override
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
        tblViPhamNoiQuy.setModel(modelBang);
        tblViPhamNoiQuy.getSelectionModel().addListSelectionListener(suKien -> {
            if (!suKien.getValueIsAdjusting()) {
                chonDong();
            }
        });
        cboCCCD.addActionListener(suKien -> capNhatTenNguoiThue());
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
            List<NguoiThue> danhSachNguoiThue = nguoiThueDAO.layTatCa();
            tenTheoCCCD.clear();
            cboCCCD.removeAllItems();
            for (NguoiThue nguoiThue : danhSachNguoiThue) {
                tenTheoCCCD.put(nguoiThue.getCCCD(), nguoiThue.getHoTen());
                cboCCCD.addItem(nguoiThue.getCCCD());
            }
            cboNoiQuy.removeAllItems();
            for (NoiQuy duLieu : noiQuyDAO.layTatCa()) {
                cboNoiQuy.addItem(duLieu);
            }
        } catch (SQLException loi) {
            baoLoi(loi);
            return;
        }
        napBang();
    }

    private void capNhatTenNguoiThue() {
        String cccd = (String) cboCCCD.getSelectedItem();
        txtTenNguoiThue.setText(tenTheoCCCD.getOrDefault(cccd, ""));
    }

    private void napBang() {
        try {
            danhSach = dao.timKiem(txtTimKiem.getText().trim());
            lamMoi();
            modelBang.setRowCount(0);
            java.util.Map<Integer, NoiQuy> tenNoiQuy = new java.util.HashMap<>();
            for (int i = 0; i < cboNoiQuy.getItemCount(); i++) {
                NoiQuy duLieu = cboNoiQuy.getItemAt(i);
                tenNoiQuy.put(duLieu.getMaNoiQuy(), duLieu);
            }
            for (ViPhamNoiQuy duLieu : danhSach) {
                modelBang.addRow(new Object[]{
                    duLieu.getCCCD(), tenTheoCCCD.getOrDefault(duLieu.getCCCD(), ""),
                    tenNoiQuy.get(duLieu.getMaNoiQuy()), duLieu.getNgayViPham().format(DINH_DANG_NGAY),
                    duLieu.getMoTa()
                });
            }
        } catch (SQLException loi) {
            baoLoi(loi);
        }
    }

    private void chonDong() {
        int dong = tblViPhamNoiQuy.getSelectedRow();
        if (dong < 0 || dong >= danhSach.size()) {
            return;
        }
        dongDaChon = danhSach.get(dong);
        cboCCCD.setSelectedIndex(-1);
        cboCCCD.setSelectedItem(dongDaChon.getCCCD());
        cboNoiQuy.setSelectedIndex(-1);
        for (int i = 0; i < cboNoiQuy.getItemCount(); i++) {
            NoiQuy duLieu = cboNoiQuy.getItemAt(i);
            if (duLieu.getMaNoiQuy() == dongDaChon.getMaNoiQuy()) {
                cboNoiQuy.setSelectedIndex(i);
                break;
            }
        }
        txtNgayViPham.setText(dongDaChon.getNgayViPham().format(DINH_DANG_NGAY));
        txtMoTa.setText(dongDaChon.getMoTa());
    }

    private ViPhamNoiQuy docForm() {
        ViPhamNoiQuy duLieu = new ViPhamNoiQuy();
        String cccd = (String) cboCCCD.getSelectedItem();
        if (cccd == null) {
            throw new IllegalArgumentException("Hãy chọn người thuê.");
        }
        duLieu.setCCCD(cccd);
        NoiQuy noiQuy = (NoiQuy) cboNoiQuy.getSelectedItem();
        if (noiQuy == null) {
            throw new IllegalArgumentException("Hãy chọn nội quy.");
        }
        duLieu.setMaNoiQuy(noiQuy.getMaNoiQuy());
        duLieu.setNgayViPham(LocalDate.parse(txtNgayViPham.getText().trim(), DINH_DANG_NGAY));
        String moTa = txtMoTa.getText().trim();
        if (moTa.isEmpty() || moTa.length() > 300) {
            throw new IllegalArgumentException("Mô tả cần từ 1 đến 300 ký tự.");
        }
        duLieu.setMoTa(moTa);
        return duLieu;
    }

    private void luu(boolean dangSua) {
        if (dangSua && dongDaChon == null) {
            JOptionPane.showMessageDialog(this, "Chọn dòng cần sửa.");
            return;
        }
        try {
            ViPhamNoiQuy duLieu = docForm();
            boolean daLuu;
            if (dangSua) {
                duLieu.setMaViPham(dongDaChon.getMaViPham());
                daLuu = dao.sua(duLieu);
            } else {
                daLuu = dao.them(duLieu);
            }
            if (!daLuu) {
                throw new SQLException("Không tìm thấy dòng cần lưu. Hãy làm mới danh sách.");
            }
            napBang();
        } catch (DateTimeParseException loi) {
            JOptionPane.showMessageDialog(this, "Ngày cần đúng định dạng dd/MM/yyyy.");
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
            if (!dao.xoa(dongDaChon.getMaViPham())) {
                throw new SQLException("Dòng đã bị xóa. Hãy làm mới danh sách.");
            }
            napBang();
        } catch (SQLException loi) {
            baoLoi(loi);
        }
    }

    private void lamMoi() {
        dongDaChon = null;
        tblViPhamNoiQuy.clearSelection();
        if (cboCCCD.getItemCount() > 0) {
            cboCCCD.setSelectedIndex(0);
        }
        if (cboNoiQuy.getItemCount() > 0) {
            cboNoiQuy.setSelectedIndex(0);
        }
        txtNgayViPham.setText(LocalDate.now().format(DINH_DANG_NGAY));
        txtMoTa.setText("");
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
        JOptionPane.showMessageDialog(this, thongBao, "Vi phạm nội quy", JOptionPane.ERROR_MESSAGE);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlThongTin = new javax.swing.JPanel();
        lblCCCD = new javax.swing.JLabel();
        cboCCCD = new javax.swing.JComboBox<>();
        lblTenNguoiThue = new javax.swing.JLabel();
        txtTenNguoiThue = new javax.swing.JTextField();
        lblMaNoiQuy = new javax.swing.JLabel();
        cboNoiQuy = new javax.swing.JComboBox<>();
        lblNgayViPham = new javax.swing.JLabel();
        txtNgayViPham = new javax.swing.JTextField();
        lblMoTa = new javax.swing.JLabel();
        txtMoTa = new javax.swing.JTextField();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTimKiem = new javax.swing.JLabel();
        txtTimKiem = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        scrViPhamNoiQuy = new javax.swing.JScrollPane();
        tblViPhamNoiQuy = new javax.swing.JTable();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setLayout(new java.awt.BorderLayout(8, 8));
        pnlThongTin.setBorder(javax.swing.BorderFactory.createTitledBorder("Vi phạm nội quy"));
        pnlThongTin.setPreferredSize(new java.awt.Dimension(805, 189));
        pnlThongTin.setLayout(null);

        lblCCCD.setText("CCCD");
        pnlThongTin.add(lblCCCD);
        lblCCCD.setBounds(15, 25, 154, 28);

        pnlThongTin.add(cboCCCD);
        cboCCCD.setBounds(170, 25, 224, 28);

        lblTenNguoiThue.setText("Tên người thuê");
        pnlThongTin.add(lblTenNguoiThue);
        lblTenNguoiThue.setBounds(405, 25, 154, 28);

        txtTenNguoiThue.setEditable(false);
        pnlThongTin.add(txtTenNguoiThue);
        txtTenNguoiThue.setBounds(560, 25, 224, 28);

        lblMaNoiQuy.setText("Nội quy");
        pnlThongTin.add(lblMaNoiQuy);
        lblMaNoiQuy.setBounds(15, 63, 154, 28);

        pnlThongTin.add(cboNoiQuy);
        cboNoiQuy.setBounds(170, 63, 224, 28);

        lblNgayViPham.setText("Ngày vi phạm (dd/MM/yyyy)");
        pnlThongTin.add(lblNgayViPham);
        lblNgayViPham.setBounds(405, 63, 154, 28);

        pnlThongTin.add(txtNgayViPham);
        txtNgayViPham.setBounds(560, 63, 224, 28);

        lblMoTa.setText("Mô tả");
        pnlThongTin.add(lblMoTa);
        lblMoTa.setBounds(15, 101, 154, 28);

        pnlThongTin.add(txtMoTa);
        txtMoTa.setBounds(170, 101, 614, 28);

        btnThem.setText("Thêm");
        pnlThongTin.add(btnThem);
        btnThem.setBounds(15, 144, 75, 28);

        btnSua.setText("Sửa");
        pnlThongTin.add(btnSua);
        btnSua.setBounds(97, 144, 75, 28);

        btnXoa.setText("Xóa");
        pnlThongTin.add(btnXoa);
        btnXoa.setBounds(179, 144, 75, 28);

        btnLamMoi.setText("Làm mới");
        pnlThongTin.add(btnLamMoi);
        btnLamMoi.setBounds(261, 144, 94, 28);

        lblTimKiem.setText("Tìm kiếm:");
        pnlThongTin.add(lblTimKiem);
        lblTimKiem.setBounds(405, 144, 70, 28);

        pnlThongTin.add(txtTimKiem);
        txtTimKiem.setBounds(480, 144, 225, 28);

        btnTim.setText("Tìm");
        pnlThongTin.add(btnTim);
        btnTim.setBounds(713, 144, 71, 28);

        add(pnlThongTin, java.awt.BorderLayout.NORTH);
        scrViPhamNoiQuy.setViewportView(tblViPhamNoiQuy);
        add(scrViPhamNoiQuy, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlThongTin;
    private javax.swing.JLabel lblCCCD;
    private javax.swing.JComboBox<String> cboCCCD;
    private javax.swing.JLabel lblTenNguoiThue;
    private javax.swing.JTextField txtTenNguoiThue;
    private javax.swing.JLabel lblMaNoiQuy;
    private javax.swing.JComboBox<NoiQuy> cboNoiQuy;
    private javax.swing.JLabel lblNgayViPham;
    private javax.swing.JTextField txtNgayViPham;
    private javax.swing.JLabel lblMoTa;
    private javax.swing.JTextField txtMoTa;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnXoa;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JLabel lblTimKiem;
    private javax.swing.JTextField txtTimKiem;
    private javax.swing.JButton btnTim;
    private javax.swing.JScrollPane scrViPhamNoiQuy;
    private javax.swing.JTable tblViPhamNoiQuy;
    // End of variables declaration//GEN-END:variables
}
