package trainbooking.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class train_booking {

    private static final String URL = System.getenv().getOrDefault(
            "TRAINBOOKING_DB_URL",
            "jdbc:mysql://localhost:3306/train_booking"
    );
    private static final String USER = System.getenv().getOrDefault("TRAINBOOKING_DB_USER", "root");
    private static final String PASSWORD = System.getenv().getOrDefault("TRAINBOOKING_DB_PASSWORD", "Aman@2420512Kumar@");

    public static Connection getConnection() {
        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("DB Connected");
            return conn;
        } catch (SQLException e) {
            System.err.println("Database connection failed.");
            System.err.println("URL: " + URL);
            System.err.println("User: " + USER);
            System.err.println("Reason: " + e.getMessage());
            return null;
        }
    }
}
