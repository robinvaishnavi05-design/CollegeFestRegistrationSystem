
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.*;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.FontPosture;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.animation.FadeTransition;
import javafx.util.Duration;
import javafx.scene.effect.DropShadow;

public class FestApp extends Application {

    @Override
    public void start(Stage stage) {

        // Main heading
        Label title = new Label("MAIN CHARACTER ENERGY.");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 58));
        title.setTextFill(Color.WHITE);
        title.setEffect(
            new DropShadow(18, Color.rgb(255, 70, 160, 0.75))
        );

        // Subtitle
        Label subtitle = new Label(
            "WHERE TALENT MEETS CELEBRATION"
        );
        subtitle.setFont(
            Font.font("Georgia", FontPosture.ITALIC, 21)
        );
        subtitle.setTextFill(Color.LIGHTPINK);

        // Description
        Label description = new Label(
            "Celebrate your passion. Showcase your talent. Create memories."
        );
        description.setFont(Font.font("Arial", 16));
        description.setTextFill(Color.WHITE);

        // Explore button
        Button exploreBtn = new Button("EXPLORE THE FEST  →");

        exploreBtn.setStyle(
            "-fx-background-color: linear-gradient(to right, #D63384, #F05A9D);" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 15 38;" +
            "-fx-background-radius: 30;" +
            "-fx-cursor: hand;"
        );

        exploreBtn.setOnAction(e -> {
            new ParticipantPage().start(stage);
        });

        // Admin button
        Button adminBtn = new Button("ADMIN LOGIN");

        adminBtn.setStyle(
            "-fx-background-color: rgba(255,255,255,0.06);" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-border-color: #E879AE;" +
            "-fx-border-width: 1.5px;" +
            "-fx-padding: 14 38;" +
            "-fx-background-radius: 30;" +
            "-fx-border-radius: 30;" +
            "-fx-cursor: hand;"
        );

        adminBtn.setOnAction(e -> {
            new AdminPage().start(stage);
        });

        // College details
        Label college = new Label(
            "Jain College of Engineering & Research"
        );
        college.setTextFill(Color.WHITE);
        college.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        Label location = new Label("Udyambag, Belagavi");
        location.setTextFill(Color.LIGHTPINK);
        location.setFont(Font.font("Arial", 13));

        // Main layout
        VBox content = new VBox(
            18,
            title,
            subtitle,
            description,
            exploreBtn,
            adminBtn,
            college,
            location
        );

        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(35));

        // Background
        StackPane root = new StackPane(content);

        root.setStyle(
            "-fx-background-color: linear-gradient(" +
            "to bottom right, " +
            "#170D1B, #321126, #591B3B, #351327);"
        );

        // Fade-in animation
        FadeTransition fade = new FadeTransition(
            Duration.seconds(1.5),
            content
        );

        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();

        // Scene and window
        Scene scene = new Scene(root, 1100, 700);

        stage.setTitle("College Fest Registration System");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
