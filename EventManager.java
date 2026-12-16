
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class EventManager {

    public static void viewEvents() {

        String query = "SELECT * FROM fest_events";

        try {
            Connection con = DBConnection.getConnection();

            if (con == null) {
                return;
            }

            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            System.out.println("\n===== AVAILABLE FEST EVENTS =====");

            while (rs.next()) {
                System.out.println("Event ID: " + rs.getInt("event_id"));
                System.out.println("Event Name: " + rs.getString("event_name"));
                System.out.println("Date: " + rs.getDate("event_date"));
                System.out.println("Time: " + rs.getTime("event_time"));
                System.out.println("Venue: " + rs.getString("venue"));
                System.out.println("--------------------------------");
            }

            rs.close();
            stmt.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
