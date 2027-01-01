package app.db;
// Dùng các lớp thư viện chuẩn của Java.
import java.sql.*;
// Lớp dùng chung để mở kết nối đến cơ sở dữ liệu nhà trọ.
public class DBConnect {
    // Địa chỉ JDBC chứa máy chủ, cổng, tên database và chế độ Unicode.
    private static final String URL = "jdbc:mysql://localhost:3306/quanlynhatro_demo?useUnicode=true&characterEncoding=UTF-8";
    // Mở kết nối JDBC mới để DAO gửi lệnh SQL.
    public static Connection getConnection() throws SQLException {
        // Dùng cấu hình db.user và db.password hoặc giá trị mặc định để kết nối.
        return DriverManager.getConnection(URL, System.getProperty("db.user", "root"), System.getProperty("db.password", ""));
    }
}
