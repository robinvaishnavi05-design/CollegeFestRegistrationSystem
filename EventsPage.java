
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

    private VBox createEventCard(String name, String date,
                                 String time, String venue,
                                 String emoji) {

        Label icon = new Label(emoji);
        icon.setStyle("-fx-font-size: 42px;");

        Label eventName = new Label(name);
        eventName.setWrapText(true);
        eventName.setStyle(
            "-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: white;"
        );

        Label details = new Label(
            "Date: " + date + "\nTime: " + time + "\nVenue: " + venue
        );

        details.setStyle(
            "-fx-font-size: 14px; -fx-text-fill: #ffe1ec; -fx-line-spacing: 8px;"
        );

        Button register = new Button("REGISTER NOW");

        register.setStyle(
            "-fx-background-color: linear-gradient(to right, #FF4FA3, #FF007F);" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 14 28;" +
            "-fx-background-radius: 25;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, #FF1493, 12, 0.4, 0, 3);"
        );

        register.setOnAction(e -> {

            if (participantEmail.isEmpty()) {
                new Alert(Alert.AlertType.ERROR,
                    "Please log in first.").showAndWait();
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

        return "🎉";
    }

    private void loadEvents(FlowPane cards, Label message) {

        cards.getChildren().clear();

        String query =
            "SELECT event_name, event_date, event_time, venue " +
            "FROM fest_events ORDER BY event_id";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                message.setText("Database connection failed. Please try again.");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(query);
                 ResultSet rs = ps.executeQuery()) {

                int count = 0;

                while (rs.next()) {

                    String name = rs.getString("event_name");
                    String date = rs.getString("event_date");
                    String time = rs.getString("event_time");
                    String venue = rs.getString("venue");

                    VBox card = createEventCard(
                        name, date, time, venue, getEmoji(name)
                    );

                    cards.getChildren().add(card);
                    count++;
                }

                if (count == 0) {
                    message.setText("No events available right now.");
                } else {
                    message.setText(count + " exciting events available!");
                }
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

        FlowPane cards = new FlowPane();
        cards.setHgap(25);
        cards.setVgap(25);
        cards.setAlignment(Pos.CENTER);
        cards.setPadding(new Insets(20));

        loadEvents(cards, message);

        Button refresh = new Button("↻ REFRESH EVENTS");

        refresh.setStyle(
            "-fx-background-color: #FF4FA3;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12 25;" +
            "-fx-background-radius: 25;" +
            "-fx-cursor: hand;"
        );

        refresh.setOnAction(e -> loadEvents(cards, message));

        ScrollPane scroll = new ScrollPane(cards);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle(
            "-fx-background: transparent;" +
            "-fx-background-color: transparent;"
        );

       HBox topBar = new HBox(backBtn);
topBar.setAlignment(Pos.CENTER_LEFT);
topBar.setMaxWidth(Double.MAX_VALUE);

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
