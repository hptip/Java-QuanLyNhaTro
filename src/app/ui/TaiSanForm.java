package app.ui;

import app.dao.TaiSanDAO;
import app.model.TaiSan;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

public class TaiSanForm extends JPanel {
    private final TaiSanDAO dao = new TaiSanDAO();
    private List<TaiSan> danhSach = List.of();
    private TaiSan dongDaChon;
    private final DefaultTableModel modelBang;

    public TaiSanForm() {
        initComponents();
        spnSoLuong.setModel(new javax.swing.SpinnerNumberModel(1, 1, 100000, 1));
        modelBang = new DefaultTableModel(new String[]{
            "Tên tài sản", "Vị trí", "Số lượng", "Tình trạng", "Ghi chú"
        }, 0) {
            @Override
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
        tblTaiSan.setModel(modelBang);
        tblTaiSan.getSelectionModel().addListSelectionListener(suKien -> {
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
            for (TaiSan duLieu : danhSach) {
                modelBang.addRow(new Object[]{
                    duLieu.getTenTaiSan(), duLieu.getViTri(), duLieu.getSoLuong(),
                    duLieu.getTinhTrang(), duLieu.getGhiChu()
                });
            }
        } catch (SQLException loi) {
            baoLoi(loi);
        }
    }

    private void chonDong() {
        int dong = tblTaiSan.getSelectedRow();
        if (dong < 0 || dong >= danhSach.size()) {
            return;
        }
        dongDaChon = danhSach.get(dong);
        txtTenTaiSan.setText(dongDaChon.getTenTaiSan());
        txtViTri.setText(dongDaChon.getViTri());
        spnSoLuong.setValue(dongDaChon.getSoLuong());
        cboTinhTrang.setSelectedItem(dongDaChon.getTinhTrang());
        txtGhiChu.setText(dongDaChon.getGhiChu());
    }

    private TaiSan docForm() {
        TaiSan duLieu = new TaiSan();
        String tenTaiSan = txtTenTaiSan.getText().trim();
        if (tenTaiSan.isEmpty() || tenTaiSan.length() > 100) {
            throw new IllegalArgumentException("Tên tài sản cần từ 1 đến 100 ký tự.");
        }
        duLieu.setTenTaiSan(tenTaiSan);
        String viTri = txtViTri.getText().trim();
        if (viTri.isEmpty() || viTri.length() > 100) {
            throw new IllegalArgumentException("Vị trí cần từ 1 đến 100 ký tự.");
        }
        duLieu.setViTri(viTri);
        duLieu.setSoLuong(((Number) spnSoLuong.getValue()).intValue());
        duLieu.setTinhTrang((String) cboTinhTrang.getSelectedItem());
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
            spnSoLuong.commitEdit();
            TaiSan duLieu = docForm();
            boolean daLuu;
            if (dangSua) {
                duLieu.setMaTaiSan(dongDaChon.getMaTaiSan());
                daLuu = dao.sua(duLieu);
            } else {
                daLuu = dao.them(duLieu);
            }
            if (!daLuu) {
                throw new SQLException("Không tìm thấy dòng cần lưu. Hãy làm mới danh sách.");
            }
            napBang();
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
            if (!dao.xoa(dongDaChon.getMaTaiSan())) {
                throw new SQLException("Dòng đã bị xóa. Hãy làm mới danh sách.");
            }
            napBang();
        } catch (SQLException loi) {
            baoLoi(loi);
        }
    }

    private void lamMoi() {
        dongDaChon = null;
        tblTaiSan.clearSelection();
        txtTenTaiSan.setText("");
        txtViTri.setText("");
        spnSoLuong.setValue(1);
        if (cboTinhTrang.getItemCount() > 0) {
            cboTinhTrang.setSelectedIndex(0);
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
        JOptionPane.showMessageDialog(this, thongBao, "Tài sản chung", JOptionPane.ERROR_MESSAGE);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlThongTin = new javax.swing.JPanel();
        lblTenTaiSan = new javax.swing.JLabel();
        txtTenTaiSan = new javax.swing.JTextField();
        lblViTri = new javax.swing.JLabel();
        txtViTri = new javax.swing.JTextField();
        lblSoLuong = new javax.swing.JLabel();
        spnSoLuong = new javax.swing.JSpinner();
        lblTinhTrang = new javax.swing.JLabel();
        cboTinhTrang = new javax.swing.JComboBox<>();
        lblGhiChu = new javax.swing.JLabel();
        txtGhiChu = new javax.swing.JTextField();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTimKiem = new javax.swing.JLabel();
        txtTimKiem = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        scrTaiSan = new javax.swing.JScrollPane();
        tblTaiSan = new javax.swing.JTable();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setLayout(new java.awt.BorderLayout(8, 8));
        pnlThongTin.setBorder(javax.swing.BorderFactory.createTitledBorder("Tài sản chung"));
        pnlThongTin.setPreferredSize(new java.awt.Dimension(805, 189));
        pnlThongTin.setLayout(null);

        lblTenTaiSan.setText("Tên tài sản");
        pnlThongTin.add(lblTenTaiSan);
        lblTenTaiSan.setBounds(15, 25, 154, 28);

        pnlThongTin.add(txtTenTaiSan);
        txtTenTaiSan.setBounds(170, 25, 224, 28);

        lblViTri.setText("Vị trí");
        pnlThongTin.add(lblViTri);
        lblViTri.setBounds(405, 25, 154, 28);

        pnlThongTin.add(txtViTri);
        txtViTri.setBounds(560, 25, 224, 28);

        lblSoLuong.setText("Số lượng");
        pnlThongTin.add(lblSoLuong);
        lblSoLuong.setBounds(15, 63, 154, 28);

        pnlThongTin.add(spnSoLuong);
        spnSoLuong.setBounds(170, 63, 224, 28);

        lblTinhTrang.setText("Tình trạng");
        pnlThongTin.add(lblTinhTrang);
        lblTinhTrang.setBounds(405, 63, 154, 28);

        cboTinhTrang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Tốt", "Cần sửa", "Hỏng", "Ngừng sử dụng"}));
        pnlThongTin.add(cboTinhTrang);
        cboTinhTrang.setBounds(560, 63, 224, 28);

        lblGhiChu.setText("Ghi chú");
        pnlThongTin.add(lblGhiChu);
        lblGhiChu.setBounds(15, 101, 154, 28);

        pnlThongTin.add(txtGhiChu);
        txtGhiChu.setBounds(170, 101, 224, 28);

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
        scrTaiSan.setViewportView(tblTaiSan);
        add(scrTaiSan, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlThongTin;
    private javax.swing.JLabel lblTenTaiSan;
    private javax.swing.JTextField txtTenTaiSan;
    private javax.swing.JLabel lblViTri;
    private javax.swing.JTextField txtViTri;
    private javax.swing.JLabel lblSoLuong;
    private javax.swing.JSpinner spnSoLuong;
    private javax.swing.JLabel lblTinhTrang;
    private javax.swing.JComboBox<String> cboTinhTrang;
    private javax.swing.JLabel lblGhiChu;
    private javax.swing.JTextField txtGhiChu;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnXoa;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JLabel lblTimKiem;
    private javax.swing.JTextField txtTimKiem;
    private javax.swing.JButton btnTim;
    private javax.swing.JScrollPane scrTaiSan;
    private javax.swing.JTable tblTaiSan;
    // End of variables declaration//GEN-END:variables
}
