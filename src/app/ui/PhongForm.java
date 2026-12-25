package app.ui;

import app.dao.PhongDAO;
import app.model.Phong;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

public class PhongForm extends JPanel {
    private final PhongDAO phongDAO = new PhongDAO();
    private List<Phong> danhSachPhong = new ArrayList<>();



    public PhongForm() {
        initComponents();
        spnGiaThue.setModel(new SpinnerNumberModel(0.0, 0.0, 1_000_000_000.0, 100_000.0));
        spnDienTich.setModel(new SpinnerNumberModel(0.1, 0.1, 1_000.0, 0.5));
        modelBang = taoBang("Số phòng", "Giá thuê", "Diện tích (m²)", "Trạng thái");
        tblPhong.setModel(modelBang);

        tblPhong.getSelectionModel().addListSelectionListener(suKien -> {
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
        napBang();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlThongTin = new JPanel(null);
        lblSoPhong = new JLabel("Số phòng:");
        lblGiaThue = new JLabel("Giá thuê (đ):");
        lblDienTich = new JLabel("Diện tích (m²):");
        lblTrangThai = new JLabel("Trạng thái:");
        txtSoPhong = new JTextField();
        spnGiaThue = new JSpinner();
        spnDienTich = new JSpinner();
        txtTimKiem = new JTextField(14);
        cboTrangThai = new JComboBox<>(new String[] {"Đang sử dụng", "Ngừng sử dụng"});
        btnThem = new JButton("Thêm");
        btnSua = new JButton("Sửa");
        btnXoa = new JButton("Xóa");
        btnLamMoi = new JButton("Làm mới");
        btnTim = new JButton("Tìm");
        tblPhong = new JTable();
        scrPhong = new JScrollPane(tblPhong);

        pnlThongTin.setBorder(BorderFactory.createTitledBorder("Thông tin phòng"));
        pnlThongTin.setPreferredSize(new Dimension(850, 235));
        lblSoPhong.setBounds(24, 30, 135, 32);
        txtSoPhong.setBounds(169, 30, 420, 32);
        pnlThongTin.add(lblSoPhong);
        pnlThongTin.add(txtSoPhong);
        lblGiaThue.setBounds(24, 72, 135, 32);
        spnGiaThue.setBounds(169, 72, 420, 32);
        pnlThongTin.add(lblGiaThue);
        pnlThongTin.add(spnGiaThue);
        lblDienTich.setBounds(24, 114, 135, 32);
        spnDienTich.setBounds(169, 114, 420, 32);
        pnlThongTin.add(lblDienTich);
        pnlThongTin.add(spnDienTich);
        lblTrangThai.setBounds(24, 156, 135, 32);
        cboTrangThai.setBounds(169, 156, 420, 32);
        pnlThongTin.add(lblTrangThai);
        pnlThongTin.add(cboTrangThai);

        btnThem.setBounds(24, 198, 88, 28);
        btnSua.setBounds(120, 198, 88, 28);
        btnXoa.setBounds(216, 198, 88, 28);
        btnLamMoi.setBounds(312, 198, 100, 28);
        lblTimKiem = new JLabel("Tìm số phòng:");
        lblTimKiem.setBounds(455, 198, 95, 28);
        txtTimKiem.setBounds(553, 198, 180, 28);
        btnTim.setBounds(740, 198, 70, 28);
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
        add(scrPhong, BorderLayout.CENTER);
    }//GEN-END:initComponents

    private void napBang() {
        try {
            danhSachPhong = phongDAO.timKiem(txtTimKiem.getText().trim());
            modelBang.setRowCount(0);
            for (Phong phong : danhSachPhong) {
                modelBang.addRow(new Object[] {
                    phong.getTenPhong(), phong.getGiaThue(), phong.getDienTich(), phong.getTrangThai()
                });
            }
            lamMoiForm();
        } catch (SQLException loi) {
            baoLoi(loi);
        }
    }

    private void chonDong() {
        int viTriDong = tblPhong.getSelectedRow();
        if (viTriDong < 0 || viTriDong >= danhSachPhong.size()) {
            return;
        }
        Phong phong = danhSachPhong.get(viTriDong);
        txtSoPhong.setText(String.valueOf(phong.getTenPhong()));
        spnGiaThue.setValue(phong.getGiaThue().doubleValue());
        spnDienTich.setValue(phong.getDienTich().doubleValue());
        cboTrangThai.setSelectedItem(phong.getTrangThai());
    }

    private void luuDuLieu(boolean dangSua) {
        try {
            Phong phong = new Phong(Integer.parseInt(txtSoPhong.getText().trim()),
                    BigDecimal.valueOf(((Number) spnGiaThue.getValue()).doubleValue()),
                    BigDecimal.valueOf(((Number) spnDienTich.getValue()).doubleValue()),
                    (String) cboTrangThai.getSelectedItem());
            if (phong.getDienTich().signum() <= 0) {
                throw new IllegalArgumentException("Diện tích phải lớn hơn 0.");
            }
            if (dangSua && tblPhong.getSelectedRow() < 0) {
                throw new IllegalArgumentException("Chọn phòng cần sửa.");
            }
            if (dangSua) {
                phongDAO.sua(phong);
            } else {
                phongDAO.them(phong);
            }
            napBang();
            JOptionPane.showMessageDialog(this, "Đã lưu dữ liệu.");
        } catch (Exception loi) {
            baoLoi(loi);
        }
    }

    private void xoaDong() {
        int viTriDong = tblPhong.getSelectedRow();
        if (viTriDong < 0 || !xacNhanXoa("phòng")) {
            return;
        }
        try {
            phongDAO.xoa(danhSachPhong.get(viTriDong).getTenPhong());
            napBang();
        } catch (SQLException loi) {
            baoLoi(new SQLException("Không thể xóa phòng đang có hợp đồng, hóa đơn hoặc sự cố liên kết."));
        }
    }

    private void lamMoiForm() {
        tblPhong.clearSelection();
        txtSoPhong.setText("");
        spnGiaThue.setValue(0.0);
        spnDienTich.setValue(0.1);
        cboTrangThai.setSelectedIndex(0);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JPanel pnlThongTin;
    private JTextField txtSoPhong;
    private JSpinner spnGiaThue;
    private JSpinner spnDienTich;
    private JTextField txtTimKiem;
    private JComboBox<String> cboTrangThai;
    private JButton btnThem;
    private JButton btnSua;
    private JButton btnXoa;
    private JButton btnLamMoi;
    private JButton btnTim;
    private JLabel lblSoPhong;
    private JLabel lblGiaThue;
    private JLabel lblDienTich;
    private JLabel lblTrangThai;
    private JLabel lblTimKiem;
    private JTable tblPhong;
    private JScrollPane scrPhong;
    private DefaultTableModel modelBang;
    // End of variables declaration//GEN-END:variables

    private DefaultTableModel taoBang(String... tenCot) {
        return new DefaultTableModel(tenCot, 0) {
            @Override
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
    }

    private void baoLoi(Exception loi) {
        String thongDiep = loi.getMessage();
        if (loi instanceof java.sql.SQLIntegrityConstraintViolationException) {
            thongDiep = "Dữ liệu bị trùng hoặc đang được bản ghi khác tham chiếu."
                    + " Kiểm tra khóa chính và khóa ngoại rồi thử lại.";
        }
        if (thongDiep == null) {
            thongDiep = "Thao tác không thành công.";
        }
        JOptionPane.showMessageDialog(this, thongDiep, "Thông báo",
                JOptionPane.ERROR_MESSAGE);
    }

    private boolean xacNhanXoa(String tenBanGhi) {
        int luaChon = JOptionPane.showConfirmDialog(this,
                "Xóa " + tenBanGhi + " đã chọn?", "Xác nhận",
                JOptionPane.YES_NO_OPTION);
        return luaChon == JOptionPane.YES_OPTION;
    }}


