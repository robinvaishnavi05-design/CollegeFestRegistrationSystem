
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
import java.time.LocalDate;
import java.time.LocalTime;

public class ManageEventsPage extends Application {

    private VBox eventList;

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

        Label title = new Label("MANAGE EVENTS");
        title.setFont(Font.font("Arial", 30));
        title.setTextFill(Color.WHITE);

        Label subtitle = new Label("Add and manage your college fest events");
        subtitle.setTextFill(Color.web("#FFD1E8"));

        TextField nameField = new TextField();
        nameField.setPromptText("Event Name");

        DatePicker datePicker = new DatePicker();
        datePicker.setPromptText("Select Event Date");

        TextField timeField = new TextField();
        timeField.setPromptText("Time (HH:MM)");

        TextField venueField = new TextField();
        venueField.setPromptText("Venue");

        TextField capacityField = new TextField();
        capacityField.setPromptText("Maximum Participants");

        Button addButton = createButton("ADD EVENT");
        Button refreshButton = createButton("REFRESH EVENTS");
        Button backButton = createButton("BACK TO DASHBOARD");

        VBox form = new VBox(12,
            nameField, datePicker, timeField,
            venueField, capacityField, addButton
        );

        form.setMaxWidth(420);
        form.setPadding(new Insets(22));
        form.setStyle(
            "-fx-background-color: #780044;" +
            "-fx-background-radius: 20;" +
            "-fx-border-color: #FF9ACB;" +
            "-fx-border-radius: 20;"
        );

        Label listTitle = new Label("AVAILABLE EVENTS");
        listTitle.setTextFill(Color.WHITE);
        listTitle.setFont(Font.font("Arial", 20));

        eventList = new VBox(12);
        eventList.setPadding(new Insets(10));

        ScrollPane scrollPane = new ScrollPane(eventList);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(220);
        scrollPane.setStyle("-fx-background: transparent;");

        addButton.setOnAction(e -> {
            String name = nameField.getText().trim();
            String time = timeField.getText().trim();
            String venue = venueField.getText().trim();
            String capacity = capacityField.getText().trim();

            try {
                if (name.isEmpty() || datePicker.getValue() == null ||
                    time.isEmpty() || venue.isEmpty() || capacity.isEmpty()) {
                    showMessage("Please fill in all fields.");
                    return;
                }

                LocalDate date = datePicker.getValue();
                LocalTime eventTime = LocalTime.parse(time);
                int maxParticipants = Integer.parseInt(capacity);

                if (maxParticipants <= 0 || !date.isAfter(LocalDate.now())) {
                    showMessage("Enter a future date and a positive capacity.");
                    return;
                }

                addEvent(name, date, eventTime, venue, maxParticipants);

                nameField.clear();
                datePicker.setValue(null);
                timeField.clear();
                venueField.clear();
                capacityField.clear();

                loadEvents();

            } catch (NumberFormatException ex) {
                showMessage("Capacity must be a valid number.");
            } catch (Exception ex) {
                showMessage("Enter time in HH:MM format, e.g. 10:30.");
            }
        });

        refreshButton.setOnAction(e -> loadEvents());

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

        stage.setTitle("College Fest - Manage Events");
        stage.setScene(scene);
        stage.show();

        loadEvents();
    }

    private void addEvent(String name, LocalDate date,
                          LocalTime time, String venue, int capacity) {

        String sql = "INSERT INTO fest_events " +
            "(event_name, event_date, event_time, venue, max_participants) " +
            "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                showMessage("Database connection failed.");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, name);
                ps.setDate(2, java.sql.Date.valueOf(date));
                ps.setTime(3, java.sql.Time.valueOf(time));
                ps.setString(4, venue);
                ps.setInt(5, capacity);

                ps.executeUpdate();
                showMessage("Event added successfully!");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            showMessage("Could not add event. Please check the details.");
        }
    }

    private void loadEvents() {

        eventList.getChildren().clear();

        String sql = "SELECT * FROM fest_events ORDER BY event_date";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                showMessage("Database connection failed.");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    Label event = new Label(
                        rs.getInt("event_id") + "  |  " +
                        rs.getString("event_name") + "\n" +
                        rs.getDate("event_date") + "  |  " +
                        rs.getTime("event_time") + "\n" +
                        rs.getString("venue") + "  |  Capacity: " +
                        rs.getInt("max_participants")
                    );

                    event.setTextFill(Color.WHITE);
                    event.setFont(Font.font("Arial", 14));
                    event.setMaxWidth(Double.MAX_VALUE);
                    event.setPadding(new Insets(15));

                    event.setStyle(
                        "-fx-background-color: linear-gradient(to right, " +
                        "#780044, #B00065, #D62987);" +
                        "-fx-background-radius: 15;"
                    );

                    eventList.getChildren().add(event);
                }

                if (eventList.getChildren().isEmpty()) {
                    eventList.getChildren().add(
                        new Label("No events found.")
                    );
                }
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            showMessage("Could not load events.");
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

