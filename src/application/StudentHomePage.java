package application;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import databasePart1.*;

public class StudentHomePage {
    private final DatabaseHelper databaseHelper;
    private User user;

    // Fix constructor name and make it public
    public StudentHomePage(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    // Add method to set user
    public void setUser(User user) {
        this.user = user;
    }

    public void show(Stage primaryStage) {
        // Check if user is set
        if (user == null) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("No user information available");
            alert.showAndWait();
            new UserLoginPage(databaseHelper).show(primaryStage);
            return;
        }

        Label welcomeLabel = new Label("Welcome, " + user.getUserName() + "! (Student)");
        welcomeLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Button forumButton = new Button("Go to Forum");
        forumButton.setOnAction(e -> openForum(primaryStage));
        
        Button logoutButton = new Button("Log Out");
        logoutButton.setOnAction(e -> UserLoginPage.logout(primaryStage, databaseHelper));

        Button requestReviewerButton = new Button("Request Reviewer Role");
        requestReviewerButton.setOnAction(e -> showReviewerRequestForm());
        
        Button manageTrustedReviewersButton = new Button("Manage Trusted Reviewers");
        manageTrustedReviewersButton.setOnAction(e -> {
            TrustedReviewersPage trustedPage = new TrustedReviewersPage(user, databaseHelper);
            trustedPage.show(primaryStage);
        });

        VBox layout = new VBox(15);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center;");
        layout.getChildren().add(forumButton);
        layout.getChildren().add(requestReviewerButton);
        layout.getChildren().addAll(welcomeLabel, manageTrustedReviewersButton, logoutButton);

        Scene scene = new Scene(layout, 600, 300);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Student Dashboard");
        primaryStage.show();
    }
    
    private void openForum(Stage primaryStage) {
    	ForumPage forumPage = new ForumPage(user, databaseHelper);
    	forumPage.show(primaryStage);
    }

    private void showReviewerRequestForm() {
        ReviewerRequestForm requestForm = new ReviewerRequestForm(databaseHelper, user.getUserName());
        Stage stage = new Stage();
        stage.setTitle("Request Reviewer Role");
        stage.setScene(new Scene(requestForm));
        stage.show();
    }
}
