
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;


public class GroupRegistration {

    public static String registerTeam(
            String teamName,
            int eventId,
            String leaderEmail,
            String[] names,
            String[] emails,
            String[] phones) {

        if (teamName == null || teamName.trim().isEmpty()) {
            return "Please enter a team name.";
        }

        if (names == null || emails == null || phones == null
                || names.length < 2 || names.length > 4
                || names.length != emails.length
                || names.length != phones.length) {
            return "A team must have 2 to 4 members.";
        }

        if (leaderEmail == null || emails[0] == null
                || !leaderEmail.trim().equalsIgnoreCase(
                    emails[0].trim())) {
            return "Participant 1 must be the team leader.";
        }

        for (int i = 0; i < names.length; i++) {

            if (names[i] == null || names[i].trim().isEmpty()
                    || emails[i] == null
                    || !emails[i].trim().matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
                    )
                    || phones[i] == null
                    || !phones[i].matches("\\d{10}")) {
                return "Please check all member details.";
            }

            for (int j = 0; j < i; j++) {
                if (emails[i].trim().equalsIgnoreCase(
                        emails[j].trim())) {
                    return "Duplicate email found in the team.";
                }
            }
        }

        String eventQuery =
            "SELECT event_type, min_team_size, max_team_size, max_teams " +
            "FROM fest_events WHERE event_id = ? FOR UPDATE";

        String countQuery =
            "SELECT COUNT(*) FROM group_teams WHERE event_id = ?";

        String teamQuery =
            "INSERT INTO group_teams " +
            "(team_name, event_id, leader_email) VALUES (?, ?, ?)";

        String memberQuery =
            "INSERT INTO group_team_members " +
            "(team_id, participant_name, email, phone, member_role) " +
            "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return "Database connection failed.";
            }

            con.setAutoCommit(false);

            try {

                int minSize;
                int maxSize;
                int maxTeams;

                // Lock the event row while checking the team limit.
                try (PreparedStatement ps =
                        con.prepareStatement(eventQuery)) {

                    ps.setInt(1, eventId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()
                                || !"GROUP".equalsIgnoreCase(
                                    rs.getString("event_type"))) {
                            con.rollback();
                            return "This is not a group event.";
                        }

                        minSize = rs.getInt("min_team_size");
                        maxSize = rs.getInt("max_team_size");
                        maxTeams = rs.getInt("max_teams");

                        if (rs.wasNull() || maxTeams <= 0) {
                            con.rollback();
                            return "Admin has not configured the team limit.";
                        }
                    }
                }

                // Check team member limits.
                if (names.length < minSize || names.length > maxSize) {
                    con.rollback();

                    return "Team size must be between "
                            + minSize + " and " + maxSize + ".";
                }

                // Check maximum number of teams.
                try (PreparedStatement ps =
                        con.prepareStatement(countQuery)) {

                    ps.setInt(1, eventId);

                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();

                        int registeredTeams = rs.getInt(1);

                        if (registeredTeams >= maxTeams) {
                            con.rollback();

                            return "Sorry! Maximum number of teams "
                                    + "for this event has been reached.";
                        }
                    }
                }

                // Prevent duplicate group registrations.
                String duplicateQuery =
                    "SELECT COUNT(*) FROM group_team_members " +
                    "WHERE email = ?";

                // Prevent individual and group double registration.
                String individualQuery =
                    "SELECT COUNT(*) FROM participants WHERE email = ?";

                for (String email : emails) {

                    try (PreparedStatement ps =
                            con.prepareStatement(duplicateQuery)) {

                        ps.setString(1, email.trim());

                        try (ResultSet rs = ps.executeQuery()) {
                            rs.next();

                            if (rs.getInt(1) > 0) {
                                con.rollback();

                                return email
                                    + " is already registered in a team.";
                            }
                        }
                    }

                    try (PreparedStatement ps =
                            con.prepareStatement(individualQuery)) {

                        ps.setString(1, email.trim());

                        try (ResultSet rs = ps.executeQuery()) {
                            rs.next();

                            if (rs.getInt(1) > 0) {
                                con.rollback();

                                return email
                                    + " is already registered individually.";
                            }
                        }
                    }
                }

                // Create the team.
                int teamId;

                try (PreparedStatement ps = con.prepareStatement(
                        teamQuery,
                        PreparedStatement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, teamName.trim());
                    ps.setInt(2, eventId);
                    ps.setString(3, leaderEmail.trim());

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new Exception("Could not create team.");
                        }

                        teamId = keys.getInt(1);
                    }
                }

                // Save all team members.
                try (PreparedStatement ps =
                        con.prepareStatement(memberQuery)) {

                    for (int i = 0; i < names.length; i++) {

                        ps.setInt(1, teamId);
                        ps.setString(2, names[i].trim());
                        ps.setString(3, emails[i].trim());
                        ps.setString(4, phones[i].trim());

                        ps.setString(5,
                            i == 0 ? "LEADER" : "MEMBER");

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                con.commit();

                return "Team registered successfully!";

            } catch (Exception e) {

                con.rollback();
                e.printStackTrace();

                return "Team registration failed: " + e.getMessage();
            }

        } catch (Exception e) {

            e.printStackTrace();

            return "Database error: " + e.getMessage();
        }
    }
}
