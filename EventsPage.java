import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.*;
import javafx.scene.control.*;
import javafx.geometry.*;
import java.sql.*;

public class EventsPage extends Application {

    private String participantEmail = "";

    public void setParticipantEmail(String email) {
        participantEmail = email;
    }

       private VBox createEventCard(
        int eventId,
        String name, String date, String time,
        String venue, String emoji, String eventType,
        int minTeamSize, int maxTeamSize) {

        Label icon = new Label(emoji);
        icon.setStyle("-fx-font-size: 42px;");

        Label eventName = new Label(name);
        eventName.setWrapText(true);
        eventName.setStyle(
            "-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: white;"
        );

        String detailsText =
            "Date: " + date +
            "\nTime: " + time +
            "\nVenue: " + venue;

        if (eventType.equalsIgnoreCase("GROUP")) {
            detailsText += "\nTeam Size: " +
                minTeamSize + " - " + maxTeamSize + " members";
        } else {
            detailsText += "\nRegistration: Individual";
        }

        Label details = new Label(detailsText);
        details.setStyle(
            "-fx-font-size: 14px; -fx-text-fill: #ffe1ec; -fx-line-spacing: 8px;"
        );

        Button register = new Button(
            eventType.equalsIgnoreCase("GROUP")
                ? "REGISTER AS A TEAM"
                : "REGISTER NOW"
        );

        register.setStyle(
            "-fx-background-color: linear-gradient(to right, #FF4FA3, #FF007F);" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 14 28;" +
            "-fx-background-radius: 25;" +
            "-fx-cursor: hand;"
        );

        register.setOnAction(e -> {

            if (participantEmail.isEmpty()) {
                new Alert(Alert.AlertType.ERROR,
                    "Please log in first.").showAndWait();
                return;
            }

            if (eventType.equalsIgnoreCase("GROUP")) {

    GroupRegistrationPage page = new GroupRegistrationPage();

    page.start(
        (Stage) register.getScene().getWindow(),
        participantEmail,
        eventId,
        name
    );

    return;
}

            String result = EventRegistration.registerParticipant(
                participantEmail, name
            );

            Alert.AlertType type =
                result.equals("Registration successful!")
                ? Alert.AlertType.INFORMATION
                : Alert.AlertType.WARNING;

            new Alert(type, result).showAndWait();
        });

        VBox card = new VBox(18, icon, eventName, details, register);

        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(25));
        card.setPrefWidth(280);
        card.setMinWidth(280);
        card.setMaxWidth(280);

