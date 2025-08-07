package application;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import databasePart1.DatabaseHelper;
import java.util.List;

public class ReviewerHomePage {
    private DatabaseHelper databaseHelper;
    private User user;

    public ReviewerHomePage(DatabaseHelper databaseHelper, User user) {
        this.databaseHelper = databaseHelper;
        this.user = user;
    }

    public void show(Stage primaryStage) {
        Label welcomeLabel = new Label("Welcome, " + user.getUserName() + " (Reviewer)");
        welcomeLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Button viewProfileButton = new Button("My Reviewer Profile");
        viewProfileButton.setOnAction(e -> openReviewerProfile());

        Button forumButton = new Button("Go to Forum");
        forumButton.setOnAction(e -> openForum(primaryStage));

        Button logoutButton = new Button("Log Out");
        logoutButton.setOnAction(e -> new UserLoginPage(databaseHelper).show(primaryStage));

        VBox layout = new VBox(15, welcomeLabel, viewProfileButton, forumButton, logoutButton);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center;");

        primaryStage.setScene(new Scene(layout, 600, 300));
        primaryStage.setTitle("Reviewer Dashboard");
        primaryStage.show();
    }

    private void openReviewerProfile() {
        ReviewerProfilePage profilePage = new ReviewerProfilePage(databaseHelper, user);
        Stage profileStage = new Stage();
        profilePage.show(profileStage);
    }

    private void openForum(Stage primaryStage) {
        ForumPage forumPage = new ForumPage(user, databaseHelper);
        forumPage.show(primaryStage);
    }
}
