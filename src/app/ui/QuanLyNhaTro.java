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
import javax.swing.SwingUtilities;

public class QuanLyNhaTro extends JFrame {

    public QuanLyNhaTro() {
        initComponents();

        tabs.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        lblTieuDe.setFont(new Font("Segoe UI", Font.BOLD, 23));
        lblTieuDe.setForeground(Color.WHITE);
        pnlTieuDe.setBackground(new Color(27, 48, 68));
        pnlTieuDe.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        setMinimumSize(new Dimension(850, 520));
        setSize(1050, 650);
        setLocationRelativeTo(null);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTieuDe = new javax.swing.JPanel();
        lblTieuDe = new javax.swing.JLabel();
        tabs = new javax.swing.JTabbedPane();
        pnlPhong = new app.ui.PhongForm();
        pnlNguoiThue = new app.ui.NguoiThueForm();
        pnlHopDong = new app.ui.HopDongForm();
        pnlHoaDon = new app.ui.HoaDonForm();
        pnlSuCo = new app.ui.SuCoForm();
        pnlDichVu = new app.ui.DichVuForm();
        pnlSuDungDichVu = new app.ui.SuDungDichVuForm();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Quản lý nhà trọ");

        getContentPane().setLayout(new java.awt.BorderLayout());

        pnlTieuDe.setLayout(new java.awt.BorderLayout());

        lblTieuDe.setText("QUẢN LÝ NHÀ TRỌ");
        pnlTieuDe.add(lblTieuDe);

        getContentPane().add(pnlTieuDe, java.awt.BorderLayout.NORTH);

        tabs.addTab("Phòng", pnlPhong);
        tabs.addTab("Người thuê", pnlNguoiThue);
        tabs.addTab("Hợp đồng", pnlHopDong);
        tabs.addTab("Hóa đơn", pnlHoaDon);
        tabs.addTab("Sự cố", pnlSuCo);
        tabs.addTab("Dịch vụ", pnlDichVu);
        tabs.addTab("Sử dụng dịch vụ", pnlSuDungDichVu);

        getContentPane().add(tabs, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new QuanLyNhaTro().setVisible(true));
    }



    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblTieuDe;
    private app.ui.DichVuForm pnlDichVu;
    private app.ui.HoaDonForm pnlHoaDon;
    private app.ui.HopDongForm pnlHopDong;
    private app.ui.NguoiThueForm pnlNguoiThue;
    private app.ui.PhongForm pnlPhong;
    private app.ui.SuCoForm pnlSuCo;
    private app.ui.SuDungDichVuForm pnlSuDungDichVu;
    private javax.swing.JPanel pnlTieuDe;
    private javax.swing.JTabbedPane tabs;
    // End of variables declaration//GEN-END:variables
}




