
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

public class AdminVolunteersPage extends Application {

    private VBox volunteerList;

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
    new AdminDashboard().start(stage);
});


        Label title = new Label("MANAGE VOLUNTEERS");
        title.setFont(Font.font("Arial", 30));
        title.setTextFill(Color.WHITE);

        Label subtitle = new Label("Add and manage your college fest volunteers");
        subtitle.setTextFill(Color.web("#FFD1E8"));

        TextField nameField = new TextField();
        nameField.setPromptText("Volunteer Name");

        TextField emailField = new TextField();
        emailField.setPromptText("Email Address");

        TextField phoneField = new TextField();
        phoneField.setPromptText("10-digit Phone Number");

        TextField eventIdField = new TextField();
        eventIdField.setPromptText("Assigned Event ID");

        phoneField.setTextFormatter(new TextFormatter<String>(change -> {
            String value = change.getControlNewText();
            return value.matches("\\d{0,10}") ? change : null;
        }));

        eventIdField.setTextFormatter(new TextFormatter<String>(change -> {
            String value = change.getControlNewText();
            return value.matches("\\d*") ? change : null;
        }));

        Button addButton = createButton("ADD VOLUNTEER");
        Button refreshButton = createButton("REFRESH VOLUNTEERS");
        Button backButton = createButton("BACK TO DASHBOARD");

        VBox form = new VBox(12,
            nameField, emailField, phoneField,
            eventIdField, addButton
        );

        form.setMaxWidth(420);
        form.setPadding(new Insets(22));
        form.setStyle(
            "-fx-background-color: #780044;" +
            "-fx-background-radius: 20;" +
            "-fx-border-color: #FF9ACB;" +
            "-fx-border-radius: 20;"
        );

        Label listTitle = new Label("REGISTERED VOLUNTEERS");
        listTitle.setTextFill(Color.WHITE);
        listTitle.setFont(Font.font("Arial", 20));

        volunteerList = new VBox(12);
        volunteerList.setPadding(new Insets(10));

        ScrollPane scrollPane = new ScrollPane(volunteerList);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(220);

        addButton.setOnAction(e -> {

            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String eventIdText = eventIdField.getText().trim();

            if (name.isEmpty() || email.isEmpty() ||
                phone.isEmpty() || eventIdText.isEmpty()) {
                showMessage("Please fill in all fields.");
                return;
            }

            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                showMessage("Enter a valid email address.");
                return;
            }

            if (!phone.matches("\\d{10}")) {
                showMessage("Phone number must contain 10 digits.");
                return;
            }

            try {
                int eventId = Integer.parseInt(eventIdText);
                addVolunteer(name, email, phone, eventId);
                nameField.clear();
                emailField.clear();
                phoneField.clear();
                eventIdField.clear();
            } catch (NumberFormatException ex) {
                showMessage("Enter a valid Event ID.");
            }
        });

        refreshButton.setOnAction(e -> loadVolunteers());

        backButton.setOnAction(e -> {
            try {
                new AdminDashboard().start(stage);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

      HBox topBar = new HBox(backButton);
topBar.setAlignment(Pos.CENTER_LEFT);
topBar.setPadding(new Insets(15, 25, 0, 25));

VBox content = new VBox(18,
    title, subtitle, form,
    listTitle, scrollPane,
    refreshButton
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

        Scene scene = new Scene(root, 1000, 750);
        stage.setTitle("College Fest - Manage Volunteers");
        stage.setScene(scene);
        stage.show();

        loadVolunteers();
    }

    private void addVolunteer(String name, String email,
                              String phone, int eventId) {

        String sql = "INSERT INTO volunteers " +
            "(volunteer_name, email, phone, assigned_event_id) " +
            "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                showMessage("Database connection failed.");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, phone);
                ps.setInt(4, eventId);

                ps.executeUpdate();

                showMessage("Volunteer added successfully!");
                loadVolunteers();
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            showMessage("Could not add volunteer. Check the Event ID and details.");
        }
    }

    private void loadVolunteers() {

        volunteerList.getChildren().clear();

        String sql =
            "SELECT v.volunteer_name, v.email, v.phone, f.event_name " +
            "FROM volunteers v " +
            "JOIN fest_events f ON v.assigned_event_id = f.event_id";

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
                        "VOLUNTEER " + count + "\n\n" +
                        "Name: " + rs.getString("volunteer_name") + "\n" +
                        "Email: " + rs.getString("email") + "\n" +
                        "Phone: " + rs.getString("phone") + "\n" +
                        "Assigned Event: " + rs.getString("event_name")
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

                    volunteerList.getChildren().add(details);
                }

                if (count == 0) {
                    volunteerList.getChildren().add(
                        new Label("No volunteers found.")
                    );
                }
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            showMessage("Unable to load volunteers.");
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