        card.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, " +
            "#780044, #B00065, #D62987);" +
            "-fx-background-radius: 25;" +
            "-fx-border-color: #FF9ACB;" +
            "-fx-border-width: 1.8;" +
            "-fx-border-radius: 25;" +
            "-fx-effect: dropshadow(gaussian, rgba(255,20,147,0.45), 22, 0.3, 0, 8);"
        );

        card.setOnMouseEntered(e -> {
            card.setScaleX(1.04);
            card.setScaleY(1.04);
            card.setTranslateY(-8);
        });

        card.setOnMouseExited(e -> {
            card.setScaleX(1.0);
            card.setScaleY(1.0);
            card.setTranslateY(0);
        });

        return card;
    }

    private String getEmoji(String name) {

        String event = name.toLowerCase();

        if (event.contains("dance")) return "💃";
        if (event.contains("coding") || event.contains("code")) return "💻";
        if (event.contains("sing")) return "🎤";
        if (event.contains("music")) return "🎵";
        if (event.contains("art") || event.contains("paint")) return "🎨";
        if (event.contains("sport") || event.contains("game")) return "🏆";
        if (event.contains("treasure")) return "🗺️";

        return "🎉";
    }

    private void loadEvents(
            FlowPane individualCards,
            FlowPane groupCards,
            Label message) {

        individualCards.getChildren().clear();
        groupCards.getChildren().clear();

        String query =
    "SELECT event_id, event_name, event_date, event_time, venue, " +
    "event_type, min_team_size, max_team_size " +
    "FROM fest_events ORDER BY event_id";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                message.setText("Database connection failed. Please try again.");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(query);
                 ResultSet rs = ps.executeQuery()) {

                int individualCount = 0;
                int groupCount = 0;

                while (rs.next()) {

                    int eventId = rs.getInt("event_id");
                    String name = rs.getString("event_name");
                    String date = rs.getString("event_date");
                    String time = rs.getString("event_time");
                    String venue = rs.getString("venue");
                    String eventType = rs.getString("event_type");

                    int minSize = rs.getInt("min_team_size");
                    int maxSize = rs.getInt("max_team_size");

                    VBox card = createEventCard(
    eventId, name, date, time, venue,
    getEmoji(name), eventType, minSize, maxSize
);

                    if ("GROUP".equalsIgnoreCase(eventType)) {
                        groupCards.getChildren().add(card);
                        groupCount++;
                    } else {
                        individualCards.getChildren().add(card);
                        individualCount++;
                    }
                }

                message.setText(
                    individualCount + " Individual Events  |  " +
                    groupCount + " Group Events available!"
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
            message.setText("Unable to load events. Please try again.");
        }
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
            ParticipantDashboard dashboard = new ParticipantDashboard();
            dashboard.setParticipantEmail(participantEmail);
            dashboard.start(stage);
        });

        Label title = new Label("BOOK YOUR EVENTS");
        title.setStyle(
            "-fx-font-size: 38px; -fx-font-weight: bold; -fx-text-fill: white;"
        );

        Label subtitle = new Label(
            "Choose your passion. Join the celebration!"
        );
        subtitle.setStyle(
            "-fx-font-size: 17px; -fx-text-fill: #ffd6e7;"
        );

        Label message = new Label("Loading events...");
        message.setStyle(
            "-fx-font-size: 16px; -fx-text-fill: white;"
        );

        Label individualTitle = new Label("INDIVIDUAL EVENTS");
        individualTitle.setStyle(
            "-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: white;"
        );

        Label groupTitle = new Label("GROUP EVENTS");
        groupTitle.setStyle(
            "-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: white;"
        );

        FlowPane individualCards = new FlowPane();
        individualCards.setHgap(25);
        individualCards.setVgap(25);
        individualCards.setAlignment(Pos.CENTER_LEFT);
        individualCards.setPadding(new Insets(15));

        FlowPane groupCards = new FlowPane();
        groupCards.setHgap(25);
        groupCards.setVgap(25);
        groupCards.setAlignment(Pos.CENTER_LEFT);
        groupCards.setPadding(new Insets(15));

        Button refresh = new Button("↻ REFRESH EVENTS");
        refresh.setDisable(false);
refresh.setMouseTransparent(false);
refresh.setFocusTraversable(true);
        refresh.setStyle(
            "-fx-background-color: #FF4FA3;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12 25;" +
            "-fx-background-radius: 25;" +
            "-fx-cursor: hand;"
        );

        refresh.setOnAction(e -> {
    System.out.println("REFRESH BUTTON CLICKED!");

    new Alert(
        Alert.AlertType.INFORMATION,
        "Refresh button is working!"
    ).showAndWait();

    loadEvents(individualCards, groupCards, message);
});

        VBox eventContent = new VBox(
            15,
            individualTitle,
            individualCards,
            groupTitle,
            groupCards
        );

        eventContent.setPadding(new Insets(20));

        ScrollPane scroll = new ScrollPane(eventContent);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle(
            "-fx-background: transparent;" +
            "-fx-background-color: transparent;"
        );

        HBox topBar = new HBox(backBtn);
        topBar.setAlignment(Pos.CENTER_LEFT);

        VBox content = new VBox(
            20, topBar, title, subtitle, message, refresh, scroll
        );

        content.setAlignment(Pos.TOP_CENTER);
        content.setPadding(new Insets(35));
        VBox.setVgrow(scroll, Priority.ALWAYS);

        StackPane root = new StackPane(content);

        root.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, " +
            "#210014, #d11e7d, #A00060, #E60073, #8A155F);"
        );

        loadEvents(individualCards, groupCards, message);

        Scene scene = new Scene(root, 1200, 750);

        stage.setTitle("College Fest - Book Your Events");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
