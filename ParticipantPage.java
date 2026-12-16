
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.*;
import javafx.scene.control.*;
import javafx.geometry.*;

public class ParticipantPage extends Application {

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
        new FestApp().start(stage);
    });

    // Your existing code continues below...

        Label title = new Label("PARTICIPANT PORTAL");
        title.setStyle(
            "-fx-font-size: 34px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: white;"
        );

        Label subtitle = new Label("Welcome! Be a part of the celebration.");
        subtitle.setStyle(
            "-fx-font-size: 16px;" +
            "-fx-text-fill: #ffd6e7;"
        );

        TextField email = new TextField();
        email.setPromptText("Enter your email");
        email.setMaxWidth(300);

        PasswordField password = new PasswordField();
        password.setPromptText("Enter your password");
        password.setMaxWidth(300);

        Button login = new Button("LOGIN");
        login.setStyle(
            "-fx-background-color: #ff168c;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12 45;" +
            "-fx-background-radius: 25;"
        );

        Button register = new Button("CREATE NEW ACCOUNT");
        register.setStyle(
            "-fx-background-color: white;" +
            "-fx-text-fill: #8a155f;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12 30;" +
            "-fx-background-radius: 25;"
        );

        Label message = new Label("");
        message.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        login.setOnAction(e -> {
            String userEmail = email.getText().trim();
            String userPassword = password.getText();

            if (userEmail.isEmpty() || userPassword.isEmpty()) {
                message.setText("Please enter email and password.");
                return;
            }

            boolean success = ParticipantAuth.login(
                userEmail, userPassword
            );

           if (success) {
    ParticipantDashboard dashboard = new ParticipantDashboard();
    dashboard.setParticipantEmail(userEmail);
    dashboard.start(stage);
} else {
    message.setText("Invalid email or password.");
}
        });

        register.setOnAction(e -> {
    try {
        new ParticipantRegisterPage().start(stage);
    } catch (Exception ex) {
        ex.printStackTrace();
    }
});
        VBox card = new VBox(
            20, title, subtitle, email, password,
            login, register, message
        );
        HBox topBar = new HBox(backBtn);
topBar.setAlignment(Pos.CENTER_LEFT);
topBar.setPadding(new Insets(15, 25, 0, 25));

        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(45));
        card.setMaxWidth(500);

        card.setStyle(
            "-fx-background-color: rgba(255,255,255,0.12);" +
            "-fx-background-radius: 25;" +
            "-fx-border-color: #ff9acb;" +
            "-fx-border-radius: 25;"
        );

      BorderPane root = new BorderPane();

root.setTop(topBar);
BorderPane.setMargin(topBar, new Insets(20, 25, 0, 25));

root.setCenter(card);
        root.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, " +
            "#210014, #59002F, #A00060, #E60073);"
        );

        Scene scene = new Scene(root, 1000, 700);

        stage.setTitle("Participant Portal");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

