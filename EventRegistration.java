
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class EventRegistration {

    public static String registerParticipant(
            String participantEmail, String eventName) {

        String findEvent =
            "SELECT event_id, max_participants FROM fest_events WHERE event_name = ?";

        String checkExistingRegistration =
            "SELECT event_id FROM participants WHERE email = ?";

        String countParticipants =
            "SELECT COUNT(*) FROM participants WHERE event_id = ?";

        String insertParticipant =
            "INSERT INTO participants (participant_name, email, phone, event_id) " +
            "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return "Database connection failed.";
            }

            int eventId;
            int maxParticipants;

            // Find event
            try (PreparedStatement ps = con.prepareStatement(findEvent)) {

                ps.setString(1, eventName);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        return "Event not found.";
                    }

                    eventId = rs.getInt("event_id");
                    maxParticipants = rs.getInt("max_participants");
                }
            }

            String participantName;
            String phone;

            // Get participant details
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT participant_name, phone FROM participant_accounts WHERE email = ?")) {

                ps.setString(1, participantEmail);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        return "Participant account not found.";
                    }

                    participantName = rs.getString("participant_name");
                    phone = rs.getString("phone");
                }
            }

            // Check whether participant has already registered
            try (PreparedStatement ps =
                    con.prepareStatement(checkExistingRegistration)) {

                ps.setString(1, participantEmail);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        return "This email is already registered for an event. " +
                               "Each participant can register for only ONE event " +
                               "in the entire fest.";
                    }
                }
            }

            // Check event capacity
            try (PreparedStatement ps = con.prepareStatement(countParticipants)) {

                ps.setInt(1, eventId);

                try (ResultSet rs = ps.executeQuery()) {

                    rs.next();

                    if (maxParticipants > 0 &&
                        rs.getInt(1) >= maxParticipants) {

                        return "Sorry! This event is full.";
                    }
                }
            }

            // Register participant
            try (PreparedStatement ps = con.prepareStatement(insertParticipant)) {

                ps.setString(1, participantName);
                ps.setString(2, participantEmail);
                ps.setString(3, phone);
                ps.setInt(4, eventId);

                ps.executeUpdate();
            }

            return "Registration successful!";

        } catch (Exception ex) {

            ex.printStackTrace();
            return "Something went wrong. Please try again.";
        }
    }
}
