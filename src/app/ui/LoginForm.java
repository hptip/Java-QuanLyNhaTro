package app.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Màn hình đăng nhập hệ thống. */
public final class LoginForm extends JFrame {
    private static final Color MAU_TIEU_DE = new Color(27, 48, 68);
    private static final Color MAU_NUT = new Color(14, 110, 105);
    private static final Color MAU_CHU = new Color(35, 53, 67);



    public LoginForm() {
        initComponents();
        getRootPane().setDefaultButton(btnDangNhap);
        btnDangNhap.addActionListener(suKien -> dangNhap());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(470, 310);
        setMinimumSize(new Dimension(450, 300));
        setLocationRelativeTo(null);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlChinh = new JPanel(null);
        pnlTieuDe = new JPanel(null);
        lblTieuDe = new JLabel("ĐĂNG NHẬP");
        lblMoTa = new JLabel("Hệ thống quản lý nhà trọ");
        lblTenDangNhap = new JLabel("Tên đăng nhập:");
        lblMatKhau = new JLabel("Mật khẩu:");
        lblThongBao = new JLabel("Tài khoản mẫu: chủ trọ / 123456");
        txtTenDangNhap = new JTextField();
        txtMatKhau = new JPasswordField();
        btnDangNhap = new JButton("Đăng nhập");

        pnlChinh.setBackground(new Color(244, 247, 249));
        pnlChinh.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        pnlTieuDe.setBackground(MAU_TIEU_DE);
        pnlTieuDe.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
        pnlTieuDe.setBounds(20, 15, 410, 68);
        lblTieuDe.setBounds(15, 10, 360, 26);
        lblTieuDe.setFont(new Font("Segoe UI", Font.BOLD, 21));
        lblTieuDe.setForeground(Color.WHITE);
        lblMoTa.setBounds(15, 37, 360, 20);
        lblMoTa.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblMoTa.setForeground(new Color(202, 222, 230));
        pnlTieuDe.add(lblTieuDe);
        pnlTieuDe.add(lblMoTa);

        lblTenDangNhap.setBounds(28, 103, 120, 32);
        lblTenDangNhap.setForeground(MAU_CHU);
        txtTenDangNhap.setBounds(155, 103, 270, 34);
        txtTenDangNhap.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(175, 193, 203)),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        lblMatKhau.setBounds(28, 151, 120, 32);
        lblMatKhau.setForeground(MAU_CHU);
        txtMatKhau.setBounds(155, 151, 270, 34);
        txtMatKhau.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(175, 193, 203)),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));

        lblThongBao.setBounds(28, 211, 245, 30);
        lblThongBao.setForeground(MAU_NUT);
        btnDangNhap.setBounds(290, 208, 135, 36);
        btnDangNhap.setBackground(MAU_NUT);
        btnDangNhap.setForeground(Color.WHITE);
        btnDangNhap.setMargin(new Insets(8, 12, 8, 12));

        pnlChinh.add(pnlTieuDe);
        pnlChinh.add(lblTenDangNhap);
        pnlChinh.add(txtTenDangNhap);
        pnlChinh.add(lblMatKhau);
        pnlChinh.add(txtMatKhau);
        pnlChinh.add(lblThongBao);
        pnlChinh.add(btnDangNhap);
        setContentPane(pnlChinh);
    }//GEN-END:initComponents

    private void dangNhap() {
        if (!"chủ trọ".equals(txtTenDangNhap.getText().trim())
                || !"123456".equals(new String(txtMatKhau.getPassword()))) {
            lblThongBao.setText("Tên đăng nhập hoặc mật khẩu chưa đúng.");
            lblThongBao.setForeground(new Color(170, 55, 45));
            txtMatKhau.setText("");
            return;
        }
        new QuanLyNhaTro().setVisible(true);
        dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JPanel pnlChinh;
    private JPanel pnlTieuDe;
    private JLabel lblTieuDe;
    private JLabel lblMoTa;
    private JLabel lblTenDangNhap;
    private JLabel lblMatKhau;
    private JLabel lblThongBao;
    private JTextField txtTenDangNhap;
    private JPasswordField txtMatKhau;
    private JButton btnDangNhap;
    // End of variables declaration//GEN-END:variables
}


