package application;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import databasePart1.DatabaseHelper;

/**
 * The ReviewerRequestForm class provides a user interface for students to request
 * the reviewer role. It includes a form with a reason field and submit button.
 */
public class ReviewerRequestForm extends VBox {
    private DatabaseHelper dbHelper;
    private TextArea reasonArea;
    private String username;
    
    /**
     * Constructor for the ReviewerRequestForm.
     * 
     * @param dbHelper The DatabaseHelper instance to use for database operations
     * @param username The username of the student making the request
     */
    public ReviewerRequestForm(DatabaseHelper dbHelper, String username) {
        this.dbHelper = dbHelper;
        this.username = username;
        this.setSpacing(10);
        this.setPadding(new Insets(10));
        
        // Create the reason input area
        reasonArea = new TextArea();
        reasonArea.setPromptText("Please explain why you would like to become a reviewer...");
        reasonArea.setPrefRowCount(5);
        
        // Create the submit button
        Button submitButton = new Button("Submit Request");
        submitButton.setOnAction(e -> handleSubmit());
        
        // Add all components to the layout
        this.getChildren().addAll(
            new Label("Request Reviewer Role"),
            new Label("Reason:"),
            reasonArea,
            submitButton
        );
    }
    
    /**
     * Handles the submission of a reviewer role request.
     */
    private void handleSubmit() {
        String reason = reasonArea.getText().trim();
        if (reason.isEmpty()) {
            showAlert("Please provide a reason for your request");
            return;
        }
        
        if (dbHelper.createReviewerRequest(username)) {
            showAlert("Your request has been submitted successfully");
            reasonArea.clear();
        } else {
            showAlert("Failed to submit request. Please try again later.");
        }
    }
    
    /**
     * Shows an alert dialog with the given message.
     * 
     * @param message The message to display in the alert
     */
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Reviewer Request");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
} 