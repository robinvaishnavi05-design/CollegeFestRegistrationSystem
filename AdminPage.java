
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class AdminPage extends Application {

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

        Label title = new Label("ADMIN PORTAL");
        title.setFont(Font.font("Arial", 34));
        title.setTextFill(Color.WHITE);

        Label subtitle = new Label("Manage Your College Fest");
        subtitle.setTextFill(Color.LIGHTPINK);
        subtitle.setFont(Font.font(16));

        TextField email = new TextField();
        email.setPromptText("Enter Admin Email");
        email.setMaxWidth(320);

        PasswordField password = new PasswordField();
        password.setPromptText("Enter Admin Password");
        password.setMaxWidth(320);

        Button login = new Button("ADMIN LOGIN");
        login.setStyle(
            "-fx-background-color: linear-gradient(to right, #FF4FA3, #FF007F);" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 13 45;" +
            "-fx-background-radius: 25;"
        );

        Label message = new Label();
        message.setTextFill(Color.WHITE);

        login.setOnAction(e -> {

            String adminEmail = email.getText().trim();
            String adminPassword = password.getText();

            if (adminEmail.isEmpty() || adminPassword.isEmpty()) {
                message.setText("Please enter email and password.");
                return;
            }

            boolean success = AdminAuth.login(adminEmail, adminPassword);

            if (success) {
                AdminDashboard dashboard = new AdminDashboard();
                dashboard.start(stage);
            } else {
                message.setText("Invalid admin email or password.");
            }
        });

        VBox card = new VBox(
            22, title, subtitle, email, password, login, message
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
            "-fx-border-color: #FF9ACB;" +
            "-fx-border-radius: 25;"
        );

        BorderPane root = new BorderPane();

root.setTop(topBar);
BorderPane.setMargin(topBar, new Insets(20, 25, 0, 25));

root.setCenter(card);
        root.setStyle(
            "-fx-background-color: linear-gradient(to bottom right," +
            "#210014, #59002F, #A00060, #E60073, #8A155F);"
        );

        Scene scene = new Scene(root, 1000, 700);
        stage.setTitle("College Fest - Admin Portal");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
