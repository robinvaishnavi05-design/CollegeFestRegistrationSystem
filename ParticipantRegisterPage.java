
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class ParticipantRegisterPage extends Application {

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


        Label title = new Label("CREATE YOUR ACCOUNT");
        title.setFont(Font.font("Arial", 27));
        title.setTextFill(Color.WHITE);

        Label subtitle = new Label("Join the celebration!");
        subtitle.setTextFill(Color.LIGHTPINK);

        TextField nameField = new TextField();
        nameField.setPromptText("Full Name");

        TextField emailField = new TextField();
        emailField.setPromptText("Email Address");

        TextField phoneField = new TextField();
phoneField.setPromptText("10-digit Phone Number");

phoneField.setTextFormatter(new javafx.scene.control.TextFormatter<String>(
    change -> {
        String newText = change.getControlNewText();

        if (newText.matches("\\d{0,10}")) {
            return change;
        }

        return null;
    }
));

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Create Password");
        Label passwordHint = new Label(
    "Password must contain at least 8 characters."
);
passwordHint.setTextFill(Color.LIGHTPINK);
passwordHint.setFont(Font.font("Arial", 11));

        PasswordField confirmField = new PasswordField();
        confirmField.setPromptText("Confirm Password");

        Button registerButton = new Button("CREATE ACCOUNT");
        registerButton.setStyle(
            "-fx-background-color: linear-gradient(to right, #FF4FA3, #FF007F);" +
            "-fx-text-fill: white; -fx-font-weight: bold;" +
            "-fx-font-size: 15px; -fx-background-radius: 25;"
        );

        Label message = new Label();
        message.setTextFill(Color.WHITE);

        registerButton.setOnAction(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String password = passwordField.getText();
            String confirm = confirmField.getText();

            if (name.isEmpty() || email.isEmpty() ||
                phone.isEmpty() || password.isEmpty() ||
                confirm.isEmpty()) {
                message.setText("Please fill in all fields.");
                return;
            }

            if (!password.equals(confirm)) {
                message.setText("Passwords do not match.");
                return;
            }

            boolean success = ParticipantAuth.register(
                name, email, phone, password
            );

            if (success) {
                message.setText("Account created successfully!");
            } else {
                message.setText("Registration failed. Check your details or email.");
            }
        });
       VBox card = new VBox(12,
    title, subtitle,
    nameField, emailField, phoneField,
    passwordField, passwordHint,
    confirmField, registerButton, message
);
       
        
        HBox topBar = new HBox(backBtn);
topBar.setAlignment(Pos.CENTER_LEFT);
topBar.setPadding(new Insets(15, 25, 0, 25));

        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(35));
        card.setMaxWidth(430);
        card.setStyle(
            "-fx-background-color: rgba(255,255,255,0.12);" +
            "-fx-background-radius: 25;" +
            "-fx-border-color: #FF9ACB;" +
            "-fx-border-radius: 25;"
        );

        for (TextField field : new TextField[]{
            nameField, emailField, phoneField,
            passwordField, confirmField
        }) {
            field.setMaxWidth(320);
            field.setPrefHeight(42);
        }

        BorderPane root = new BorderPane();

root.setTop(topBar);
BorderPane.setMargin(topBar, new Insets(20, 25, 0, 25));

root.setCenter(card);
        root.setPadding(new Insets(30));
        root.setStyle(
            "-fx-background-color: linear-gradient(to bottom right," +
            "#210014, #59002F, #A00060, #E60073, #8A155F);"
        );

        Scene scene = new Scene(root, 850, 700);
        stage.setTitle("College Fest - Participant Registration");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
