package application;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import databasePart1.DatabaseHelper;

public class TrustedReviewersPage {

    private ObservableList<TrustedReviewer> trustedReviewers = FXCollections.observableArrayList();
    private User currentUser;
    private DatabaseHelper databaseHelper;

    public TrustedReviewersPage(User currentUser, DatabaseHelper databaseHelper) {
        this.currentUser = currentUser;
        this.databaseHelper = databaseHelper;
    }

    public void show(Stage primaryStage) {
        Label header = new Label("Manage Trusted Reviewers");
        header.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        // Fields for adding a new trusted reviewer
        TextField reviewerField = new TextField();
        reviewerField.setPromptText("Reviewer Username");

        TextField weightField = new TextField();
        weightField.setPromptText("Weight (integer)");

        Button addButton = new Button("Add Reviewer");

        // ListView to display trusted reviewers
        ListView<TrustedReviewer> listView = new ListView<>(trustedReviewers);

        // Fields and buttons for updating/removing an existing reviewer
        TextField updateWeightField = new TextField();
        updateWeightField.setPromptText("New Weight");
        Button updateButton = new Button("Update Weight");
        Button deleteButton = new Button("Remove Reviewer");

        // Action for adding a reviewer
        addButton.setOnAction(e -> {
            String reviewerName = reviewerField.getText().trim();
            String weightText = weightField.getText().trim();
            if (reviewerName.isEmpty() || weightText.isEmpty()) {
                showAlert("Please provide both reviewer username and weight.");
                return;
            }
            try {
                int weight = Integer.parseInt(weightText);
                // Check if the user exists
                if (!databaseHelper.doesUserExist(reviewerName)) {
                    showAlert("User '" + reviewerName + "' does not exist.");
                    return;
                }
                // Check if the user is actually a reviewer
                String role = databaseHelper.getUserRole(reviewerName);
                if (role == null || !role.equalsIgnoreCase("reviewer")) {
                    showAlert("User '" + reviewerName + "' is not a reviewer.");
                    return;
                }
                // Prevent duplicates
                for (TrustedReviewer tr : trustedReviewers) {
                    if (tr.getReviewerUsername().equalsIgnoreCase(reviewerName)) {
                        showAlert("Reviewer already exists in your trusted list.");
                        return;
                    }
                }
                TrustedReviewer tr = new TrustedReviewer(reviewerName, weight);
                trustedReviewers.add(tr);
                reviewerField.clear();
                weightField.clear();
            } catch (NumberFormatException ex) {
                showAlert("Weight must be an integer.");
            }
        });

        // Action for updating a reviewer’s weight
        updateButton.setOnAction(e -> {
            TrustedReviewer selected = listView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("Please select a reviewer to update.");
                return;
            }
            String newWeightText = updateWeightField.getText().trim();
            if (newWeightText.isEmpty()) {
                showAlert("Please enter a new weight.");
                return;
            }
            try {
                int newWeight = Integer.parseInt(newWeightText);
                selected.setWeight(newWeight);
                listView.refresh();
                updateWeightField.clear();
            } catch (NumberFormatException ex) {
                showAlert("Weight must be an integer.");
            }
        });

        // Action for removing a reviewer
        deleteButton.setOnAction(e -> {
            TrustedReviewer selected = listView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("Please select a reviewer to remove.");
                return;
            }
            trustedReviewers.remove(selected);
        });

        VBox layout = new VBox(10);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center;");

        layout.getChildren().addAll(
            header, reviewerField, weightField, addButton,
            listView, updateWeightField, updateButton, deleteButton
        );

        Scene scene = new Scene(layout, 400, 500);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Trusted Reviewers Management");
        primaryStage.show();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.setTitle("Notification");
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
