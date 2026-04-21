package trainbooking.dao;

import trainbooking.db.train_booking;
import trainbooking.models.User;
import trainbooking.utils.PasswordUtils;

import java.sql.*;

public class UserDAO {

    // LOGIN
    public User login(String email, String password) {
        try (Connection conn = train_booking.getConnection()) {

            String sql = "SELECT * FROM users WHERE email = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                String storedHash = rs.getString("password_hash");

                if (storedHash != null && PasswordUtils.verifyPassword(password, storedHash)) {

                    User user = new User();
                    user.setId(rs.getInt("id"));
                    user.setFullName(rs.getString("full_name"));
                    user.setEmail(rs.getString("email"));
                    user.setPhone(rs.getString("phone"));

                    // 🔥 FIXED ADMIN LOGIC
                    boolean isAdmin = rs.getInt("is_admin") == 1;
                    user.setRole(isAdmin ? "ADMIN" : "USER");

                    return user;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    // REGISTER
    public boolean register(User user, String plainPassword) {
        try (Connection conn = train_booking.getConnection()) {

            String sql = "INSERT INTO users (full_name, email, phone, password_hash, is_admin) VALUES (?, ?, ?, ?, ?)";

            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());

            // 🔥 HASH PASSWORD
            String hashed = PasswordUtils.hashPassword(plainPassword);
            ps.setString(4, hashed);

            ps.setInt(5, 0); // normal user

            int rows = ps.executeUpdate();

            System.out.println("Inserted rows: " + rows);

            return rows > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // CHECK EMAIL
    public boolean emailExists(String email) {
        try (Connection conn = train_booking.getConnection()) {

            String sql = "SELECT id FROM users WHERE email = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}