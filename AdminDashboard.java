
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class AdminDashboard extends Application {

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

        backBtn.setOnAction(e -> new AdminPage().start(stage));

        Label title = new Label("ADMIN DASHBOARD");
        title.setFont(Font.font("Arial", 32));
        title.setTextFill(Color.WHITE);

        Label subtitle = new Label("Manage Your College Fest");
        subtitle.setFont(Font.font("Arial", 16));
        subtitle.setTextFill(Color.web("#FFD1E8"));

        Button events = createButton("MANAGE EVENTS");
        Button participants = createButton("VIEW PARTICIPANTS");
        Button volunteers = createButton("MANAGE VOLUNTEERS");

        Button individual = createButton(
            "VIEW INDIVIDUAL REGISTRATIONS"
        );

        Button group = createButton(
            "VIEW GROUP REGISTRATIONS"
        );

        Button logout = createButton("LOG OUT");

        events.setOnAction(e ->
            new ManageEventsPage().start(stage)
        );

        participants.setOnAction(e ->
            new AdminParticipantsPage().start(stage)
        );

        volunteers.setOnAction(e ->
            new AdminVolunteersPage().start(stage)
        );

        individual.setOnAction(e ->
            new AdminIndividualRegistrationsPage().start(stage)
        );

        group.setOnAction(e ->
            new AdminGroupRegistrationsPage().start(stage)
        );

        logout.setOnAction(e ->
            new AdminPage().start(stage)
        );

        VBox content = new VBox(
            18,
            title,
            subtitle,
            events,
            participants,
            volunteers,
            individual,
            group,
            logout
        );

        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(30));

        HBox topBar = new HBox(backBtn);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(15, 25, 0, 25));

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(content);

        root.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, " +
            "#210014, #59002F, #A00060, #E60073, #8A155F);"
        );

        Scene scene = new Scene(root, 1000, 750);

        stage.setTitle("College Fest - Admin Dashboard");
        stage.setScene(scene);
        stage.show();
    }

    private Button createButton(String text) {

        Button button = new Button(text);

        button.setPrefWidth(350);
        button.setPrefHeight(48);

        button.setFont(Font.font("Arial", 14));
        button.setTextFill(Color.WHITE);

        button.setStyle(
            "-fx-background-color: linear-gradient(to right, " +
            "#FF4FA3, #FF007F);" +
            "-fx-background-radius: 25;" +
            "-fx-font-weight: bold;" +
            "-fx-effect: dropshadow(gaussian, #FF4FA3, 15, 0.4, 0, 3);" +
            "-fx-cursor: hand;"
        );

        button.setOnMouseEntered(e -> {
            button.setScaleX(1.05);
            button.setScaleY(1.05);
        });

        button.setOnMouseExited(e -> {
            button.setScaleX(1.0);
            button.setScaleY(1.0);
        });

        return button;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
