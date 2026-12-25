package app.db;
import java.sql.*;
public class DBConnect {
    private static final String URL = "jdbc:mysql://localhost:3306/quanlynhatro_demo?useUnicode=true&characterEncoding=UTF-8";
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, System.getProperty("db.user", "root"), System.getProperty("db.password", ""));
    }
}
