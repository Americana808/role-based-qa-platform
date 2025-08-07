package application;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import databasePart1.DatabaseHelper;
import java.util.List;

/**
 * The ReviewerProfilePage class provides a user interface for reviewers to manage their profile.
 * It allows reviewers to:
 * - View and edit their experience
 * - View their review history
 * - View feedback received from students
 */
public class ReviewerProfilePage {
    private DatabaseHelper databaseHelper;
    private User user;

    /**
     * Constructs a new ReviewerProfilePage with the specified database helper and user.
     * 
     * @param databaseHelper The database helper for accessing and storing reviewer data
     * @param user The reviewer user whose profile is being displayed
     */
    public ReviewerProfilePage(DatabaseHelper databaseHelper, User user) {
        this.databaseHelper = databaseHelper;
        this.user = user;
    }

    /**
     * Displays the reviewer profile page in the specified stage.
     * The page includes:
     * - A header with the reviewer's username
     * - A text area for editing experience
     * - Buttons for saving experience, viewing reviews, and viewing feedback
     * 
     * @param profileStage The JavaFX stage to display the profile page
     */
    public void show(Stage profileStage) {
        Label header = new Label("Reviewer Profile: " + user.getUserName());
        header.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TextArea experienceArea = new TextArea();
        experienceArea.setPromptText("Write your experience here...");
        experienceArea.setPrefRowCount(4);

        Button saveExperienceButton = new Button("Save Experience");
        saveExperienceButton.setOnAction(e -> {
            String experience = experienceArea.getText().trim();
            if (!experience.isEmpty()) {
                databaseHelper.saveReviewerExperience(user.getUserName(), experience);
                showAlert("Experience saved successfully!");
            } else {
                showAlert("Experience cannot be empty.");
            }
        });

        Button viewReviewsButton = new Button("View My Reviews");
        viewReviewsButton.setOnAction(e -> showReviews());

        Button viewFeedbackButton = new Button("View Feedback Received");
        viewFeedbackButton.setOnAction(e -> showFeedback());

        VBox layout = new VBox(10, header, experienceArea, saveExperienceButton, viewReviewsButton, viewFeedbackButton);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center;");

        Scene scene = new Scene(layout, 500, 500);
        profileStage.setScene(scene);
        profileStage.setTitle("Reviewer Profile");
        profileStage.show();
    }

    /**
     * Displays a list of all reviews submitted by the reviewer.
     * For each review, shows:
     * - Review ID
     * - Review text
     * - Number of feedback points received
     */
    private void showReviews() {
        List<Review> reviews = databaseHelper.getReviewsByReviewer(user.getUserName());
        StringBuilder content = new StringBuilder();

        for (Review review : reviews) {
            content.append("Review ID: ").append(review.getId())
                   .append(" | Text: ").append(review.getText())
                   .append(" | Feedbacks: ").append(review.getFeedbackCount())
                   .append("\n\n");
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION, content.toString(), ButtonType.OK);
        alert.setTitle("My Reviews");
        alert.setHeaderText("List of Reviews");
        alert.showAndWait();
    }

    /**
     * Displays all feedback received from students on the reviewer's reviews.
     * Each feedback is displayed as a bullet point in a dialog.
     */
    private void showFeedback() {
        List<String> feedbacks = databaseHelper.getFeedbacksReceived(user.getUserName());
        StringBuilder content = new StringBuilder();

        for (String feedback : feedbacks) {
            content.append("- ").append(feedback).append("\n");
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION, content.toString(), ButtonType.OK);
        alert.setTitle("Feedback Received");
        alert.setHeaderText("Student Feedback on Your Reviews");
        alert.showAndWait();
    }

    /**
     * Shows an alert dialog with the specified message.
     * 
     * @param message The message to display in the alert
     */
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.setTitle("Notification");
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
