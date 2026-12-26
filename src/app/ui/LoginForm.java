package app.ui;

import app.dao.TaiKhoanDAO;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Màn hình đăng nhập hệ thống. */
public final class LoginForm extends JFrame {
    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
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

        pnlChinh = new javax.swing.JPanel();
        pnlTieuDe = new javax.swing.JPanel();
        lblTieuDe = new javax.swing.JLabel();
        lblMoTa = new javax.swing.JLabel();
        lblTenDangNhap = new javax.swing.JLabel();
        txtTenDangNhap = new javax.swing.JTextField();
        lblMatKhau = new javax.swing.JLabel();
        txtMatKhau = new javax.swing.JPasswordField();
        lblThongBao = new javax.swing.JLabel();
        btnDangNhap = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Đăng nhập hệ thống");

        pnlChinh.setLayout(null);

        pnlTieuDe.setLayout(null);

        lblTieuDe.setText("ĐĂNG NHẬP");
        pnlTieuDe.add(lblTieuDe);
        lblTieuDe.setBounds(15, 10, 360, 26);

        lblMoTa.setText("Hệ thống quản lý nhà trọ");
        pnlTieuDe.add(lblMoTa);
        lblMoTa.setBounds(15, 37, 360, 20);

        pnlChinh.add(pnlTieuDe);
        pnlTieuDe.setBounds(20, 15, 410, 68);

        lblTenDangNhap.setText("Tên đăng nhập:");
        pnlChinh.add(lblTenDangNhap);
        lblTenDangNhap.setBounds(28, 103, 120, 32);
        pnlChinh.add(txtTenDangNhap);
        txtTenDangNhap.setBounds(155, 103, 270, 34);

        lblMatKhau.setText("Mật khẩu:");
        pnlChinh.add(lblMatKhau);
        lblMatKhau.setBounds(28, 151, 120, 32);
        pnlChinh.add(txtMatKhau);
        txtMatKhau.setBounds(155, 151, 270, 34);

        lblThongBao.setText("Tài khoản mẫu: admin / 123456");
        pnlChinh.add(lblThongBao);
        lblThongBao.setBounds(28, 211, 245, 30);

        btnDangNhap.setText("Đăng nhập");
        pnlChinh.add(btnDangNhap);
        btnDangNhap.setBounds(290, 208, 135, 36);

        getContentPane().add(pnlChinh, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void dangNhap() {
        char[] matKhau = txtMatKhau.getPassword();
        try {
            String hoTen = taiKhoanDAO.dangNhap(
                    txtTenDangNhap.getText().trim(), matKhau);
            if (hoTen == null) {
                lblThongBao.setText("Sai tên đăng nhập hoặc mật khẩu!");
                lblThongBao.setForeground(new Color(170, 55, 45));
                txtMatKhau.setText("");
                return;
            }

            dispose();
            new QuanLyNhaTro().setVisible(true);
        } catch (SQLException loi) {
            JOptionPane.showMessageDialog(this,
                    "Không kết nối được CSDL:\n" + loi.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(matKhau, '0');
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDangNhap;
    private javax.swing.JLabel lblMatKhau;
    private javax.swing.JLabel lblMoTa;
    private javax.swing.JLabel lblTenDangNhap;
    private javax.swing.JLabel lblThongBao;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JPanel pnlChinh;
    private javax.swing.JPanel pnlTieuDe;
    private javax.swing.JPasswordField txtMatKhau;
    private javax.swing.JTextField txtTenDangNhap;
    // End of variables declaration//GEN-END:variables
}


