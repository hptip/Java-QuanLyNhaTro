package app.ui;

import app.dao.LichXemTroDAO;
import app.model.LichXemTro;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

public class LichXemTroForm extends JPanel {
    private static final DateTimeFormatter DINH_DANG_NGAY =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private final LichXemTroDAO dao = new LichXemTroDAO();
    private List<LichXemTro> danhSach = List.of();
    private LichXemTro dongDaChon;
    private final DefaultTableModel modelBang;

    public LichXemTroForm() {
        initComponents();
        modelBang = new DefaultTableModel(new String[]{
            "Ngày hẹn", "Tên người hẹn", "Số điện thoại", "Mô tả yêu cầu"
        }, 0) {
            @Override
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
        tblLichXemTro.setModel(modelBang);
        tblLichXemTro.getSelectionModel().addListSelectionListener(suKien -> {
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
            for (LichXemTro duLieu : danhSach) {
                modelBang.addRow(new Object[]{
                    duLieu.getNgayHen().format(DINH_DANG_NGAY), duLieu.getTenNguoiHen(), duLieu.getSoDienThoai(),
                    duLieu.getMoTaYeuCau()
                });
            }
        } catch (SQLException loi) {
            baoLoi(loi);
        }
    }

    private void chonDong() {
        int dong = tblLichXemTro.getSelectedRow();
        if (dong < 0 || dong >= danhSach.size()) {
            return;
        }
        dongDaChon = danhSach.get(dong);
        txtNgayHen.setText(dongDaChon.getNgayHen().format(DINH_DANG_NGAY));
        txtTenNguoiHen.setText(dongDaChon.getTenNguoiHen());
        txtSoDienThoai.setText(dongDaChon.getSoDienThoai());
        txtMoTaYeuCau.setText(dongDaChon.getMoTaYeuCau());
    }

    private LichXemTro docForm() {
        LichXemTro duLieu = new LichXemTro();
        duLieu.setNgayHen(LocalDate.parse(txtNgayHen.getText().trim(), DINH_DANG_NGAY));
        String tenNguoiHen = txtTenNguoiHen.getText().trim();
        if (tenNguoiHen.isEmpty() || tenNguoiHen.length() > 100) {
            throw new IllegalArgumentException("Tên người hẹn cần từ 1 đến 100 ký tự.");
        }
        duLieu.setTenNguoiHen(tenNguoiHen);
        String soDienThoai = txtSoDienThoai.getText().trim();
        if (!soDienThoai.replaceAll("[ .-]", "").matches("\\+?\\d{8,15}")) {
            throw new IllegalArgumentException("Hãy nhập số điện thoại hợp lệ.");
        }
        duLieu.setSoDienThoai(soDienThoai);
        String moTaYeuCau = txtMoTaYeuCau.getText().trim();
        if (moTaYeuCau.length() > 500) {
            throw new IllegalArgumentException("Mô tả yêu cầu tối đa 500 ký tự.");
        }
        duLieu.setMoTaYeuCau(moTaYeuCau);
        return duLieu;
    }

    private void luu(boolean dangSua) {
        if (dangSua && dongDaChon == null) {
            JOptionPane.showMessageDialog(this, "Chọn dòng cần sửa.");
            return;
        }
        try {
            LichXemTro duLieu = docForm();
            boolean daLuu;
            if (dangSua) {
                duLieu.setMaLichHen(dongDaChon.getMaLichHen());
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
            if (!dao.xoa(dongDaChon.getMaLichHen())) {
                throw new SQLException("Dòng đã bị xóa. Hãy làm mới danh sách.");
            }
            napBang();
        } catch (SQLException loi) {
            baoLoi(loi);
        }
    }

    private void lamMoi() {
        dongDaChon = null;
        tblLichXemTro.clearSelection();
        txtNgayHen.setText(LocalDate.now().format(DINH_DANG_NGAY));
        txtTenNguoiHen.setText("");
        txtSoDienThoai.setText("");
        txtMoTaYeuCau.setText("");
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
        JOptionPane.showMessageDialog(this, thongBao, "Lịch xem trọ", JOptionPane.ERROR_MESSAGE);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlThongTin = new javax.swing.JPanel();
        lblNgayHen = new javax.swing.JLabel();
        txtNgayHen = new javax.swing.JTextField();
        lblTenNguoiHen = new javax.swing.JLabel();
        txtTenNguoiHen = new javax.swing.JTextField();
        lblSoDienThoai = new javax.swing.JLabel();
        txtSoDienThoai = new javax.swing.JTextField();
        lblMoTaYeuCau = new javax.swing.JLabel();
        txtMoTaYeuCau = new javax.swing.JTextField();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTimKiem = new javax.swing.JLabel();
        txtTimKiem = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        scrLichXemTro = new javax.swing.JScrollPane();
        tblLichXemTro = new javax.swing.JTable();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setLayout(new java.awt.BorderLayout(8, 8));

        pnlThongTin.setBorder(javax.swing.BorderFactory.createTitledBorder("Lịch xem trọ"));
        pnlThongTin.setPreferredSize(new java.awt.Dimension(805, 151));
        pnlThongTin.setLayout(null);

        lblNgayHen.setText("Ngày hẹn (dd/MM/yyyy)");
        pnlThongTin.add(lblNgayHen);
        lblNgayHen.setBounds(15, 25, 154, 28);
        pnlThongTin.add(txtNgayHen);
        txtNgayHen.setBounds(170, 25, 224, 28);

        lblTenNguoiHen.setText("Tên người hẹn");
        pnlThongTin.add(lblTenNguoiHen);
        lblTenNguoiHen.setBounds(405, 25, 154, 28);
        pnlThongTin.add(txtTenNguoiHen);
        txtTenNguoiHen.setBounds(560, 25, 224, 28);

        lblSoDienThoai.setText("Số điện thoại");
        pnlThongTin.add(lblSoDienThoai);
        lblSoDienThoai.setBounds(15, 63, 154, 28);
        pnlThongTin.add(txtSoDienThoai);
        txtSoDienThoai.setBounds(170, 63, 224, 28);

        lblMoTaYeuCau.setText("Mô tả yêu cầu");
        pnlThongTin.add(lblMoTaYeuCau);
        lblMoTaYeuCau.setBounds(405, 63, 154, 28);
        pnlThongTin.add(txtMoTaYeuCau);
        txtMoTaYeuCau.setBounds(560, 63, 224, 28);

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
        btnLamMoi.setBounds(270, 106, 94, 28);

        lblTimKiem.setText("Tìm kiếm:");
        pnlThongTin.add(lblTimKiem);
        lblTimKiem.setBounds(405, 106, 70, 28);
        pnlThongTin.add(txtTimKiem);
        txtTimKiem.setBounds(480, 106, 225, 28);

        btnTim.setText("Tìm");
        pnlThongTin.add(btnTim);
        btnTim.setBounds(713, 106, 71, 28);

        add(pnlThongTin, java.awt.BorderLayout.NORTH);

        scrLichXemTro.setViewportView(tblLichXemTro);

        add(scrLichXemTro, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTim;
    private javax.swing.JButton btnXoa;
    private javax.swing.JLabel lblMoTaYeuCau;
    private javax.swing.JLabel lblNgayHen;
    private javax.swing.JLabel lblSoDienThoai;
    private javax.swing.JLabel lblTenNguoiHen;
    private javax.swing.JLabel lblTimKiem;
    private javax.swing.JPanel pnlThongTin;
    private javax.swing.JScrollPane scrLichXemTro;
    private javax.swing.JTable tblLichXemTro;
    private javax.swing.JTextField txtMoTaYeuCau;
    private javax.swing.JTextField txtNgayHen;
    private javax.swing.JTextField txtSoDienThoai;
    private javax.swing.JTextField txtTenNguoiHen;
    private javax.swing.JTextField txtTimKiem;
    // End of variables declaration//GEN-END:variables
}
