
import javafx.application.Platform;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.*;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.geometry.*;

public class GroupRegistrationPage {

    public void start(
            Stage stage,
            String participantEmail,
            int eventId,
            String eventName) {

        Label title = new Label("TEAM REGISTRATION");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 32));
        title.setTextFill(Color.WHITE);

        Label subtitle = new Label(
            "Register your squad for " + eventName
        );
        subtitle.setTextFill(Color.LIGHTPINK);
        subtitle.setFont(Font.font("Arial", 15));

        TextField teamName = new TextField();
        teamName.setPromptText("Enter Team Name");
        teamName.setMaxWidth(400);

        VBox membersBox = new VBox(15);

        TextField[] names = new TextField[4];
        TextField[] emails = new TextField[4];
        TextField[] phones = new TextField[4];

        for (int i = 0; i < 4; i++) {

            Label memberTitle = new Label(
                "PARTICIPANT " + (i + 1)
                + (i == 0 ? " - TEAM LEADER" : "")
            );
            memberTitle.setTextFill(Color.LIGHTPINK);
            memberTitle.setFont(
                Font.font("Arial", FontWeight.BOLD, 14)
            );

            names[i] = new TextField();
            names[i].setPromptText("Participant Name");

            emails[i] = new TextField();
            emails[i].setPromptText("Email Address");

            phones[i] = new TextField();
phones[i].setPromptText("10-digit Phone Number");

phones[i].setTextFormatter(new TextFormatter<>(change -> {
    String text = change.getControlNewText();

    if (text.matches("\\d{0,10}")) {
        return change;
    }

    return null;
}));
            if (i == 0) {
                emails[i].setText(participantEmail);
                emails[i].setEditable(false);
            }

            VBox memberCard = new VBox(
                8,
                memberTitle,
                names[i],
                emails[i],
                phones[i]
            );

            memberCard.setPadding(new Insets(15));
            memberCard.setStyle(
                "-fx-background-color: rgba(255,255,255,0.08);" +
                "-fx-background-radius: 15;"
            );

            membersBox.getChildren().add(memberCard);
        }

        Label message = new Label();
        message.setTextFill(Color.LIGHTPINK);
        message.setWrapText(true);

        Button register = new Button("REGISTER MY TEAM");
        register.setStyle(
            "-fx-background-color: linear-gradient(to right, #D63384, #F05A9D);" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 15px;" +
            "-fx-padding: 13 30;" +
            "-fx-background-radius: 25;" +
            "-fx-cursor: hand;"
        );

        register.setOnAction(e -> {

            if (teamName.getText().trim().isEmpty()) {
                message.setText("Please enter a team name.");
                return;
            }

            int count = 0;

            for (int i = 0; i < 4; i++) {

                boolean allEmpty =
                    names[i].getText().trim().isEmpty()
                    && emails[i].getText().trim().isEmpty()
                    && phones[i].getText().trim().isEmpty();

                boolean allFilled =
                    !names[i].getText().trim().isEmpty()
                    && !emails[i].getText().trim().isEmpty()
                    && !phones[i].getText().trim().isEmpty();

                if (allEmpty) {
                    continue;
                }

                if (!allFilled) {
                    message.setText(
                        "Please complete all details for Participant "
                        + (i + 1) + "."
                    );
                    return;
                }

                count++;
            }

            if (count < 2) {
                message.setText(
                    "A team must have at least 2 participants."
                );
                return;
            }

            String[] memberNames = new String[count];
            String[] memberEmails = new String[count];
            String[] memberPhones = new String[count];

            int index = 0;

            for (int i = 0; i < 4; i++) {
                if (!names[i].getText().trim().isEmpty()) {
                    memberNames[index] = names[i].getText().trim();
                    memberEmails[index] = emails[i].getText().trim();
                    memberPhones[index] = phones[i].getText().trim();
                    index++;
                }
            }

            String result = GroupRegistration.registerTeam(
                teamName.getText(),
                eventId,
                participantEmail,
                memberNames,
                memberEmails,
                memberPhones
            );

            message.setText(result);

            if (result.equals("Team registered successfully!")) {
                register.setDisable(true);
            }
        });

        Button back = new Button("← BACK");
        back.setOnAction(e -> {
            EventsPage page = new EventsPage();
            page.setParticipantEmail(participantEmail);
            page.start(stage);
        });

        VBox root = new VBox(
            18,
            title,
            subtitle,
            teamName,
            membersBox,
            register,
            message,
            back
        );

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        root.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, " +
            "#210014, #59002F, #A00060, #8A155F);"
        );

        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #210014;");

        Scene scene = new Scene(scrollPane, 1000, 750);
        stage.setScene(scene);
        stage.setTitle("Team Registration");
        stage.show();
    }
}
