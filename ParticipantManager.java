import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class ParticipantManager {

    public static void registerParticipant(Scanner sc) {

        sc.nextLine(); // Clear previous input

        System.out.println("\n===== PARTICIPANT REGISTRATION =====");

        System.out.print("Enter participant name: ");
        String name = sc.nextLine();
        if (!name.matches("[a-zA-Z ]+")) {
    System.out.println("Invalid name! Enter alphabets only.");
    return;
}

        System.out.print("Enter email: ");
        String email = sc.nextLine();
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
    System.out.println("Invalid email address!");
    return;
}

        System.out.print("Enter phone number: ");
        String phone = sc.nextLine();
        if (!phone.matches("[0-9]{10}")) {
    System.out.println("Invalid phone number! Enter exactly 10 digits.");
    return;
}
       
        System.out.print("Enter Event ID: ");
        int eventId = Integer.parseInt(sc.nextLine());

        String checkQuery = "SELECT max_participants FROM fest_events WHERE event_id = ?";
        String emailCheckQuery = "SELECT * FROM participants WHERE email = ?";
        
try (Connection con = DBConnection.getConnection()) {

    if (con == null) return;
    PreparedStatement emailCheck = con.prepareStatement(emailCheckQuery);
emailCheck.setString(1, email);

ResultSet emailResult = emailCheck.executeQuery();

if (emailResult.next()) {
    System.out.println("This email is already registered!");
    return;
}

emailResult.close();
emailCheck.close();

    PreparedStatement check = con.prepareStatement(checkQuery);
    check.setInt(1, eventId);

    ResultSet rs = check.executeQuery();

    if (!rs.next()) {
        System.out.println("Invalid Event ID!");
        return;
    }

    int maxParticipants = rs.getInt("max_participants");

    PreparedStatement count = con.prepareStatement(
        "SELECT COUNT(*) FROM participants WHERE event_id = ?"
    );

    count.setInt(1, eventId);
    ResultSet countResult = count.executeQuery();

    countResult.next();
    int registered = countResult.getInt(1);

    if (registered >= maxParticipants) {
        System.out.println("Sorry! This event is full.");
        return;
    }

    rs.close();
    check.close();
    countResult.close();
    count.close();
    
} catch (Exception e) {
    e.printStackTrace();
    return;
}
        String query = "INSERT INTO participants " +
                "(participant_name, email, phone, event_id) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(query)) {

                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, phone);
                ps.setInt(4, eventId);

                int result = ps.executeUpdate();

                if (result > 0) {
                    System.out.println("Registration Successful!");
                }
            }

        } catch (Exception e) {
            System.out.println("Registration Failed!");
            e.printStackTrace();
        }
    }
}
