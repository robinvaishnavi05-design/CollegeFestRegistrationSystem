
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class ParticipantViewer {

    public static void viewParticipants(Scanner sc) {

       

        System.out.println("\n===== VIEW PARTICIPANTS =====");
        System.out.println("1. View All Participants");
        System.out.println("2. View Participants By Event");
        System.out.print("Enter your choice: ");

        int choice = Integer.parseInt(sc.nextLine());

        String query;

        if (choice == 1) {
            query = "SELECT p.participant_id, p.participant_name, " +
                    "p.email, p.phone, e.event_name " +
                    "FROM participants p " +
                    "JOIN fest_events e ON p.event_id = e.event_id";
        } else if (choice == 2) {
            System.out.print("Enter Event ID: ");
            int eventId = Integer.parseInt(sc.nextLine());

            query = "SELECT p.participant_id, p.participant_name, " +
                    "p.email, p.phone, e.event_name " +
                    "FROM participants p " +
                    "JOIN fest_events e ON p.event_id = e.event_id " +
                    "WHERE p.event_id = " + eventId;
        } else {
            System.out.println("Invalid choice!");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            try (PreparedStatement ps = con.prepareStatement(query);
                 ResultSet rs = ps.executeQuery()) {

                System.out.println("\n===== REGISTERED PARTICIPANTS =====");

                boolean found = false;

                while (rs.next()) {
                    found = true;

                    System.out.println("Participant ID: " +
                            rs.getInt("participant_id"));
                    System.out.println("Name: " +
                            rs.getString("participant_name"));
                    System.out.println("Email: " +
                            rs.getString("email"));
                    System.out.println("Phone: " +
                            rs.getString("phone"));
                    System.out.println("Event: " +
                            rs.getString("event_name"));
                    System.out.println("--------------------------------");
                }

                if (!found) {
                    System.out.println("No participants found.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
