
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class VolunteerManager {

    public static void manageVolunteers(Scanner sc) {

        System.out.println("\n===== MANAGE VOLUNTEERS =====");
        System.out.println("1. Add Volunteer");
        System.out.println("2. View Volunteers");
        System.out.print("Enter your choice: ");

        int choice = Integer.parseInt(sc.nextLine());

        if (choice == 1) {
            addVolunteer(sc);
        } else if (choice == 2) {
            viewVolunteers();
        } else {
            System.out.println("Invalid choice!");
        }
    }

    private static void addVolunteer(Scanner sc) {

        System.out.print("Enter volunteer name: ");
        String name = sc.nextLine();

        System.out.print("Enter email: ");
        String email = sc.nextLine();

        System.out.print("Enter phone number: ");
        String phone = sc.nextLine();

        System.out.print("Enter assigned Event ID: ");
        int eventId = Integer.parseInt(sc.nextLine());

        String query = "INSERT INTO volunteers " +
                "(volunteer_name, email, phone, assigned_event_id) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            try (PreparedStatement ps = con.prepareStatement(query)) {
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, phone);
                ps.setInt(4, eventId);

                ps.executeUpdate();
                System.out.println("Volunteer added successfully!");
            }

        } catch (Exception e) {
            System.out.println("Unable to add volunteer!");
            e.printStackTrace();
        }
    }

    private static void viewVolunteers() {

        String query = "SELECT v.volunteer_id, v.volunteer_name, " +
                "v.email, v.phone, e.event_name " +
                "FROM volunteers v " +
                "JOIN fest_events e ON v.assigned_event_id = e.event_id";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            try (PreparedStatement ps = con.prepareStatement(query);
                 ResultSet rs = ps.executeQuery()) {

                System.out.println("\n===== VOLUNTEER DETAILS =====");

                boolean found = false;

                while (rs.next()) {
                    found = true;
                    System.out.println("ID: " + rs.getInt("volunteer_id"));
                    System.out.println("Name: " + rs.getString("volunteer_name"));
                    System.out.println("Email: " + rs.getString("email"));
                    System.out.println("Phone: " + rs.getString("phone"));
                    System.out.println("Event: " + rs.getString("event_name"));
                    System.out.println("---------------------------");
                }

                if (!found) {
                    System.out.println("No volunteers found.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
