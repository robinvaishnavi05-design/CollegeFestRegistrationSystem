
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.sql.*;

public class AdminRegistrationsPage extends Application {

    private VBox registrationList;

    @Override
    public void start(Stage stage) {

        Button backBtn = createButton("← BACK TO DASHBOARD");
        backBtn.setOnAction(e -> new AdminDashboard().start(stage));

        Label title = new Label("EVENT REGISTRATIONS");
        title.setFont(Font.font("Arial", 30));
        title.setTextFill(Color.WHITE);

        Label subtitle = new Label(
            "Individual and group participant bookings"
        );
        subtitle.setTextFill(Color.web("#FFD1E8"));

        registrationList = new VBox(15);
        registrationList.setPadding(new Insets(20));

        ScrollPane scrollPane = new ScrollPane(registrationList);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent;");

        Button refresh = createButton("REFRESH REGISTRATIONS");
        refresh.setOnAction(e -> loadRegistrations());

        HBox topBar = new HBox(backBtn);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(15, 25, 0, 25));

        VBox content = new VBox(
            18, title, subtitle, scrollPane, refresh
        );
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(25));

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(content);

        root.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, " +
            "#210014, #59002F, #A00060, #E60073, #8A155F);"
        );

        stage.setTitle("College Fest - Event Registrations");
        stage.setScene(new Scene(root, 1000, 700));
        stage.show();

        loadRegistrations();
    }

    private void loadRegistrations() {

        registrationList.getChildren().clear();

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                showMessage("Database connection failed.");
                return;
            }

            int count = 0;

            // INDIVIDUAL REGISTRATIONS
            String individualSql =
                "SELECT p.participant_name, p.email, p.phone, " +
                "f.event_name, f.event_date, f.event_time, f.venue " +
                "FROM participants p " +
                "JOIN fest_events f ON p.event_id = f.event_id " +
                "ORDER BY f.event_date";

            try (PreparedStatement ps =
                    con.prepareStatement(individualSql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    count++;

                    Label details = new Label(
                        "INDIVIDUAL REGISTRATION " + count + "\n\n" +
                        "Participant: " + rs.getString("participant_name") +
                        "\nEmail: " + rs.getString("email") +
                        "\nPhone: " + rs.getString("phone") +
                        "\n\nEvent: " + rs.getString("event_name") +
                        "\nDate: " + rs.getDate("event_date") +
                        "\nTime: " + rs.getTime("event_time") +
                        "\nVenue: " + rs.getString("venue")
                    );

                    styleCard(details);
                    registrationList.getChildren().add(details);
                }
            }

            // GROUP REGISTRATIONS
            String groupSql =
                "SELECT t.team_name, t.leader_email, " +
                "m.participant_name, m.email, m.phone, m.member_role, " +
                "f.event_name, f.event_date, f.event_time, f.venue " +
                "FROM group_teams t " +
                "JOIN group_team_members m ON t.team_id = m.team_id " +
                "JOIN fest_events f ON t.event_id = f.event_id " +
                "ORDER BY f.event_date, t.team_id";

            try (PreparedStatement ps =
                    con.prepareStatement(groupSql);
                 ResultSet rs = ps.executeQuery()) {

                String currentTeam = "";
                StringBuilder teamDetails = new StringBuilder();
                boolean hasTeam = false;

                while (rs.next()) {

                    String teamName = rs.getString("team_name");

                    if (hasTeam && !teamName.equals(currentTeam)) {
                        count++;
                        addTeamCard(count, teamDetails.toString());
                        teamDetails.setLength(0);
                    }

                    if (!teamName.equals(currentTeam) || !hasTeam) {

                        currentTeam = teamName;
                        hasTeam = true;

                        teamDetails.append(
                            "GROUP REGISTRATION\n\n" +
                            "Team: " + teamName +
                            "\nEvent: " + rs.getString("event_name") +
                            "\nDate: " + rs.getDate("event_date") +
                            "\nTime: " + rs.getTime("event_time") +
                            "\nVenue: " + rs.getString("venue") +
                            "\nTeam Leader: " + rs.getString("leader_email") +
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

                if (hasTeam) {
                    count++;
                    addTeamCard(count, teamDetails.toString());
                }
            }

            if (count == 0) {
                Label empty = new Label("No registrations found yet.");
                empty.setTextFill(Color.WHITE);
                registrationList.getChildren().add(empty);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            showMessage("Unable to load registrations: " + ex.getMessage());
        }
    }

    private void addTeamCard(int count, String detailsText) {

        Label details = new Label(
            "TEAM REGISTRATION " + count + "\n\n" + detailsText
        );

        styleCard(details);
        registrationList.getChildren().add(details);
    }

    private void styleCard(Label details) {

        details.setTextFill(Color.WHITE);
        details.setFont(Font.font("Arial", 14));
        details.setMaxWidth(Double.MAX_VALUE);
        details.setWrapText(true);
        details.setPadding(new Insets(18));

        details.setStyle(
            "-fx-background-color: linear-gradient(to right, " +
            "#780044, #B00065, #D62987);" +
            "-fx-background-radius: 18;" +
            "-fx-border-color: #FF9ACB;" +
            "-fx-border-radius: 18;"
        );
    }

    private Button createButton(String text) {

        Button button = new Button(text);
        button.setPrefWidth(300);
        button.setPrefHeight(45);
        button.setTextFill(Color.WHITE);
        button.setFont(Font.font("Arial", 14));

        button.setStyle(
            "-fx-background-color: linear-gradient(to right, " +
            "#FF4FA3, #FF007F);" +
            "-fx-background-radius: 25;" +
            "-fx-font-weight: bold;" +
            "-fx-cursor: hand;"
        );

        return button;
    }

    private void showMessage(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
