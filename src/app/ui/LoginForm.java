package app.ui;

// Dùng model, DAO hoặc lớp kết nối của dự án.
import app.dao.TaiKhoanDAO;
// Dùng các lớp thư viện chuẩn của Java.
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.Arrays;
// Dùng các thành phần Swing để tạo giao diện.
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
    // Đối tượng DAO để làm việc với dữ liệu tài khoản.
    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
    // Hằng màu giao diện được biểu diễn bằng ba thành phần RGB.
    private static final Color MAU_TIEU_DE = new Color(27, 48, 68);
    // Hằng màu giao diện được biểu diễn bằng ba thành phần RGB.
    private static final Color MAU_NUT = new Color(14, 110, 105);
    // Hằng màu giao diện được biểu diễn bằng ba thành phần RGB.
    private static final Color MAU_CHU = new Color(35, 53, 67);



    // Hàm khởi tạo cửa sổ đăng nhập và gắn nút xử lý.
    public LoginForm() {
        // Tạo các thành phần giao diện từ mã NetBeans sinh.
        initComponents();
        // Nhấn Enter sẽ kích hoạt nút Đăng nhập.
        getRootPane().setDefaultButton(btnDangNhap);
        // Bấm Đăng nhập để kiểm tra thông tin đã nhập.
        btnDangNhap.addActionListener(suKien -> dangNhap());
        // Đặt hành vi của cửa sổ khi bấm nút đóng.
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        // Đặt kích thước ban đầu của cửa sổ khi chạy.
        setSize(470, 310);
        // Giới hạn độ thu nhỏ để các thành phần còn đủ chỗ hiển thị.
        setMinimumSize(new Dimension(450, 300));
        // Căn cửa sổ ở giữa màn hình.
        setLocationRelativeTo(null);
    }

    @SuppressWarnings("unchecked")
    // NetBeans tạo giao diện ở đây theo thiết kế của tệp .form. Chỉnh bằng tab Design.
    // new tạo thành phần, add gắn vào vùng chứa và setBounds đặt vị trí, kích thước.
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

    // Đọc thông tin đăng nhập, gọi DAO rồi mở màn hình chính nếu đúng.
    private void dangNhap() {
        // Đọc mật khẩu dưới dạng mảng ký tự để có thể xóa sau khi dùng.
        char[] matKhau = txtMatKhau.getPassword();
        try {
            // Gửi tên và mật khẩu vừa nhập cho DAO kiểm tra.
            String hoTen = taiKhoanDAO.dangNhap(
                    // Đọc tên đăng nhập và bỏ khoảng trắng ở hai đầu.
                    txtTenDangNhap.getText().trim(), matKhau);
            // DAO trả null nếu tên đăng nhập hoặc mật khẩu không khớp.
            if (hoTen == null) {
                lblThongBao.setText("Sai tên đăng nhập hoặc mật khẩu!");
                lblThongBao.setForeground(new Color(170, 55, 45));
                // Làm trống ô mật khẩu.
                txtMatKhau.setText("");
                return;
            }

            // Đóng cửa sổ đăng nhập khi xác thực thành công.
            dispose();
            // Mở cửa sổ quản lý nhà trọ.
            new QuanLyNhaTro().setVisible(true);
        } catch (SQLException loi) {
            // Nhận lỗi từ DAO và đưa thông báo lên form.
            // Hiện thông báo kết quả hoặc lỗi cho người dùng.
            JOptionPane.showMessageDialog(this,
                    "Không kết nối được CSDL:\n" + loi.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        } finally {
            // Ghi đè mảng ký tự sau khi đối chiếu xong.
            Arrays.fill(matKhau, '0');
        }
    }

    // Khởi tạo cửa sổ trên luồng sự kiện của Swing.
    public static void main(String[] args) {
        // Xếp việc mở cửa sổ vào luồng sự kiện của Swing.
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }

    // Các biến dưới đây là thành phần được tạo trong initComponents.
    // lbl là nhãn, txt là ô nhập, cbo là danh sách chọn, spn là ô số hoặc ngày.
    // btn là nút, pnl là panel, tbl là bảng và scr là vùng cuộn.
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


