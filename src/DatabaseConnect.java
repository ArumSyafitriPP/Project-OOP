import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnect {
    
    // Konfigurasi database PostgreSQL
    private static final String URL = "jdbc:postgresql://localhost:5432/booking_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "031105"; // Ganti dengan password PostgreSQL Anda
   
    public static Connection getConnection() throws SQLException {
        try {
            // Load PostgreSQL JDBC Driver
            Class.forName("org.postgresql.Driver");
            
            // Membuat koneksi ke database
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            
            return conn;
            
        } catch (ClassNotFoundException e) {
            System.err.println("PostgreSQL JDBC Driver tidak ditemukan!");
            e.printStackTrace();
            throw new SQLException("Driver tidak ditemukan", e);
        }
    }

    public static void testConnection() {
        try (Connection conn = getConnection()) {
            if (conn != null) {
                System.out.println("Koneksi ke database berhasil!");
                System.out.println("Database: " + conn.getMetaData().getDatabaseProductName());
                System.out.println("Versi: " + conn.getMetaData().getDatabaseProductVersion());
            }
        } catch (SQLException e) {
            System.err.println(" Koneksi ke database gagal!");
            e.printStackTrace();
        }
    }
    
    public static void main(String[] args) {
        testConnection();
    }
}