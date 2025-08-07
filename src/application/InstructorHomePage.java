package application;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import databasePart1.DatabaseHelper;

public class InstructorHomePage {
    private InstructorModerationStore store;
    private DatabaseHelper databaseHelper;
    private User user;

    public void InstructorPage(DatabaseHelper databaseHelper, User user) {
        this.databaseHelper = databaseHelper;
        this.user = user;
        this.store = new InstructorInMemoryModerationStore();
    }

    public void show(Stage primaryStage) {
        Label welcomeLabel = new Label("Welcome, " + user.getUserName() + "! (Instructor)");
        welcomeLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Button logoutButton = new Button("Log Out");
        logoutButton.setOnAction(e -> new UserLoginPage(databaseHelper).show(primaryStage));

        Button manageRequestsButton = new Button("Manage Reviewer Requests");
        manageRequestsButton.setOnAction(e -> showReviewerRequestManager());

        Button adminRequestsButton = new Button("Admin Requests");
        adminRequestsButton.setOnAction(e -> showAdminRequests());

        Button ReviewButton = new Button("Review questions, answers, and feedback");
        ReviewButton.setOnAction(e -> new InstructorModerationDashboard(store).show());

        Button scorecardButton = new Button("Reviewer Scorecards");
        scorecardButton.setOnAction(e -> InstructorScorecardController.show());

        VBox layout = new VBox(15, welcomeLabel, logoutButton, manageRequestsButton, adminRequestsButton, ReviewButton, scorecardButton);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center;");

        primaryStage.setScene(new Scene(layout, 600, 300));
        primaryStage.setTitle("Instructor Dashboard");
        primaryStage.show();
    }

    private void showReviewerRequestManager() {
        ReviewerRequestManager requestManager = new ReviewerRequestManager(databaseHelper);
        Stage stage = new Stage();
        stage.setTitle("Manage Reviewer Requests");
        stage.setScene(new Scene(requestManager));
        stage.show();
    }

    /**
     * Shows the admin requests page.
     */
    private void showAdminRequests() {
        AdminRequestPage adminRequestPage = new AdminRequestPage(databaseHelper, user);
        Stage stage = new Stage();
        adminRequestPage.show(stage);
    }
}
