
import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.sql.*;

public class AdminIndividualRegistrationsPage extends Application {

    private VBox registrationList;

    @Override
    public void start(Stage stage) {

        Button back = new Button("← BACK TO DASHBOARD");
        back.setOnAction(e -> new AdminDashboard().start(stage));

        Label title = new Label("INDIVIDUAL REGISTRATIONS");
        title.setFont(Font.font("Arial", 30));
        title.setTextFill(Color.WHITE);

        Label subtitle = new Label("All individually registered participants");
        subtitle.setTextFill(Color.LIGHTPINK);

        registrationList = new VBox(15);
        registrationList.setPadding(new Insets(20));

        ScrollPane scroll = new ScrollPane(registrationList);
        scroll.setFitToWidth(true);

        Button refresh = new Button("REFRESH REGISTRATIONS");
        refresh.setOnAction(e -> loadRegistrations());

        VBox content = new VBox(20, title, subtitle, scroll, refresh);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(25));

        BorderPane root = new BorderPane();
        root.setTop(back);
        BorderPane.setMargin(back, new Insets(20));
        root.setCenter(content);

        root.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, " +
            "#210014, #59002F, #A00060, #E60073);"
        );

        stage.setTitle("Individual Registrations");
        stage.setScene(new Scene(root, 1000, 700));
        stage.show();

        loadRegistrations();
    }

    private void loadRegistrations() {

        registrationList.getChildren().clear();

        String sql =
            "SELECT p.participant_name, p.email, p.phone, " +
            "f.event_name, f.event_date, f.event_time, f.venue " +
            "FROM participants p " +
            "JOIN fest_events f ON p.event_id = f.event_id " +
            "ORDER BY f.event_date";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                int count = 0;

                while (rs.next()) {

                    count++;

                    Label details = new Label(
                        "REGISTRATION " + count +
                        "\n\nPARTICIPANT: " +
                        rs.getString("participant_name") +
                        "\nEMAIL: " + rs.getString("email") +
                        "\nPHONE: " + rs.getString("phone") +
                        "\n\nEVENT: " + rs.getString("event_name") +
                        "\nDATE: " + rs.getDate("event_date") +
                        "\nTIME: " + rs.getTime("event_time") +
                        "\nVENUE: " + rs.getString("venue")
                    );

                    details.setTextFill(Color.WHITE);
                    details.setFont(Font.font("Arial", 15));
                    details.setWrapText(true);
                    details.setMaxWidth(Double.MAX_VALUE);
                    details.setPadding(new Insets(20));

                    details.setStyle(
                        "-fx-background-color: linear-gradient(to right, " +
                        "#780044, #B00065, #D62987);" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-color: #FF9ACB;" +
                        "-fx-border-radius: 18;"
                    );

                    registrationList.getChildren().add(details);
                }

                if (count == 0) {
                    Label empty = new Label(
                        "No individual registrations found."
                    );
                    empty.setTextFill(Color.WHITE);
                    registrationList.getChildren().add(empty);
                }
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            showMessage("Unable to load registrations.");
        }
    }

    private void showMessage(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
