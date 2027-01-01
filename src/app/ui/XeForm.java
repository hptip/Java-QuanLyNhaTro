package app.ui;

import app.dao.XeDAO;
import app.model.Xe;
import app.dao.NguoiThueDAO;
import app.model.NguoiThue;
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

public class XeForm extends JPanel {
    private static final DateTimeFormatter DINH_DANG_NGAY =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private final XeDAO dao = new XeDAO();
    private final NguoiThueDAO nguoiThueDAO = new NguoiThueDAO();
    private final Map<String, String> tenTheoCCCD = new HashMap<>();
    private List<Xe> danhSach = List.of();
    private Xe dongDaChon;
    private final DefaultTableModel modelBang;

    public XeForm() {
        initComponents();
        modelBang = new DefaultTableModel(new String[]{
            "CCCD", "Tên người thuê", "Biển số", "Loại xe", "Ngày đăng ký", "Ghi chú"
        }, 0) {
            @Override
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
        tblXe.setModel(modelBang);
        tblXe.getSelectionModel().addListSelectionListener(suKien -> {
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
            for (Xe duLieu : danhSach) {
                modelBang.addRow(new Object[]{
                    duLieu.getCCCD(), tenTheoCCCD.getOrDefault(duLieu.getCCCD(), ""),
                    duLieu.getBienSo(), duLieu.getLoaiXe(),
                    duLieu.getNgayDangKy().format(DINH_DANG_NGAY), duLieu.getGhiChu()
                });
            }
        } catch (SQLException loi) {
            baoLoi(loi);
        }
    }

    private void chonDong() {
        int dong = tblXe.getSelectedRow();
        if (dong < 0 || dong >= danhSach.size()) {
            return;
        }
        dongDaChon = danhSach.get(dong);
        cboCCCD.setSelectedIndex(-1);
        cboCCCD.setSelectedItem(dongDaChon.getCCCD());
        txtBienSo.setText(dongDaChon.getBienSo());
        txtLoaiXe.setText(dongDaChon.getLoaiXe());
        txtNgayDangKy.setText(dongDaChon.getNgayDangKy().format(DINH_DANG_NGAY));
        txtGhiChu.setText(dongDaChon.getGhiChu());
    }

    private Xe docForm() {
        Xe duLieu = new Xe();
        String cccd = (String) cboCCCD.getSelectedItem();
        if (cccd == null) {
            throw new IllegalArgumentException("Hãy chọn người thuê.");
        }
        duLieu.setCCCD(cccd);
        String bienSo = txtBienSo.getText().trim();
        if (bienSo.isEmpty() || bienSo.length() > 20) {
            throw new IllegalArgumentException("Biển số cần từ 1 đến 20 ký tự.");
        }
        duLieu.setBienSo(bienSo.toUpperCase(java.util.Locale.ROOT));
        String loaiXe = txtLoaiXe.getText().trim();
        if (loaiXe.isEmpty() || loaiXe.length() > 40) {
            throw new IllegalArgumentException("Loại xe cần từ 1 đến 40 ký tự.");
        }
        duLieu.setLoaiXe(loaiXe);
        duLieu.setNgayDangKy(LocalDate.parse(txtNgayDangKy.getText().trim(), DINH_DANG_NGAY));
        String ghiChu = txtGhiChu.getText().trim();
        if (ghiChu.length() > 200) {
            throw new IllegalArgumentException("Ghi chú tối đa 200 ký tự.");
        }
        duLieu.setGhiChu(ghiChu);
        return duLieu;
    }

    private void luu(boolean dangSua) {
        if (dangSua && dongDaChon == null) {
            JOptionPane.showMessageDialog(this, "Chọn dòng cần sửa.");
            return;
        }
        try {
            Xe duLieu = docForm();
            boolean daLuu;
            if (dangSua) {
                duLieu.setMaXe(dongDaChon.getMaXe());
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
            if (!dao.xoa(dongDaChon.getMaXe())) {
                throw new SQLException("Dòng đã bị xóa. Hãy làm mới danh sách.");
            }
            napBang();
        } catch (SQLException loi) {
            baoLoi(loi);
        }
    }

    private void lamMoi() {
        dongDaChon = null;
        tblXe.clearSelection();
        if (cboCCCD.getItemCount() > 0) {
            cboCCCD.setSelectedIndex(0);
        }
        txtBienSo.setText("");
        txtLoaiXe.setText("");
        txtNgayDangKy.setText(LocalDate.now().format(DINH_DANG_NGAY));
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
        JOptionPane.showMessageDialog(this, thongBao, "Xe", JOptionPane.ERROR_MESSAGE);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlThongTin = new javax.swing.JPanel();
        lblCCCD = new javax.swing.JLabel();
        cboCCCD = new javax.swing.JComboBox<>();
        lblTenNguoiThue = new javax.swing.JLabel();
        txtTenNguoiThue = new javax.swing.JTextField();
        lblBienSo = new javax.swing.JLabel();
        txtBienSo = new javax.swing.JTextField();
        lblLoaiXe = new javax.swing.JLabel();
        txtLoaiXe = new javax.swing.JTextField();
        lblNgayDangKy = new javax.swing.JLabel();
        txtNgayDangKy = new javax.swing.JTextField();
        lblGhiChu = new javax.swing.JLabel();
        txtGhiChu = new javax.swing.JTextField();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTimKiem = new javax.swing.JLabel();
        txtTimKiem = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        scrXe = new javax.swing.JScrollPane();
        tblXe = new javax.swing.JTable();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setLayout(new java.awt.BorderLayout(8, 8));
        pnlThongTin.setBorder(javax.swing.BorderFactory.createTitledBorder("Xe"));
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

        lblBienSo.setText("Biển số");
        pnlThongTin.add(lblBienSo);
        lblBienSo.setBounds(15, 63, 154, 28);

        pnlThongTin.add(txtBienSo);
        txtBienSo.setBounds(170, 63, 224, 28);

        lblLoaiXe.setText("Loại xe");
        pnlThongTin.add(lblLoaiXe);
        lblLoaiXe.setBounds(405, 63, 154, 28);

        pnlThongTin.add(txtLoaiXe);
        txtLoaiXe.setBounds(560, 63, 224, 28);

        lblNgayDangKy.setText("Ngày đăng ký (dd/MM/yyyy)");
        pnlThongTin.add(lblNgayDangKy);
        lblNgayDangKy.setBounds(15, 101, 154, 28);

        pnlThongTin.add(txtNgayDangKy);
        txtNgayDangKy.setBounds(170, 101, 224, 28);

        lblGhiChu.setText("Ghi chú");
        pnlThongTin.add(lblGhiChu);
        lblGhiChu.setBounds(405, 101, 154, 28);

        pnlThongTin.add(txtGhiChu);
        txtGhiChu.setBounds(560, 101, 224, 28);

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
        scrXe.setViewportView(tblXe);
        add(scrXe, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlThongTin;
    private javax.swing.JLabel lblCCCD;
    private javax.swing.JComboBox<String> cboCCCD;
    private javax.swing.JLabel lblTenNguoiThue;
    private javax.swing.JTextField txtTenNguoiThue;
    private javax.swing.JLabel lblBienSo;
    private javax.swing.JTextField txtBienSo;
    private javax.swing.JLabel lblLoaiXe;
    private javax.swing.JTextField txtLoaiXe;
    private javax.swing.JLabel lblNgayDangKy;
    private javax.swing.JTextField txtNgayDangKy;
    private javax.swing.JLabel lblGhiChu;
    private javax.swing.JTextField txtGhiChu;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnXoa;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JLabel lblTimKiem;
    private javax.swing.JTextField txtTimKiem;
    private javax.swing.JButton btnTim;
    private javax.swing.JScrollPane scrXe;
    private javax.swing.JTable tblXe;
    // End of variables declaration//GEN-END:variables
}
