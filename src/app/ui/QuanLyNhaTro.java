package app.ui;

// Dùng các lớp thư viện chuẩn của Java.
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.Map;
import java.util.function.Supplier;
// Dùng các thành phần Swing để tạo giao diện.
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

// Cửa sổ chính chứa các tab chức năng dành cho chủ trọ.
public class QuanLyNhaTro extends JFrame {

    // Hàm khởi tạo cửa sổ chính, bố trí tab và nạp màn hình đầu.
    public QuanLyNhaTro() {
        // Tạo các thành phần giao diện từ mã NetBeans sinh.
        initComponents();

        // Tạo khoảng đệm quanh vùng hiển thị.
        tabs.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        // Đặt cỡ chữ và kiểu chữ cho tiêu đề.
        lblTieuDe.setFont(new Font("Segoe UI", Font.BOLD, 23));
        // Đặt màu chữ của tiêu đề.
        lblTieuDe.setForeground(Color.WHITE);
        // Đặt màu nền của vùng tiêu đề.
        pnlTieuDe.setBackground(new Color(27, 48, 68));
        // Tạo khoảng đệm quanh vùng hiển thị.
        pnlTieuDe.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        // Giới hạn độ thu nhỏ để các thành phần còn đủ chỗ hiển thị.
        setMinimumSize(new Dimension(850, 520));
        // Đặt kích thước ban đầu của cửa sổ khi chạy.
        setSize(1050, 650);
        // Căn cửa sổ ở giữa màn hình.
        setLocationRelativeTo(null);

        // Ở chế độ Design, dựng giao diện mà không cần truy vấn database.
        if (!java.beans.Beans.isDesignTime()) {
            ganCacManHinh();
        }
    }

    // Gắn từng tab với hàm tạo form tương ứng khi mở lần đầu.
    private void ganCacManHinh() {
        // Mỗi panel trong tab gắn với một hàm tạo form qua cú pháp TênLớp::new.
        Map<JPanel, Supplier<? extends JPanel>> cacManHinh = Map.ofEntries(
                Map.entry(pnlPhong, PhongForm::new),
                Map.entry(pnlNguoiThue, NguoiThueForm::new),
                Map.entry(pnlHopDong, HopDongForm::new),
                Map.entry(pnlHoaDon, HoaDonForm::new),
                Map.entry(pnlSuCo, SuCoForm::new),
                Map.entry(pnlDichVu, DichVuForm::new),
                Map.entry(pnlSuDungDichVu, SuDungDichVuForm::new),
                Map.entry(pnlLichXemTro, LichXemTroForm::new),
                Map.entry(pnlXe, XeForm::new),
                Map.entry(pnlNoiQuy, NoiQuyForm::new),
                Map.entry(pnlViPhamNoiQuy, ViPhamNoiQuyForm::new),
                Map.entry(pnlTaiSan, TaiSanForm::new),
                Map.entry(pnlNhaCungCap, NhaCungCapForm::new),
                Map.entry(pnlDonGiaDienNuoc, DonGiaDienNuocForm::new),
                Map.entry(pnlChiSoDienNuoc, ChiSoDienNuocForm::new)
        );
        // Mỗi lần đổi tab, mở form nếu nội dung chưa được nạp.
        tabs.addChangeListener(suKien -> moTab(cacManHinh));
        moTab(cacManHinh);
    }

    // Gắn nội dung vào tab đang chọn khi tab chưa có form.
    private void moTab(Map<JPanel, Supplier<? extends JPanel>> cacManHinh) {
        if (tabs.getSelectedComponent() instanceof JPanel tab
                && tab.getComponentCount() == 0 && cacManHinh.containsKey(tab)) {
            // Gọi hàm tạo đã đăng ký rồi đặt form vào giữa panel của tab.
            tab.add(cacManHinh.get(tab).get(), BorderLayout.CENTER);
            // Tính lại bố cục sau khi vừa thêm form.
            tab.revalidate();
            // Vẽ lại tab để nội dung vừa thêm xuất hiện.
            tab.repaint();
        }
    }

    @SuppressWarnings("unchecked")
    // NetBeans tạo giao diện ở đây theo thiết kế của tệp .form. Chỉnh bằng tab Design.
    // new tạo thành phần, add gắn vào vùng chứa và setBounds đặt vị trí, kích thước.
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTieuDe = new javax.swing.JPanel();
        lblTieuDe = new javax.swing.JLabel();
        tabs = new javax.swing.JTabbedPane();
        pnlPhong = new javax.swing.JPanel();
        pnlNguoiThue = new javax.swing.JPanel();
        pnlHopDong = new javax.swing.JPanel();
        pnlHoaDon = new javax.swing.JPanel();
        pnlSuCo = new javax.swing.JPanel();
        pnlDichVu = new javax.swing.JPanel();
        pnlSuDungDichVu = new javax.swing.JPanel();
        pnlLichXemTro = new javax.swing.JPanel();
        pnlXe = new javax.swing.JPanel();
        pnlNoiQuy = new javax.swing.JPanel();
        pnlViPhamNoiQuy = new javax.swing.JPanel();
        pnlTaiSan = new javax.swing.JPanel();
        pnlNhaCungCap = new javax.swing.JPanel();
        pnlDonGiaDienNuoc = new javax.swing.JPanel();
        pnlChiSoDienNuoc = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Quản lý nhà trọ");

