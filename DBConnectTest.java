import java.sql.Connection;
import java.sql.SQLException;

// Jalankan file ini untuk mengecek apakah koneksi ke database berhasil
public class DBConnectTest {
    public static void main(String[] args) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.println("Koneksi database BERHASIL");
        } catch (SQLException e) {
            System.out.println("Koneksi database GAGAL: " + e.getMessage());
        }
    }
}