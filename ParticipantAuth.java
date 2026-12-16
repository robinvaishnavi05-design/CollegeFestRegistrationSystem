
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ParticipantAuth {

    // PARTICIPANT REGISTRATION
    public static boolean register(
            String name, String email, String phone, String password) {

        if (name == null || name.trim().isEmpty()
                || email == null || !email.matches("^[\\w.+-]+@[\\w.-]+\\.[A-Za-z]{2,}$")
                || phone == null || !phone.matches("\\d{10}")
                || password == null || password.length() < 8) {

            System.out.println("Invalid details. Check your inputs.");
            return false;
        }

        String sql = "INSERT INTO participant_accounts "
                + "(participant_name, email, phone, password_hash) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String hashedPassword = PasswordUtil.hashPassword(password);

            ps.setString(1, name.trim());
            ps.setString(2, email.trim().toLowerCase());
            ps.setString(3, phone);
            ps.setString(4, hashedPassword);

            ps.executeUpdate();

            System.out.println("Account created successfully!");
            return true;

        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            System.out.println("This email is already registered!");
            return false;

        } catch (Exception e) {
            System.out.println("Registration failed: " + e.getMessage());
            return false;
        }
    }

    // PARTICIPANT LOGIN
    public static boolean login(String email, String password) {

        String sql = "SELECT password_hash FROM participant_accounts "
                + "WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email.trim().toLowerCase());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");

                    if (PasswordUtil.verifyPassword(password, storedHash)) {
                        System.out.println("Login successful!");
                        return true;
                    }
                }
            }

            System.out.println("Invalid email or password.");
            return false;

        } catch (Exception e) {
            System.out.println("Login failed: " + e.getMessage());
            return false;
        }
    }
}

