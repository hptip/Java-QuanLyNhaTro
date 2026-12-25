package app.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;

public class QuanLyNhaTro extends JFrame {

    public QuanLyNhaTro() {
        initComponents();

        tabs.addTab("Phòng", new PhongForm());
        tabs.addTab("Người thuê", new NguoiThueForm());
        tabs.addTab("Hợp đồng", new HopDongForm());
        tabs.addTab("Hóa đơn", new HoaDonForm());
        tabs.addTab("Sự cố", new SuCoForm());

        tabs.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        pnlChanTrang.setBorder(BorderFactory.createEmptyBorder(8, 20, 10, 20));
        lblTieuDe.setFont(new Font("Segoe UI", Font.BOLD, 23));
        lblTieuDe.setForeground(Color.WHITE);
        pnlTieuDe.setBackground(new Color(27, 48, 68));
        pnlTieuDe.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        for (int viTriTab = 0; viTriTab < tabs.getTabCount(); viTriTab++) {
            JTable bang = timBang(tabs.getComponentAt(viTriTab));
            if (bang != null) {
                bang.getModel().addTableModelListener(suKien -> capNhatTrangThai());
            }
        }
        tabs.addChangeListener(suKien -> capNhatTrangThai());

        capNhatTrangThai();
        setMinimumSize(new Dimension(850, 520));
        setSize(1050, 650);
        setLocationRelativeTo(null);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlTieuDe = new JPanel();
        lblTieuDe = new JLabel();
        tabs = new JTabbedPane();
        pnlChanTrang = new JPanel();
        trangThai = new JLabel();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Quản lý nhà trọ");
        getContentPane().setLayout(new BorderLayout());

        pnlTieuDe.setLayout(new BorderLayout());
        lblTieuDe.setText("QUẢN LÝ NHÀ TRỌ");
        pnlTieuDe.add(lblTieuDe, BorderLayout.CENTER);
        getContentPane().add(pnlTieuDe, BorderLayout.NORTH);

        getContentPane().add(tabs, BorderLayout.CENTER);

        pnlChanTrang.setLayout(new BorderLayout());
        pnlChanTrang.setBorder(BorderFactory.createEmptyBorder(8, 20, 10, 20));
        trangThai.setText(" ");
        pnlChanTrang.add(trangThai, BorderLayout.WEST);
        getContentPane().add(pnlChanTrang, BorderLayout.SOUTH);

        pack();
    }//GEN-END:initComponents

    private JTable timBang(java.awt.Component thanhPhan) {
        if (thanhPhan instanceof JTable bang) {
            return bang;
        }
        if (thanhPhan instanceof java.awt.Container khungChua) {
            for (java.awt.Component thanhPhanCon : khungChua.getComponents()) {
                JTable bangTimThay = timBang(thanhPhanCon);
                if (bangTimThay != null) {
                    return bangTimThay;
                }
            }
        }
        return null;
    }

    private void capNhatTrangThai() {
        int viTriTab = tabs.getSelectedIndex();
        if (viTriTab < 0) {
            return;
        }
        JTable bang = timBang(tabs.getComponentAt(viTriTab));
        int soBanGhi = bang == null ? 0 : bang.getRowCount();
        trangThai.setText(tabs.getTitleAt(viTriTab) + "  •  " + soBanGhi + " bản ghi");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new QuanLyNhaTro().setVisible(true));
    }



    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JLabel lblTieuDe;
    private JPanel pnlChanTrang;
    private JPanel pnlTieuDe;
    private JTabbedPane tabs;
    private JLabel trangThai;
    // End of variables declaration//GEN-END:variables
}


