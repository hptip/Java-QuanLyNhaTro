package app.ui;
import app.dao.*;
import app.model.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.*;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
public class SuCoForm extends JPanel {
    private final SuCoDAO suCoDAO=new SuCoDAO();
    private final PhongDAO phongDAO=new PhongDAO();
    private java.util.List<SuCo> danhSachSuCo=new ArrayList<>();
    private int maSuCoDangChon;


    public SuCoForm() {
        initComponents();
        spnNgayGhiNhan.setModel(new javax.swing.SpinnerDateModel());
        spnNgayGhiNhan.setEditor(new JSpinner.DateEditor(spnNgayGhiNhan, "yyyy-MM-dd"));
        modelBang=taoBang("Mã","Phòng","Loại","Ngày ghi nhận","Trạng thái","Mô tả");
        tblSuCo.setModel(modelBang);
        tblSuCo.getSelectionModel().addListSelectionListener(suKien-> {
            if(!suKien.getValueIsAdjusting())chonDong();
        });
        btnThem.addActionListener(suKien->luuDuLieu(false));
        btnSua.addActionListener(suKien->luuDuLieu(true));
        btnXoa.addActionListener(suKien->xoaDong());
        btnLamMoi.addActionListener(suKien-> {
            txtTimKiem.setText("");napDanhSachPhong();napBang();
        });
        btnTim.addActionListener(suKien->napBang());
        txtTimKiem.addActionListener(suKien->napBang());
        if (java.beans.Beans.isDesignTime()) {
            return;
        }
        napDanhSachPhong();
        napBang();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlThongTin=new JPanel(null);
        lblPhong=new JLabel("Phòng:"); lblLoaiSuCo=new JLabel("Loại sự cố:");
        lblNgayGhiNhan=new JLabel("Ngày ghi nhận:"); lblTrangThai=new JLabel("Trạng thái:");
        lblMoTa=new JLabel("Mô tả:"); lblTimKiem=new JLabel("Tìm phòng/loại:");
        cboPhong=new JComboBox<>(); cboLoaiSuCo=new JComboBox<>(new String[] {"Điện","Nước","Khác"});
        cboTrangThai=new JComboBox<>(new String[] {"Chưa xử lý","Đã xử lý"});
        spnNgayGhiNhan=new JSpinner(); txtMoTa=new JTextField(); txtTimKiem=new JTextField(12);
        btnThem=new JButton("Thêm"); btnSua=new JButton("Sửa"); btnXoa=new JButton("Xóa");
        btnLamMoi=new JButton("Tải lại"); btnTim=new JButton("Tìm");
        tblSuCo=new JTable(); scrSuCo=new JScrollPane(tblSuCo);
        pnlThongTin.setBorder(BorderFactory.createTitledBorder("Thông tin sự cố"));
        pnlThongTin.setPreferredSize(new Dimension(850,185));
        lblPhong.setBounds(20, 25, 90, 30);
        cboPhong.setBounds(112, 25, 260, 30);
        pnlThongTin.add(lblPhong);
        pnlThongTin.add(cboPhong); lblLoaiSuCo.setBounds(405, 25, 90, 30);
        cboLoaiSuCo.setBounds(500, 25, 260, 30);
        pnlThongTin.add(lblLoaiSuCo);
        pnlThongTin.add(cboLoaiSuCo);
        lblNgayGhiNhan.setBounds(20, 63, 90, 30);
        spnNgayGhiNhan.setBounds(112, 63, 260, 30);
        pnlThongTin.add(lblNgayGhiNhan);
        pnlThongTin.add(spnNgayGhiNhan); lblTrangThai.setBounds(405, 63, 90, 30);
        cboTrangThai.setBounds(500, 63, 260, 30);
        pnlThongTin.add(lblTrangThai);
        pnlThongTin.add(cboTrangThai);
        lblMoTa.setBounds(20, 101, 90, 30);
        txtMoTa.setBounds(112, 101, 648, 30);
        pnlThongTin.add(lblMoTa);
        pnlThongTin.add(txtMoTa);
        btnThem.setBounds(20,145,82,28); btnSua.setBounds(108,145,82,28);
        btnXoa.setBounds(196,145,82,28); btnLamMoi.setBounds(284,145,92,28);
        lblTimKiem.setBounds(405,145,120,28); txtTimKiem.setBounds(528,145,175,28); btnTim.setBounds(710,145,60,28);
        pnlThongTin.add(btnThem); pnlThongTin.add(btnSua); pnlThongTin.add(btnXoa);
        pnlThongTin.add(btnLamMoi); pnlThongTin.add(lblTimKiem); pnlThongTin.add(txtTimKiem); pnlThongTin.add(btnTim);
        setLayout(new BorderLayout(8,8)); setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        add(pnlThongTin,BorderLayout.NORTH); add(scrSuCo,BorderLayout.CENTER);
    }//GEN-END:initComponents
    private void napDanhSachPhong() {
        try {
            cboPhong.removeAllItems();
            for(Phong phongDuocChon:phongDAO.layTatCa())cboPhong.addItem(phongDuocChon);
        }
        catch(SQLException loi) {
            baoLoi(loi);
        }
    }
    private void napBang() {
        try {
            danhSachSuCo=suCoDAO.timKiem(txtTimKiem.getText().trim());
            modelBang.setRowCount(0);
            for(SuCo suCoDuocChon:danhSachSuCo)modelBang.addRow(new Object[] {
                suCoDuocChon.getMaSuCo(),suCoDuocChon.getTenPhong(),suCoDuocChon.getLoaiSuCo(),suCoDuocChon.getNgayGhiNhan(),suCoDuocChon.getTrangThai(),suCoDuocChon.getMoTa()
            });
            lamMoiForm();
        }
        catch(SQLException loi) {
            baoLoi(loi);
        }
    }
    private void chonDong() {
        int dongDuocChon=tblSuCo.getSelectedRow();
        if(dongDuocChon<0||dongDuocChon>=danhSachSuCo.size())return;
        SuCo suCoDuocChon=danhSachSuCo.get(dongDuocChon);
        maSuCoDangChon=suCoDuocChon.getMaSuCo();
        for(int i=0;i<cboPhong.getItemCount();i++)if(cboPhong.getItemAt(i).getTenPhong()==suCoDuocChon.getTenPhong())cboPhong.setSelectedIndex(i);
        cboLoaiSuCo.setSelectedItem(suCoDuocChon.getLoaiSuCo());
        ganNgay(spnNgayGhiNhan,suCoDuocChon.getNgayGhiNhan());
        cboTrangThai.setSelectedItem(suCoDuocChon.getTrangThai());
        txtMoTa.setText(suCoDuocChon.getMoTa()==null?"":suCoDuocChon.getMoTa());
    }
    private void luuDuLieu(boolean dangSua) {
        try {
            Phong phongDuocChon=(Phong)cboPhong.getSelectedItem();
            if(phongDuocChon==null)throw new IllegalArgumentException("Cần có ít nhất một phòng.");
            SuCo suCoDuocChon=new SuCo();
            suCoDuocChon.setTenPhong(phongDuocChon.getTenPhong());
            suCoDuocChon.setLoaiSuCo((String)cboLoaiSuCo.getSelectedItem());
            suCoDuocChon.setNgayGhiNhan(docNgay(spnNgayGhiNhan));
            suCoDuocChon.setTrangThai((String)cboTrangThai.getSelectedItem());
            suCoDuocChon.setMoTa(txtMoTa.getText().trim());
            if(dangSua) {
                if(maSuCoDangChon<=0)throw new IllegalArgumentException("Chọn sự cố cần sửa.");
                suCoDuocChon.setMaSuCo(maSuCoDangChon);
                suCoDAO.sua(suCoDuocChon);
            }
            else suCoDAO.them(suCoDuocChon);
            napBang();
            JOptionPane.showMessageDialog(this, "Đã lưu dữ liệu.");
        }
        catch(Exception loi) {
            baoLoi(loi);
        }
    }
    private void xoaDong() {
        int dongDuocChon=tblSuCo.getSelectedRow();
        if(dongDuocChon<0)return;
        if(!xacNhanXoa("sự cố"))return;
        try {
            suCoDAO.xoa(danhSachSuCo.get(dongDuocChon).getMaSuCo());
            napBang();
        }
        catch(SQLException loi) {
            baoLoi(loi);
        }
    }
    private void lamMoiForm() {
        tblSuCo.clearSelection();
        maSuCoDangChon=0;
        txtMoTa.setText("");
        cboLoaiSuCo.setSelectedIndex(0);
        cboTrangThai.setSelectedIndex(0);
        ganNgay(spnNgayGhiNhan,LocalDate.now());
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JComboBox<Phong> cboPhong;
    private JComboBox<String> cboLoaiSuCo, cboTrangThai;
    private JSpinner spnNgayGhiNhan;
    private JTextField txtMoTa, txtTimKiem;
    private DefaultTableModel modelBang;
    private JTable tblSuCo;
    private JPanel pnlThongTin;
    private JLabel lblPhong, lblLoaiSuCo, lblNgayGhiNhan, lblTrangThai, lblMoTa, lblTimKiem;
    private JButton btnThem, btnSua, btnXoa, btnLamMoi, btnTim;
    private JScrollPane scrSuCo;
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
    }
    private java.time.LocalDate docNgay(JSpinner oNgay) {
        java.util.Date ngay = (java.util.Date) oNgay.getValue();
        return ngay.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
    }

    private void ganNgay(JSpinner oNgay, java.time.LocalDate ngay) {
        java.util.Date giaTriNgay = java.util.Date.from(
                ngay.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant());
        oNgay.setValue(giaTriNgay);
    }}