        getContentPane().setLayout(new java.awt.BorderLayout());

        pnlTieuDe.setLayout(new java.awt.BorderLayout());

        lblTieuDe.setText("QUẢN LÝ NHÀ TRỌ");
        pnlTieuDe.add(lblTieuDe);

        getContentPane().add(pnlTieuDe, java.awt.BorderLayout.NORTH);

        tabs.setTabLayoutPolicy(javax.swing.JTabbedPane.SCROLL_TAB_LAYOUT);
        pnlPhong.setLayout(new java.awt.BorderLayout());
        tabs.addTab("Phòng", pnlPhong);
        pnlNguoiThue.setLayout(new java.awt.BorderLayout());
        tabs.addTab("Người thuê", pnlNguoiThue);
        pnlHopDong.setLayout(new java.awt.BorderLayout());
        tabs.addTab("Hợp đồng", pnlHopDong);
        pnlHoaDon.setLayout(new java.awt.BorderLayout());
        tabs.addTab("Hóa đơn", pnlHoaDon);
        pnlSuCo.setLayout(new java.awt.BorderLayout());
        tabs.addTab("Sự cố", pnlSuCo);
        pnlDichVu.setLayout(new java.awt.BorderLayout());
        tabs.addTab("Dịch vụ", pnlDichVu);
        pnlSuDungDichVu.setLayout(new java.awt.BorderLayout());
        tabs.addTab("Sử dụng dịch vụ", pnlSuDungDichVu);
        pnlLichXemTro.setLayout(new java.awt.BorderLayout());
        tabs.addTab("Lịch xem trọ", pnlLichXemTro);
        pnlXe.setLayout(new java.awt.BorderLayout());
        tabs.addTab("Xe", pnlXe);
        pnlNoiQuy.setLayout(new java.awt.BorderLayout());
        tabs.addTab("Nội quy", pnlNoiQuy);
        pnlViPhamNoiQuy.setLayout(new java.awt.BorderLayout());
        tabs.addTab("Vi phạm nội quy", pnlViPhamNoiQuy);
        pnlTaiSan.setLayout(new java.awt.BorderLayout());
        tabs.addTab("Tài sản chung", pnlTaiSan);
        pnlNhaCungCap.setLayout(new java.awt.BorderLayout());
        tabs.addTab("Nhà cung cấp", pnlNhaCungCap);
        pnlDonGiaDienNuoc.setLayout(new java.awt.BorderLayout());
        tabs.addTab("Đơn giá điện nước", pnlDonGiaDienNuoc);
        pnlChiSoDienNuoc.setLayout(new java.awt.BorderLayout());
        tabs.addTab("Chỉ số điện nước", pnlChiSoDienNuoc);

        getContentPane().add(tabs, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Khởi tạo cửa sổ trên luồng sự kiện của Swing.
    public static void main(String[] args) {
        // Mở cửa sổ quản lý nhà trọ.
        SwingUtilities.invokeLater(() -> new QuanLyNhaTro().setVisible(true));
    }



    // Các biến dưới đây là thành phần được tạo trong initComponents.
    // lbl là nhãn, txt là ô nhập, cbo là danh sách chọn, spn là ô số hoặc ngày.
    // btn là nút, pnl là panel, tbl là bảng và scr là vùng cuộn.
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JPanel pnlPhong;
    private javax.swing.JPanel pnlNguoiThue;
    private javax.swing.JPanel pnlHopDong;
    private javax.swing.JPanel pnlHoaDon;
    private javax.swing.JPanel pnlSuCo;
    private javax.swing.JPanel pnlDichVu;
    private javax.swing.JPanel pnlSuDungDichVu;
    private javax.swing.JPanel pnlLichXemTro;
    private javax.swing.JPanel pnlXe;
    private javax.swing.JPanel pnlNoiQuy;
    private javax.swing.JPanel pnlViPhamNoiQuy;
    private javax.swing.JPanel pnlTaiSan;
    private javax.swing.JPanel pnlNhaCungCap;
    private javax.swing.JPanel pnlDonGiaDienNuoc;
    private javax.swing.JPanel pnlChiSoDienNuoc;
    private javax.swing.JPanel pnlTieuDe;
    private javax.swing.JTabbedPane tabs;
    // End of variables declaration//GEN-END:variables
}




