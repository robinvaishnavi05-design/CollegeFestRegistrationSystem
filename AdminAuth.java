
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminAuth {

    public static boolean login(String email, String password) {

        String sql = "SELECT password_hash FROM admin_accounts WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email.trim().toLowerCase());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");

                    if (PasswordUtil.verifyPassword(password, storedHash)) {
                        System.out.println("Admin login successful!");
                        return true;
                    }
                }
            }

            System.out.println("Invalid admin email or password.");
            return false;

        } catch (Exception e) {
            System.out.println("Admin login failed: " + e.getMessage());
            return false;
        }
    }
}
