package app.ui;

import app.dao.NhaCungCapDAO;
import app.model.NhaCungCap;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

public class NhaCungCapForm extends JPanel {
    private final NhaCungCapDAO dao = new NhaCungCapDAO();
    private List<NhaCungCap> danhSach = List.of();
    private NhaCungCap dongDaChon;
    private final DefaultTableModel modelBang;

    public NhaCungCapForm() {
        initComponents();
        modelBang = new DefaultTableModel(new String[]{
            "Tên nhà cung cấp", "Loại dịch vụ", "Số điện thoại", "Địa chỉ", "Trạng thái", "Ghi chú"
        }, 0) {
            @Override
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
        tblNhaCungCap.setModel(modelBang);
        tblNhaCungCap.getSelectionModel().addListSelectionListener(suKien -> {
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
            for (NhaCungCap duLieu : danhSach) {
                modelBang.addRow(new Object[]{
                    duLieu.getTenNhaCungCap(), duLieu.getLoaiDichVu(), duLieu.getSoDienThoai(),
                    duLieu.getDiaChi(), duLieu.getTrangThai(), duLieu.getGhiChu()
                });
            }
        } catch (SQLException loi) {
            baoLoi(loi);
        }
    }

    private void chonDong() {
        int dong = tblNhaCungCap.getSelectedRow();
        if (dong < 0 || dong >= danhSach.size()) {
            return;
        }
        dongDaChon = danhSach.get(dong);
        txtTenNhaCungCap.setText(dongDaChon.getTenNhaCungCap());
        txtLoaiDichVu.setText(dongDaChon.getLoaiDichVu());
        txtSoDienThoai.setText(dongDaChon.getSoDienThoai());
        txtDiaChi.setText(dongDaChon.getDiaChi());
        cboTrangThai.setSelectedItem(dongDaChon.getTrangThai());
        txtGhiChu.setText(dongDaChon.getGhiChu());
    }

    private NhaCungCap docForm() {
        NhaCungCap duLieu = new NhaCungCap();
        String tenNhaCungCap = txtTenNhaCungCap.getText().trim();
        if (tenNhaCungCap.isEmpty() || tenNhaCungCap.length() > 100) {
            throw new IllegalArgumentException("Tên nhà cung cấp cần từ 1 đến 100 ký tự.");
        }
        duLieu.setTenNhaCungCap(tenNhaCungCap);
        String loaiDichVu = txtLoaiDichVu.getText().trim();
        if (loaiDichVu.isEmpty() || loaiDichVu.length() > 50) {
            throw new IllegalArgumentException("Loại dịch vụ cần từ 1 đến 50 ký tự.");
        }
        duLieu.setLoaiDichVu(loaiDichVu);
        String soDienThoai = txtSoDienThoai.getText().trim();
        if (!soDienThoai.matches("\\d{10}")) {
            throw new IllegalArgumentException("Số điện thoại cần có 10 chữ số.");
        }
        duLieu.setSoDienThoai(soDienThoai);
        String diaChi = txtDiaChi.getText().trim();
        if (diaChi.length() > 200) {
            throw new IllegalArgumentException("Địa chỉ tối đa 200 ký tự.");
        }
        duLieu.setDiaChi(diaChi);
        duLieu.setTrangThai((String) cboTrangThai.getSelectedItem());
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
            NhaCungCap duLieu = docForm();
            boolean daLuu;
            if (dangSua) {
                duLieu.setMaNhaCungCap(dongDaChon.getMaNhaCungCap());
                daLuu = dao.sua(duLieu);
            } else {
                daLuu = dao.them(duLieu);
            }
            if (!daLuu) {
                throw new SQLException("Không tìm thấy dòng cần lưu. Hãy làm mới danh sách.");
            }
            napBang();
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
            if (!dao.xoa(dongDaChon.getMaNhaCungCap())) {
                throw new SQLException("Dòng đã bị xóa. Hãy làm mới danh sách.");
            }
            napBang();
        } catch (SQLException loi) {
            baoLoi(loi);
        }
    }

    private void lamMoi() {
        dongDaChon = null;
        tblNhaCungCap.clearSelection();
        txtTenNhaCungCap.setText("");
        txtLoaiDichVu.setText("");
        txtSoDienThoai.setText("");
        txtDiaChi.setText("");
        if (cboTrangThai.getItemCount() > 0) {
            cboTrangThai.setSelectedIndex(0);
        }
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
        JOptionPane.showMessageDialog(this, thongBao, "Nhà cung cấp", JOptionPane.ERROR_MESSAGE);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlThongTin = new javax.swing.JPanel();
        lblTenNhaCungCap = new javax.swing.JLabel();
        txtTenNhaCungCap = new javax.swing.JTextField();
        lblLoaiDichVu = new javax.swing.JLabel();
        txtLoaiDichVu = new javax.swing.JTextField();
        lblSoDienThoai = new javax.swing.JLabel();
        txtSoDienThoai = new javax.swing.JTextField();
        lblDiaChi = new javax.swing.JLabel();
        txtDiaChi = new javax.swing.JTextField();
        lblTrangThai = new javax.swing.JLabel();
        cboTrangThai = new javax.swing.JComboBox<>();
        lblGhiChu = new javax.swing.JLabel();
        txtGhiChu = new javax.swing.JTextField();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTimKiem = new javax.swing.JLabel();
        txtTimKiem = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        scrNhaCungCap = new javax.swing.JScrollPane();
        tblNhaCungCap = new javax.swing.JTable();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setLayout(new java.awt.BorderLayout(8, 8));
        pnlThongTin.setBorder(javax.swing.BorderFactory.createTitledBorder("Nhà cung cấp"));
        pnlThongTin.setPreferredSize(new java.awt.Dimension(805, 189));
        pnlThongTin.setLayout(null);

        lblTenNhaCungCap.setText("Tên nhà cung cấp");
        pnlThongTin.add(lblTenNhaCungCap);
        lblTenNhaCungCap.setBounds(15, 25, 154, 28);

        pnlThongTin.add(txtTenNhaCungCap);
        txtTenNhaCungCap.setBounds(170, 25, 224, 28);

        lblLoaiDichVu.setText("Loại dịch vụ");
        pnlThongTin.add(lblLoaiDichVu);
        lblLoaiDichVu.setBounds(405, 25, 154, 28);

        pnlThongTin.add(txtLoaiDichVu);
        txtLoaiDichVu.setBounds(560, 25, 224, 28);

        lblSoDienThoai.setText("Số điện thoại");
        pnlThongTin.add(lblSoDienThoai);
        lblSoDienThoai.setBounds(15, 63, 154, 28);

        pnlThongTin.add(txtSoDienThoai);
        txtSoDienThoai.setBounds(170, 63, 224, 28);

        lblDiaChi.setText("Địa chỉ");
        pnlThongTin.add(lblDiaChi);
        lblDiaChi.setBounds(405, 63, 154, 28);

        pnlThongTin.add(txtDiaChi);
        txtDiaChi.setBounds(560, 63, 224, 28);

        lblTrangThai.setText("Trạng thái");
        pnlThongTin.add(lblTrangThai);
        lblTrangThai.setBounds(15, 101, 154, 28);

        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Đang hoạt động", "Ngừng hoạt động"}));
        pnlThongTin.add(cboTrangThai);
        cboTrangThai.setBounds(170, 101, 224, 28);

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
        scrNhaCungCap.setViewportView(tblNhaCungCap);
        add(scrNhaCungCap, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlThongTin;
    private javax.swing.JLabel lblTenNhaCungCap;
    private javax.swing.JTextField txtTenNhaCungCap;
    private javax.swing.JLabel lblLoaiDichVu;
    private javax.swing.JTextField txtLoaiDichVu;
    private javax.swing.JLabel lblSoDienThoai;
    private javax.swing.JTextField txtSoDienThoai;
    private javax.swing.JLabel lblDiaChi;
    private javax.swing.JTextField txtDiaChi;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JLabel lblGhiChu;
    private javax.swing.JTextField txtGhiChu;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnXoa;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JLabel lblTimKiem;
    private javax.swing.JTextField txtTimKiem;
    private javax.swing.JButton btnTim;
    private javax.swing.JScrollPane scrNhaCungCap;
    private javax.swing.JTable tblNhaCungCap;
    // End of variables declaration//GEN-END:variables
}
