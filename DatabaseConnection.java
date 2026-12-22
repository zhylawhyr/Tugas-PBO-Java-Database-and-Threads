import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    // Sesuaikan dengan MySQL kamu (bawaan XAMPP: user root, password kosong)
    private static final String URL = "jdbc:mysql://localhost:3306/ExpenseApp";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}