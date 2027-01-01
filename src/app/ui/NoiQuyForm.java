package app.ui;

import app.dao.NoiQuyDAO;
import app.model.NoiQuy;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

public class NoiQuyForm extends JPanel {
    private static final DateTimeFormatter DINH_DANG_NGAY =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private final NoiQuyDAO dao = new NoiQuyDAO();
    private List<NoiQuy> danhSach = List.of();
    private NoiQuy dongDaChon;
    private final DefaultTableModel modelBang;

    public NoiQuyForm() {
        initComponents();
        modelBang = new DefaultTableModel(new String[]{
            "Tên nội quy", "Nội dung", "Ngày ban hành", "Trạng thái"
        }, 0) {
            @Override
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
        tblNoiQuy.setModel(modelBang);
        tblNoiQuy.getSelectionModel().addListSelectionListener(suKien -> {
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
            for (NoiQuy duLieu : danhSach) {
                modelBang.addRow(new Object[]{
                    duLieu.getTenNoiQuy(), duLieu.getNoiDung(), duLieu.getNgayBanHanh().format(DINH_DANG_NGAY),
                    duLieu.getTrangThai()
                });
            }
        } catch (SQLException loi) {
            baoLoi(loi);
        }
    }

    private void chonDong() {
        int dong = tblNoiQuy.getSelectedRow();
        if (dong < 0 || dong >= danhSach.size()) {
            return;
        }
        dongDaChon = danhSach.get(dong);
        txtTenNoiQuy.setText(dongDaChon.getTenNoiQuy());
        txtNoiDung.setText(dongDaChon.getNoiDung());
        txtNgayBanHanh.setText(dongDaChon.getNgayBanHanh().format(DINH_DANG_NGAY));
        cboTrangThai.setSelectedItem(dongDaChon.getTrangThai());
    }

    private NoiQuy docForm() {
        NoiQuy duLieu = new NoiQuy();
        String tenNoiQuy = txtTenNoiQuy.getText().trim();
        if (tenNoiQuy.isEmpty() || tenNoiQuy.length() > 100) {
            throw new IllegalArgumentException("Tên nội quy cần từ 1 đến 100 ký tự.");
        }
        duLieu.setTenNoiQuy(tenNoiQuy);
        String noiDung = txtNoiDung.getText().trim();
        if (noiDung.isEmpty() || noiDung.length() > 500) {
            throw new IllegalArgumentException("Nội dung cần từ 1 đến 500 ký tự.");
        }
        duLieu.setNoiDung(noiDung);
        duLieu.setNgayBanHanh(LocalDate.parse(txtNgayBanHanh.getText().trim(), DINH_DANG_NGAY));
        duLieu.setTrangThai((String) cboTrangThai.getSelectedItem());
        return duLieu;
    }

    private void luu(boolean dangSua) {
        if (dangSua && dongDaChon == null) {
            JOptionPane.showMessageDialog(this, "Chọn dòng cần sửa.");
            return;
        }
        try {
            NoiQuy duLieu = docForm();
            boolean daLuu;
            if (dangSua) {
                duLieu.setMaNoiQuy(dongDaChon.getMaNoiQuy());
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
            if (!dao.xoa(dongDaChon.getMaNoiQuy())) {
                throw new SQLException("Dòng đã bị xóa. Hãy làm mới danh sách.");
            }
            napBang();
        } catch (SQLException loi) {
            baoLoi(loi);
        }
    }

    private void lamMoi() {
        dongDaChon = null;
        tblNoiQuy.clearSelection();
        txtTenNoiQuy.setText("");
        txtNoiDung.setText("");
        txtNgayBanHanh.setText(LocalDate.now().format(DINH_DANG_NGAY));
        if (cboTrangThai.getItemCount() > 0) {
            cboTrangThai.setSelectedIndex(0);
        }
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
        JOptionPane.showMessageDialog(this, thongBao, "Nội quy", JOptionPane.ERROR_MESSAGE);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlThongTin = new javax.swing.JPanel();
        lblTenNoiQuy = new javax.swing.JLabel();
        txtTenNoiQuy = new javax.swing.JTextField();
        lblNoiDung = new javax.swing.JLabel();
        txtNoiDung = new javax.swing.JTextField();
        lblNgayBanHanh = new javax.swing.JLabel();
        txtNgayBanHanh = new javax.swing.JTextField();
        lblTrangThai = new javax.swing.JLabel();
        cboTrangThai = new javax.swing.JComboBox<>();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTimKiem = new javax.swing.JLabel();
        txtTimKiem = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        scrNoiQuy = new javax.swing.JScrollPane();
        tblNoiQuy = new javax.swing.JTable();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setLayout(new java.awt.BorderLayout(8, 8));
        pnlThongTin.setBorder(javax.swing.BorderFactory.createTitledBorder("Nội quy"));
        pnlThongTin.setPreferredSize(new java.awt.Dimension(805, 151));
        pnlThongTin.setLayout(null);

        lblTenNoiQuy.setText("Tên nội quy");
        pnlThongTin.add(lblTenNoiQuy);
        lblTenNoiQuy.setBounds(15, 25, 154, 28);

        pnlThongTin.add(txtTenNoiQuy);
        txtTenNoiQuy.setBounds(170, 25, 224, 28);

        lblNoiDung.setText("Nội dung");
        pnlThongTin.add(lblNoiDung);
        lblNoiDung.setBounds(405, 25, 154, 28);

        pnlThongTin.add(txtNoiDung);
        txtNoiDung.setBounds(560, 25, 224, 28);

        lblNgayBanHanh.setText("Ngày ban hành (dd/MM/yyyy)");
        pnlThongTin.add(lblNgayBanHanh);
        lblNgayBanHanh.setBounds(15, 63, 154, 28);

        pnlThongTin.add(txtNgayBanHanh);
        txtNgayBanHanh.setBounds(170, 63, 224, 28);

        lblTrangThai.setText("Trạng thái");
        pnlThongTin.add(lblTrangThai);
        lblTrangThai.setBounds(405, 63, 154, 28);

        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Đang áp dụng", "Ngừng áp dụng"}));
        pnlThongTin.add(cboTrangThai);
        cboTrangThai.setBounds(560, 63, 224, 28);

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
        scrNoiQuy.setViewportView(tblNoiQuy);
        add(scrNoiQuy, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlThongTin;
    private javax.swing.JLabel lblTenNoiQuy;
    private javax.swing.JTextField txtTenNoiQuy;
    private javax.swing.JLabel lblNoiDung;
    private javax.swing.JTextField txtNoiDung;
    private javax.swing.JLabel lblNgayBanHanh;
    private javax.swing.JTextField txtNgayBanHanh;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnXoa;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JLabel lblTimKiem;
    private javax.swing.JTextField txtTimKiem;
    private javax.swing.JButton btnTim;
    private javax.swing.JScrollPane scrNoiQuy;
    private javax.swing.JTable tblNoiQuy;
    // End of variables declaration//GEN-END:variables
}
