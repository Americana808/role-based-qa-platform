package application;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.beans.property.SimpleStringProperty;
import databasePart1.DatabaseHelper;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * AdminRequestPage class provides the interface for managing admin requests.
 * This class implements the following functionality:
 * <ul>
 *   <li>Instructors can create new admin requests</li>
 *   <li>Admins can view and process requests</li>
 *   <li>Staff can view all requests</li>
 *   <li>Instructors can reopen closed requests</li>
 *   <li>All roles can view closed requests</li>
 * </ul>
 */
public class AdminRequestPage {
    private final DatabaseHelper databaseHelper;
    private final User user;
    private final Stage stage;
    private final ObservableList<Map<String, Object>> requestsList = FXCollections.observableArrayList();

    /**
     * Creates a new AdminRequestPage.
     * 
     * @param databaseHelper The database helper instance
     * @param user The current user
     */
    public AdminRequestPage(DatabaseHelper databaseHelper, User user) {
        this.databaseHelper = databaseHelper;
        this.user = user;
        this.stage = new Stage();
        stage.setTitle("Admin Requests");
    }

    /**
     * Shows the admin request page with appropriate functionality based on user role.
     */
    public void show(Stage primaryStage) {
        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        // Create request button for instructors
        if (user.getRole().equals("instructor")) {
            Button createRequestButton = new Button("Create New Request");
            createRequestButton.setOnAction(e -> showCreateRequestDialog());
            root.getChildren().add(createRequestButton);
        }

        // Table to display requests
        TableView<Map<String, Object>> requestsTable = new TableView<>();
        requestsTable.setItems(requestsList);

        // Create columns
        TableColumn<Map<String, Object>, String> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().get("id").toString()));

        TableColumn<Map<String, Object>, String> instructorColumn = new TableColumn<>("Instructor");
        instructorColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().get("instructor_username").toString()));

        TableColumn<Map<String, Object>, String> descriptionColumn = new TableColumn<>("Description");
        descriptionColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().get("description").toString()));

        TableColumn<Map<String, Object>, String> statusColumn = new TableColumn<>("Status");
        statusColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().get("status").toString()));

        TableColumn<Map<String, Object>, String> adminColumn = new TableColumn<>("Admin");
        adminColumn.setCellValueFactory(data -> new SimpleStringProperty(
            data.getValue().get("admin_username") != null ? data.getValue().get("admin_username").toString() : ""));

        TableColumn<Map<String, Object>, String> actionColumn = new TableColumn<>("Action Taken");
        actionColumn.setCellValueFactory(data -> new SimpleStringProperty(
            data.getValue().get("action_taken") != null ? data.getValue().get("action_taken").toString() : ""));

        requestsTable.getColumns().addAll(idColumn, instructorColumn, descriptionColumn, statusColumn, adminColumn, actionColumn);

        // Add action buttons based on role
        if (user.getRole().equals("admin")) {
            Button processButton = new Button("Process Request");
            processButton.setOnAction(e -> showProcessRequestDialog(requestsTable.getSelectionModel().getSelectedItem()));
            root.getChildren().add(processButton);
        } else if (user.getRole().equals("instructor")) {
            Button reopenButton = new Button("Reopen Request");
            reopenButton.setOnAction(e -> showReopenRequestDialog(requestsTable.getSelectionModel().getSelectedItem()));
            root.getChildren().add(reopenButton);
        }

        root.getChildren().add(requestsTable);
        refreshRequests();

        Scene scene = new Scene(root, 800, 600);
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Shows a dialog for creating a new admin request.
     */
    private void showCreateRequestDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Create Admin Request");
        dialog.setHeaderText("Enter request details");

        TextArea descriptionField = new TextArea();
        descriptionField.setPromptText("Enter request description");
        descriptionField.setPrefRowCount(5);

        dialog.getDialogPane().setContent(descriptionField);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK && !descriptionField.getText().trim().isEmpty()) {
                try {
                    databaseHelper.createAdminRequest(user.getUserName(), descriptionField.getText().trim());
                    refreshRequests();
                } catch (SQLException e) {
                    showAlert("Error", "Failed to create request: " + e.getMessage());
                }
            }
        });
    }

    /**
     * Shows a dialog for processing an admin request.
     */
    private void showProcessRequestDialog(Map<String, Object> request) {
        if (request == null) {
            showAlert("Error", "Please select a request to process");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Process Request");
        dialog.setHeaderText("Enter action details");

        TextArea actionField = new TextArea();
        actionField.setPromptText("Enter action taken");
        actionField.setPrefRowCount(5);

        dialog.getDialogPane().setContent(actionField);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK && !actionField.getText().trim().isEmpty()) {
                try {
                    databaseHelper.updateAdminRequest(
                        (int) request.get("id"),
                        "CLOSED",
                        user.getUserName(),
                        actionField.getText().trim()
                    );
                    refreshRequests();
                } catch (SQLException e) {
                    showAlert("Error", "Failed to process request: " + e.getMessage());
                }
            }
        });
    }

    /**
     * Shows a dialog for reopening a closed request.
     */
    private void showReopenRequestDialog(Map<String, Object> request) {
        if (request == null) {
            showAlert("Error", "Please select a request to reopen");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Reopen Request");
        dialog.setHeaderText("Enter updated request details");

        TextArea descriptionField = new TextArea();
        descriptionField.setPromptText("Enter updated request description");
        descriptionField.setPrefRowCount(5);

        dialog.getDialogPane().setContent(descriptionField);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK && !descriptionField.getText().trim().isEmpty()) {
                try {
                    databaseHelper.reopenAdminRequest(
                        (int) request.get("id"),
                        user.getUserName(),
                        descriptionField.getText().trim()
                    );
                    refreshRequests();
                } catch (SQLException e) {
                    showAlert("Error", "Failed to reopen request: " + e.getMessage());
                }
            }
        });
    }

    /**
     * Refreshes the list of admin requests.
     */
    private void refreshRequests() {
        try {
            List<Map<String, Object>> requests = databaseHelper.getAdminRequests(user.getUserName(), user.getRole());
            requestsList.clear();
            requestsList.addAll(requests);
        } catch (SQLException e) {
            showAlert("Error", "Failed to load requests: " + e.getMessage());
        }
    }

    /**
     * Shows an alert dialog with the given title and message.
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
} 