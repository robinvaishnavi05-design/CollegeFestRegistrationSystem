
import java.util.Scanner;

public class TestAdmin {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Admin Email: ");
        String email = sc.nextLine();

        System.out.print("Enter Admin Password: ");
        String password = sc.nextLine();

        boolean success = AdminAuth.login(email, password);

        if (success) {
            System.out.println("Admin Login Successful!");
        } else {
            System.out.println("Invalid Email or Password!");
        }

        sc.close();
    }
}
