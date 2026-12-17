
import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.sql.*;

public class AdminGroupRegistrationsPage extends Application {

    private VBox registrationList;

    @Override
    public void start(Stage stage) {

        Button back = new Button("← BACK TO DASHBOARD");
        back.setOnAction(e -> new AdminDashboard().start(stage));

        Label title = new Label("GROUP REGISTRATIONS");
        title.setFont(Font.font("Arial", 30));
        title.setTextFill(Color.WHITE);

        Label subtitle = new Label(
            "All registered teams and their participants"
        );
        subtitle.setTextFill(Color.LIGHTPINK);

        registrationList = new VBox(15);
        registrationList.setPadding(new Insets(20));

        ScrollPane scroll = new ScrollPane(registrationList);
        scroll.setFitToWidth(true);

        Button refresh = new Button("REFRESH REGISTRATIONS");
        refresh.setOnAction(e -> loadRegistrations());

        VBox content = new VBox(20, title, subtitle, scroll, refresh);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(25));

        BorderPane root = new BorderPane();
        root.setTop(back);
        BorderPane.setMargin(back, new Insets(20));
        root.setCenter(content);

        root.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, " +
            "#210014, #59002F, #A00060, #E60073);"
        );

        stage.setTitle("Group Registrations");
        stage.setScene(new Scene(root, 1000, 700));
        stage.show();

        loadRegistrations();
    }

    private void loadRegistrations() {

        registrationList.getChildren().clear();

        String sql =
            "SELECT t.team_id, t.team_name, t.leader_email, " +
            "m.participant_name, m.email, m.phone, m.member_role, " +
            "f.event_name, f.event_date, f.event_time, f.venue " +
            "FROM group_teams t " +
            "JOIN group_team_members m ON t.team_id = m.team_id " +
            "JOIN fest_events f ON t.event_id = f.event_id " +
            "ORDER BY t.team_id, m.member_id";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                int count = 0;
                int currentTeamId = -1;
                StringBuilder teamDetails = new StringBuilder();

                while (rs.next()) {

                    int teamId = rs.getInt("team_id");

                    if (currentTeamId != -1 && teamId != currentTeamId) {
                        count++;
                        addTeamCard(count, teamDetails.toString());
                        teamDetails.setLength(0);
                    }

                    if (teamId != currentTeamId) {

                        currentTeamId = teamId;

                        teamDetails.append(
                            "TEAM REGISTRATION " + (count + 1) +
                            "\n\nTEAM NAME: " + rs.getString("team_name") +
                            "\nEVENT: " + rs.getString("event_name") +
                            "\nDATE: " + rs.getDate("event_date") +
                            "\nTIME: " + rs.getTime("event_time") +
                            "\nVENUE: " + rs.getString("venue") +
                            "\nTEAM LEADER: " + rs.getString("leader_email") +
                            "\n\nTEAM MEMBERS\n"
                        );
                    }

                    teamDetails.append(
                        "\nName: " + rs.getString("participant_name") +
                        "\nEmail: " + rs.getString("email") +
                        "\nPhone: " + rs.getString("phone") +
                        "\nRole: " + rs.getString("member_role") +
                        "\n"
                    );
                }

                if (currentTeamId != -1) {
                    count++;
                    addTeamCard(count, teamDetails.toString());
                }

                if (count == 0) {
                    Label empty = new Label(
                        "No group registrations found."
                    );
                    empty.setTextFill(Color.WHITE);
                    registrationList.getChildren().add(empty);
                }
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            showMessage("Unable to load group registrations.");
        }
    }

    private void addTeamCard(int count, String text) {

        Label details = new Label(text);
        details.setTextFill(Color.WHITE);
        details.setFont(Font.font("Arial", 15));
        details.setWrapText(true);
        details.setMaxWidth(Double.MAX_VALUE);
        details.setPadding(new Insets(20));

        details.setStyle(
            "-fx-background-color: linear-gradient(to right, " +
            "#780044, #B00065, #D62987);" +
            "-fx-background-radius: 18;" +
            "-fx-border-color: #FF9ACB;" +
            "-fx-border-radius: 18;"
        );

        registrationList.getChildren().add(details);
    }

    private void showMessage(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
