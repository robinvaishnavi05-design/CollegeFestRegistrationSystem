
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class ParticipantDashboard extends Application {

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
    new ParticipantPage().start(stage);
});

        Label heading = new Label("WELCOME TO YOUR FEST DASHBOARD");
        heading.setFont(Font.font("Arial", 28));
        heading.setTextFill(Color.WHITE);

        Label welcome = new Label("Logged in as: " + participantEmail);
        welcome.setTextFill(Color.LIGHTPINK);
        welcome.setFont(Font.font(16));

        Button browse = new Button("EXPLORE FEST EVENTS");
        Button myRegistrations = new Button("MY REGISTRATIONS");
        Button logout = new Button("LOG OUT");

        String buttonStyle =
            "-fx-background-color: linear-gradient(to right, #FF4FA3, #FF007F);" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 14 30;" +
            "-fx-background-radius: 25;";

        browse.setStyle(buttonStyle);
        myRegistrations.setStyle(buttonStyle);
        logout.setStyle(buttonStyle);

        browse.setOnAction(e -> {
    EventsPage eventsPage = new EventsPage();
    eventsPage.setParticipantEmail(participantEmail);
    eventsPage.start(stage);
});
        myRegistrations.setOnAction(e -> {
    MyRegistrationsPage page = new MyRegistrationsPage();
    page.setParticipantEmail(participantEmail);
    page.start(stage);
});

        logout.setOnAction(e -> {
            new ParticipantPage().start(stage);
        });

        VBox card = new VBox(
            25, heading, welcome, browse, myRegistrations, logout
        );
        HBox topBar = new HBox(backBtn);
topBar.setAlignment(Pos.CENTER_LEFT);
topBar.setPadding(new Insets(15, 25, 0, 25));

        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(45));
        card.setMaxWidth(650);
        card.setStyle(
            "-fx-background-color: rgba(255,255,255,0.12);" +
            "-fx-background-radius: 25;" +
            "-fx-border-color: #FF9ACB;" +
            "-fx-border-radius: 25;"
        );

        BorderPane root = new BorderPane();

root.setTop(topBar);
BorderPane.setMargin(topBar, new Insets(20, 25, 0, 25));

root.setCenter(card);
        root.setPadding(new Insets(30));
        root.setStyle(
            "-fx-background-color: linear-gradient(to bottom right," +
            "#210014, #59002F, #A00060, #E60073, #8A155F);"
        );

        Scene scene = new Scene(root, 1000, 700);
        stage.setTitle("College Fest - Participant Dashboard");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
