
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;

public class ManageEventsPage extends Application {

    private VBox eventList;

    @Override
    public void start(Stage stage) {

        Button backButton = createButton("← BACK TO DASHBOARD");
        backButton.setOnAction(e -> new AdminDashboard().start(stage));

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

        ComboBox<String> eventTypeBox = new ComboBox<>();
        eventTypeBox.getItems().addAll("INDIVIDUAL", "GROUP");
        eventTypeBox.setValue("INDIVIDUAL");
        eventTypeBox.setMaxWidth(Double.MAX_VALUE);

        TextField capacityField = new TextField();
        capacityField.setPromptText("Maximum Participants");

        TextField maxTeamsField = new TextField();
        maxTeamsField.setPromptText("Maximum Number of Teams");

        TextField minMembersField = new TextField();
        minMembersField.setPromptText("Minimum Members per Team");

        TextField maxMembersField = new TextField();
        maxMembersField.setPromptText("Maximum Members per Team");

        VBox individualFields = new VBox(10, capacityField);

        VBox groupFields = new VBox(10,
            maxTeamsField, minMembersField, maxMembersField
        );

        groupFields.setVisible(false);
        groupFields.setManaged(false);

        eventTypeBox.setOnAction(e -> {
            boolean isGroup =
                "GROUP".equals(eventTypeBox.getValue());

            individualFields.setVisible(!isGroup);
            individualFields.setManaged(!isGroup);

            groupFields.setVisible(isGroup);
            groupFields.setManaged(isGroup);
        });

        Button addButton = createButton("ADD EVENT");
        Button refreshButton = createButton("REFRESH EVENTS");

        VBox form = new VBox(12,
            nameField,
            datePicker,
            timeField,
            venueField,
            new Label("EVENT TYPE"),
            eventTypeBox,
            individualFields,
            groupFields,
            addButton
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

        addButton.setOnAction(e -> {

            try {
                String name = nameField.getText().trim();
                String time = timeField.getText().trim();
                String venue = venueField.getText().trim();
                String type = eventTypeBox.getValue();

                if (name.isEmpty() || datePicker.getValue() == null ||
                    time.isEmpty() || venue.isEmpty()) {

                    showMessage("Please fill in all basic event details.");
                    return;
                }

                LocalDate date = datePicker.getValue();
                LocalTime eventTime = LocalTime.parse(time);

                if (!date.isAfter(LocalDate.now())) {
                    showMessage("Please select a future date.");
                    return;
                }

                if ("INDIVIDUAL".equals(type)) {

                    int capacity = Integer.parseInt(
                        capacityField.getText().trim()
                    );

                    if (capacity <= 0) {
                        showMessage("Maximum participants must be positive.");
                        return;
                    }

                    addEvent(name, date, eventTime, venue,
                        type, capacity, 0, 0, 0);

                } else {

                    int teams = Integer.parseInt(
                        maxTeamsField.getText().trim()
                    );

                    int min = Integer.parseInt(
                        minMembersField.getText().trim()
                    );

                    int max = Integer.parseInt(
                        maxMembersField.getText().trim()
                    );

                    if (teams <= 0 || min <= 0 || max < min) {
                        showMessage("Enter valid team and member limits.");
                        return;
                    }

                    addEvent(name, date, eventTime, venue,
                        type, 0, teams, min, max);
                }

                nameField.clear();
                datePicker.setValue(null);
                timeField.clear();
                venueField.clear();
                capacityField.clear();
                maxTeamsField.clear();
                minMembersField.clear();
                maxMembersField.clear();

                eventTypeBox.setValue("INDIVIDUAL");

                loadEvents();

            } catch (NumberFormatException ex) {
                showMessage("Enter valid numbers for the event limits.");
            } catch (Exception ex) {
                showMessage("Enter time in HH:MM format, e.g. 10:30.");
            }
        });

        refreshButton.setOnAction(e -> loadEvents());

        VBox content = new VBox(18,
            title, subtitle, form,
            listTitle, scrollPane, refreshButton
        );

        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(25));

        BorderPane root = new BorderPane();
        root.setTop(backButton);
        BorderPane.setMargin(backButton, new Insets(20));
        root.setCenter(content);

        root.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, " +
            "#210014, #59002F, #A00060, #E60073, #8A155F);"
        );

        stage.setTitle("College Fest - Manage Events");
        stage.setScene(new Scene(root, 1000, 800));
        stage.show();

        loadEvents();
    }

    private void addEvent(
        String name, LocalDate date, LocalTime time,
        String venue, String type, int capacity,
        int maxTeams, int minMembers, int maxMembers) {

        String sql =
            "INSERT INTO fest_events " +
            "(event_name, event_date, event_time, venue, " +
            "max_participants, event_type, max_teams, " +
            "min_team_size, max_team_size) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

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
                ps.setString(6, type);

                if ("GROUP".equals(type)) {
                    ps.setInt(7, maxTeams);
                    ps.setInt(8, minMembers);
                    ps.setInt(9, maxMembers);
                } else {
                    ps.setNull(7, Types.INTEGER);
                    ps.setNull(8, Types.INTEGER);
                    ps.setNull(9, Types.INTEGER);
                }

                ps.executeUpdate();
                showMessage("Event added successfully!");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            showMessage("Could not add event. Check database columns.");
        }
    }

    private void loadEvents() {

        eventList.getChildren().clear();

        String sql =
            "SELECT * FROM fest_events ORDER BY event_date";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                showMessage("Database connection failed.");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    String type = rs.getString("event_type");
                    String limits;

                    if ("GROUP".equalsIgnoreCase(type)) {
                        limits =
                            "Type: GROUP | Max Teams: " +
                            rs.getInt("max_teams") +
                            " | Members per Team: " +
                            rs.getInt("min_team_size") + "-" +
                            rs.getInt("max_team_size");
                    } else {
                        limits =
                            "Type: INDIVIDUAL | Max Participants: " +
                            rs.getInt("max_participants");
                    }

                    Label event = new Label(
                        rs.getInt("event_id") + " | " +
                        rs.getString("event_name") + "\n" +
                        rs.getDate("event_date") + " | " +
                        rs.getTime("event_time") + "\n" +
                        rs.getString("venue") + "\n" + limits
                    );

                    event.setTextFill(Color.WHITE);
                    event.setFont(Font.font("Arial", 14));
                    event.setWrapText(true);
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
                    Label empty = new Label("No events found.");
                    empty.setTextFill(Color.WHITE);
                    eventList.getChildren().add(empty);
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
