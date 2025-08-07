package application;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.beans.property.SimpleStringProperty;
import databasePart1.DatabaseHelper;
import java.util.List;

/**
 * The ReviewerRequestManager class provides a user interface for instructors to manage
 * reviewer role requests from students. It allows instructors to view pending requests,
 * approve or reject them, and provide comments.
 */
public class ReviewerRequestManager extends VBox {
    private DatabaseHelper dbHelper;
    private TableView<ReviewerRequest> requestTable;
    private TextArea commentArea;
    
    /**
     * Constructor for the ReviewerRequestManager.
     * 
     * @param dbHelper The DatabaseHelper instance to use for database operations
     */
    public ReviewerRequestManager(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
        this.setSpacing(10);
        this.setPadding(new Insets(10));
        
        // Create the request table
        createRequestTable();
        
        // Create the comment area
        commentArea = new TextArea();
        commentArea.setPromptText("Enter your comments here...");
        commentArea.setPrefRowCount(3);
        
        // Create action buttons
        HBox buttonBox = new HBox(10);
        Button approveButton = new Button("Approve");
        Button rejectButton = new Button("Reject");
        
        approveButton.setOnAction(e -> handleRequest("approved"));
        rejectButton.setOnAction(e -> handleRequest("rejected"));
        
        buttonBox.getChildren().addAll(approveButton, rejectButton);
        
        // Add all components to the layout
        this.getChildren().addAll(
            new Label("Reviewer Role Requests"),
            requestTable,
            new Label("Comments:"),
            commentArea,
            buttonBox
        );
        
        // Load initial data
        refreshRequests();
    }
    
    /**
     * Creates the table view for displaying reviewer requests.
     */
    private void createRequestTable() {
        requestTable = new TableView<>();
        
        TableColumn<ReviewerRequest, String> studentCol = new TableColumn<>("Student");
        studentCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStudentUsername()));
        
        TableColumn<ReviewerRequest, String> dateCol = new TableColumn<>("Request Date");
        dateCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRequestDate()));
        
        TableColumn<ReviewerRequest, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));
        
        requestTable.getColumns().add(studentCol);
        requestTable.getColumns().add(dateCol);
        requestTable.getColumns().add(statusCol);
        
        requestTable.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
    }
    
    /**
     * Handles the approval or rejection of a reviewer request.
     * 
     * @param status The new status to set ("approved" or "rejected")
     */
    private void handleRequest(String status) {
        ReviewerRequest selectedRequest = requestTable.getSelectionModel().getSelectedItem();
        if (selectedRequest == null) {
            showAlert("Please select a request to " + status);
            return;
        }
        
        String comment = commentArea.getText().trim();
        if (dbHelper.updateReviewerRequest(selectedRequest.getId(), status, comment)) {
            showAlert("Request " + status + " successfully");
            refreshRequests();
            commentArea.clear();
        } else {
            showAlert("Failed to update request");
        }
    }
    
    /**
     * Refreshes the request table with the latest data from the database.
     */
    public void refreshRequests() {
        requestTable.getItems().clear();
        List<ReviewerRequest> requests = dbHelper.getPendingReviewerRequests();
        requestTable.getItems().addAll(requests);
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