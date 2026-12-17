
import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.sql.*;

public class MyRegistrationsPage extends Application {

    private String participantEmail = "";

    public void setParticipantEmail(String email) {
        participantEmail = email;
    }

    @Override
    public void start(Stage stage) {

        Button backBtn = new Button("← BACK");

        backBtn.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-border-color: #FF9ACB;" +
            "-fx-border-width: 1.5;" +
            "-fx-padding: 10 25;" +
            "-fx-background-radius: 20;" +
            "-fx-border-radius: 20;" +
            "-fx-cursor: hand;"
        );

        backBtn.setOnAction(e -> {
            ParticipantDashboard dashboard =
                new ParticipantDashboard();
            dashboard.setParticipantEmail(participantEmail);
            dashboard.start(stage);
        });

        Label heading = new Label("MY EVENT REGISTRATIONS");
        heading.setFont(Font.font("Arial", 30));
        heading.setTextFill(Color.WHITE);

        VBox registrationList = new VBox(15);
        registrationList.setAlignment(Pos.CENTER);
        registrationList.setPadding(new Insets(20));

        boolean found = false;

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            // INDIVIDUAL REGISTRATIONS
            String individualSql =
                "SELECT f.event_name, f.event_date, " +
                "f.event_time, f.venue " +
                "FROM participants p " +
                "JOIN fest_events f ON p.event_id = f.event_id " +
                "WHERE p.email = ?";

            try (PreparedStatement ps =
                    con.prepareStatement(individualSql)) {

                ps.setString(1, participantEmail);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        found = true;

                        Label event = new Label(
                            "INDIVIDUAL REGISTRATION" +
                            "\nEVENT: " + rs.getString("event_name") +
                            "\nDATE: " + rs.getString("event_date") +
                            "\nTIME: " + rs.getString("event_time") +
                            "\nVENUE: " + rs.getString("venue")
                        );

                        styleCard(event);
                        registrationList.getChildren().add(event);
                    }
                }
            }

            // GROUP REGISTRATIONS
            String groupSql =
                "SELECT t.team_name, t.leader_email, " +
                "m.member_role, f.event_name, f.event_date, " +
                "f.event_time, f.venue " +
                "FROM group_team_members m " +
                "JOIN group_teams t ON m.team_id = t.team_id " +
                "JOIN fest_events f ON t.event_id = f.event_id " +
                "WHERE m.email = ?";

            try (PreparedStatement ps =
                    con.prepareStatement(groupSql)) {

                ps.setString(1, participantEmail);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        found = true;

                        Label event = new Label(
                            "GROUP REGISTRATION" +
                            "\nTEAM: " + rs.getString("team_name") +
                            "\nEVENT: " + rs.getString("event_name") +
                            "\nYOUR ROLE: " + rs.getString("member_role") +
                            "\nTEAM LEADER: " + rs.getString("leader_email") +
                            "\nDATE: " + rs.getString("event_date") +
                            "\nTIME: " + rs.getString("event_time") +
                            "\nVENUE: " + rs.getString("venue")
                        );

                        styleCard(event);
                        registrationList.getChildren().add(event);
                    }
                }
            }

            if (!found) {
                Label empty = new Label(
                    "You haven't registered for any events yet."
                );
                empty.setTextFill(Color.LIGHTPINK);
                registrationList.getChildren().add(empty);
            }

        } catch (Exception ex) {
            ex.printStackTrace();

            Label error = new Label(
                "Unable to load registrations. Please try again."
            );
            error.setTextFill(Color.WHITE);
            registrationList.getChildren().add(error);
        }

        HBox topBar = new HBox(backBtn);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(15, 25, 0, 25));

        VBox content = new VBox(25, heading, registrationList);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(30));

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle(
            "-fx-background: #350019;" +
            "-fx-background-color: transparent;"
        );

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(scroll);

        root.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, " +
            "#210014, #59002F, #A00060, #E60073);"
        );

        stage.setTitle("My Registrations");
        stage.setScene(new Scene(root, 1000, 700));
        stage.setMaximized(true);
        stage.show();
    }

    private void styleCard(Label event) {
        event.setTextFill(Color.WHITE);
        event.setFont(Font.font("Arial", 16));
        event.setPadding(new Insets(20));
        event.setMaxWidth(450);
        event.setStyle(
            "-fx-background-color: linear-gradient(to right, #780044, #D62987);" +
            "-fx-background-radius: 18;" +
            "-fx-border-color: #FF9ACB;" +
            "-fx-border-radius: 18;"
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}
