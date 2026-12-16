
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Scanner;

public class AdminPasswordReset {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("===== ADMIN PASSWORD RESET =====");

        System.out.print("Enter Admin Email: ");
        String email = sc.nextLine().trim();

        System.out.print("Enter New Password: ");
        String password = sc.nextLine();

        if (password.length() < 8) {
            System.out.println("Password must contain at least 8 characters.");
            sc.close();
            return;
        }

        String sql =
            "UPDATE admin_accounts SET password_hash = ? WHERE email = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                System.out.println("Database connection failed.");
                return;
            }

            String hashedPassword = PasswordUtil.hashPassword(password);

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, hashedPassword);
                ps.setString(2, email);

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    System.out.println("Admin password reset successfully!");
                } else {
                    System.out.println("Admin email not found.");
                }
            }

        } catch (Exception e) {
            System.out.println("Error resetting password.");
            e.printStackTrace();
        } finally {
            sc.close();
        }
    }
}
