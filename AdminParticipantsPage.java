
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminParticipantsPage extends Application {

    private VBox participantList;

    @Override
    public void start(Stage stage) {Button backBtn = new Button("← BACK");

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
    new AdminDashboard().start(stage);
});
        

        Label title = new Label("REGISTERED PARTICIPANTS");
        title.setFont(Font.font("Arial", 28));
        title.setTextFill(Color.WHITE);

        Label subtitle = new Label("View all students registered for college fest events");
        subtitle.setTextFill(Color.web("#FFD1E8"));

        participantList = new VBox(12);
        participantList.setPadding(new Insets(15));

        ScrollPane scrollPane = new ScrollPane(participantList);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(480);

        Button refresh = createButton("REFRESH");
        Button back = createButton("BACK TO DASHBOARD");

        refresh.setOnAction(e -> loadParticipants());

        back.setOnAction(e -> {
            try {
                new AdminDashboard().start(stage);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        HBox topBar = new HBox(back);
topBar.setAlignment(Pos.CENTER_LEFT);
topBar.setPadding(new Insets(15, 25, 0, 25));

VBox content = new VBox(18,
    title, subtitle, scrollPane, refresh
);

content.setAlignment(Pos.CENTER);
content.setPadding(new Insets(25));

BorderPane root = new BorderPane();
root.setTop(topBar);
BorderPane.setMargin(topBar, new Insets(20, 25, 0, 25));
root.setCenter(content);

        root.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, " +
            "#210014, #59002F, #A00060, #E60073, #8A155F);"
        );

        Scene scene = new Scene(root, 1000, 700);

        stage.setTitle("College Fest - Participants");
        stage.setScene(scene);
        stage.show();

        loadParticipants();
    }

    private void loadParticipants() {

        participantList.getChildren().clear();

        String sql =
            "SELECT p.participant_name, p.email, p.phone, f.event_name " +
            "FROM participants p " +
            "JOIN fest_events f ON p.event_id = f.event_id " +
            "ORDER BY p.participant_name";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                showMessage("Database connection failed.");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                int count = 0;

                while (rs.next()) {

                    count++;

                    Label details = new Label(
                        "PARTICIPANT " + count + "\n\n" +
                        "Name: " + rs.getString("participant_name") + "\n" +
                        "Email: " + rs.getString("email") + "\n" +
                        "Phone: " + rs.getString("phone") + "\n" +
                        "Event: " + rs.getString("event_name")
                    );

                    details.setTextFill(Color.WHITE);
                    details.setFont(Font.font("Arial", 14));
                    details.setMaxWidth(Double.MAX_VALUE);
                    details.setPadding(new Insets(18));

                    details.setStyle(
                        "-fx-background-color: linear-gradient(to right, " +
                        "#780044, #B00065, #D62987);" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-color: #FF9ACB;" +
                        "-fx-border-radius: 18;"
                    );

                    participantList.getChildren().add(details);
                }

                if (count == 0) {
                    Label empty = new Label("No participants registered yet.");
                    empty.setTextFill(Color.WHITE);
                    participantList.getChildren().add(empty);
                }
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            showMessage("Unable to load participants.");
        }
    }

    private Button createButton(String text) {

        Button button = new Button(text);
        button.setPrefWidth(280);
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

