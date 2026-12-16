
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Scanner;

public class AdminSetup {

    public static void createAdmin(
            String name, String email, String password) {

        String sql = "INSERT INTO admin_accounts "
                + "(admin_name, email, password_hash) VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String hashedPassword = PasswordUtil.hashPassword(password);

            ps.setString(1, name.trim());
            ps.setString(2, email.trim().toLowerCase());
            ps.setString(3, hashedPassword);

            ps.executeUpdate();
            System.out.println("Admin account created successfully!");

        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            System.out.println("This admin email already exists!");

        } catch (Exception e) {
            System.out.println("Admin setup failed: " + e.getMessage());
        }
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Admin Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Admin Email: ");
        String email = sc.nextLine();

        System.out.print("Create Admin Password: ");
        String password = sc.nextLine();

        createAdmin(name, email, password);

        sc.close();
    }
}
