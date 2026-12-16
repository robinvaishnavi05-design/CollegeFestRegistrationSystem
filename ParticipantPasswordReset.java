
import java.util.Scanner;

public class ParticipantPasswordReset {

    public static void main(String[] args) {

        try (Scanner sc = new Scanner(System.in)) {

            System.out.print("Enter your registered email: ");
            String email = sc.nextLine();

            System.out.print("Enter your new password: ");
            String password = sc.nextLine();

            if (password.length() < 8) {
                System.out.println("Password must contain at least 8 characters.");
                return;
            }

            String hash = PasswordUtil.hashPassword(password);

            try (var con = DBConnection.getConnection()) {

                var ps = con.prepareStatement(
                    "UPDATE participant_accounts SET password_hash = ? WHERE email = ?"
                );

                ps.setString(1, hash);
                ps.setString(2, email);

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    System.out.println("Participant password reset successfully!");
                } else {
                    System.out.println("Email not found!");
                }

            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
