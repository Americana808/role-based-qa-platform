package application;

import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import databasePart1.DatabaseHelper;
import java.util.*;
import java.sql.SQLException;

/**
 * StaffHomePage class represents the main interface for staff users in the CSE360 application.
 * This class implements the following user stories:
 * <ul>
 *   <li>1.1. Staff access to private messages between users - Allows staff to view and send private messages</li>
 *   <li>1.2. Staff access to the forum - Provides access to the course forum for viewing and posting</li>
 *   <li>1.3. Staff ability to contact admin - Enables direct communication with administrators</li>
 *   <li>1.4. Staff ability to message instructors - Facilitates communication with course instructors</li>
 *   <li>1.5. Staff comment feature for instructors - Allows staff to provide feedback on instructors</li>
 * </ul>
 * 
 * The class provides a graphical user interface with buttons for accessing various staff functionalities
 * and manages the interaction between the staff user and the database. It uses JavaFX for the UI components
 * and maintains observable lists for real-time updates of messages and comments.
 * 
 * @author Team
 * @version 1.0
 * @since 2024
 */
public class StaffHomePage {
    /** Database helper instance for performing database operations and queries */
    private DatabaseHelper databaseHelper;
    
    /** Current staff user instance representing the logged-in staff member */
    private User user;
    private Stage primaryStage;
    
    /** Observable list for storing and displaying private messages with real-time updates */
    private ObservableList<Map<String, Object>> messagesList = FXCollections.observableArrayList();
    
    /** Observable list for storing and displaying instructor comments with real-time updates */
    private ObservableList<Map<String, Object>> commentsList = FXCollections.observableArrayList();

    /**
     * Constructs a new StaffHomePage with the specified database helper and user.
     * Initializes the staff interface with the necessary database connection and user context.
     * 
     * @param databaseHelper The database helper instance for database operations
     * @param user The staff user instance representing the logged-in staff member
     * @throws IllegalArgumentException if databaseHelper or user is null
     */
    public StaffHomePage(DatabaseHelper databaseHelper, User user) {
        if (databaseHelper == null || user == null) {
            throw new IllegalArgumentException("DatabaseHelper and User cannot be null");
        }
        this.databaseHelper = databaseHelper;
        this.user = user;
    }

    /**
     * Displays the staff home page interface.
     * This method creates and shows the main staff dashboard with buttons for:
     * <ul>
     *   <li>Accessing the forum - Opens the course forum interface</li>
     *   <li>Viewing private messages - Shows the private messaging window</li>
     *   <li>Contacting admin - Opens the admin contact interface</li>
     *   <li>Managing instructor comments - Displays the instructor feedback window</li>
     *   <li>Logging out - Returns to the login page</li>
     *   <li>Viewing admin requests - Shows the admin requests window</li>
     * </ul>
     * 
     * @param primaryStage The primary stage for the application window
     * @throws IllegalArgumentException if primaryStage is null
     */
    public void show(Stage primaryStage) {
        Label welcomeLabel = new Label("Welcome, " + user.getUserName() + "! (Staff)");
        welcomeLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Create buttons for different functionalities
        Button forumButton = new Button("Access Forum");
        forumButton.setOnAction(e -> openForum(primaryStage));

        Button viewMessagesButton = new Button("View Private Messages");
        viewMessagesButton.setOnAction(e -> showMessagesWindow());

        Button contactAdminButton = new Button("Contact Admin");
        contactAdminButton.setOnAction(e -> showAdminContactWindow());

        Button instructorCommentsButton = new Button("Instructor Comments");
        instructorCommentsButton.setOnAction(e -> showInstructorCommentsWindow());

        Button logoutButton = new Button("Log Out");
        logoutButton.setOnAction(e -> new UserLoginPage(databaseHelper).show(primaryStage));

        Button adminRequestsButton = new Button("View Admin Requests");
        adminRequestsButton.setOnAction(e -> showAdminRequests());

        // Create layout
        VBox layout = new VBox(15);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center;");
        layout.getChildren().addAll(
            welcomeLabel,
            forumButton,
            viewMessagesButton,
            contactAdminButton,
            instructorCommentsButton,
            adminRequestsButton,
            logoutButton
        );

        Scene scene = new Scene(layout, 600, 400);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Staff Dashboard");
        primaryStage.show();
    }

    /**
     * Opens the forum page in a new window.
     * This method creates and shows the forum interface where staff can:
     * <ul>
     *   <li>View existing forum posts</li>
     *   <li>Create new forum posts</li>
     *   <li>Reply to existing posts</li>
     * </ul>
     * 
     * @param primaryStage The primary stage for the application window
     * @throws IllegalArgumentException if primaryStage is null
     */
    void openForum(Stage primaryStage) {
        ForumPage forumPage = new ForumPage(user, databaseHelper);
        forumPage.show(primaryStage);
    }

    /**
     * Displays the private messages window.
     * This window allows staff to:
     * <ul>
     *   <li>View all private messages in a scrollable list</li>
     *   <li>Send new messages to any user in the system</li>
     *   <li>See message history with timestamps and sender/receiver information</li>
     *   <li>Refresh the message list to see new messages</li>
     * </ul>
     * 
     * @throws SQLException if there is an error accessing the database
     */
    void showMessagesWindow() {
        Stage messageStage = new Stage();
        messageStage.setTitle("Private Messages");

        // Create message list view
        ListView<Map<String, Object>> messageListView = new ListView<>(messagesList);
        messageListView.setCellFactory(lv -> new ListCell<Map<String, Object>>() {
            @Override
            protected void updateItem(Map<String, Object> item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String sender = (String) item.get("sender");
                    String receiver = (String) item.get("receiver");
                    String message = (String) item.get("message");
                    String timestamp = item.get("timestamp").toString();
                    setText(String.format("%s -> %s: %s (%s)", sender, receiver, message, timestamp));
                }
            }
        });

        // Create message input area
        TextField receiverField = new TextField();
        receiverField.setPromptText("Enter receiver username");
        TextArea messageArea = new TextArea();
        messageArea.setPromptText("Enter your message");
        Button sendButton = new Button("Send Message");
        sendButton.setOnAction(e -> {
            String receiver = receiverField.getText();
            String message = messageArea.getText();
            if (!receiver.isEmpty() && !message.isEmpty()) {
                try {
                    if (databaseHelper.sendPrivateMessage(user.getUserName(), receiver, message)) {
                        messageArea.clear();
                        refreshMessages();
                    } else {
                        showAlert("Failed to send message");
                    }
                } catch (SQLException ex) {
                    showAlert("Database error: " + ex.getMessage());
                }
            }
        });

        // Create layout
        VBox messageLayout = new VBox(10);
        messageLayout.setStyle("-fx-padding: 20;");
        messageLayout.getChildren().addAll(
            new Label("Send New Message"),
            receiverField,
            messageArea,
            sendButton,
            new Label("Message History"),
            messageListView
        );

        // Refresh messages
        try {
            refreshMessages();
        } catch (SQLException ex) {
            showAlert("Error loading messages: " + ex.getMessage());
        }

        messageStage.setScene(new Scene(messageLayout, 600, 500));
        messageStage.show();
    }

    /**
     * Displays the admin contact window.
     * This window allows staff to:
     * <ul>
     *   <li>Send messages directly to the admin user</li>
     *   <li>Automatically find the admin user in the database</li>
     *   <li>Receive confirmation when messages are sent successfully</li>
     * </ul>
     * 
     * @throws SQLException if there is an error accessing the database
     */
    private void showAdminContactWindow() {
        Stage adminStage = new Stage();
        adminStage.setTitle("Contact Admin");

        TextArea messageArea = new TextArea();
        messageArea.setPromptText("Enter your message to admin");
        Button sendButton = new Button("Send to Admin");
        sendButton.setOnAction(e -> {
            String message = messageArea.getText();
            if (!message.isEmpty()) {
                try {
                    // Get admin username from database
                    List<String> users = databaseHelper.getAllUsers();
                    String adminUsername = users.stream()
                        .filter(u -> u.contains("admin"))
                        .findFirst()
                        .map(u -> u.split(" -")[0])
                        .orElse(null);

                    if (adminUsername != null) {
                        if (databaseHelper.sendPrivateMessage(user.getUserName(), adminUsername, message)) {
                            messageArea.clear();
                            showAlert("Message sent to admin successfully");
                        } else {
                            showAlert("Failed to send message to admin");
                        }
                    } else {
                        showAlert("No admin user found");
                    }
                } catch (SQLException ex) {
                    showAlert("Database error: " + ex.getMessage());
                }
            }
        });

        VBox adminLayout = new VBox(10);
        adminLayout.setStyle("-fx-padding: 20;");
        adminLayout.getChildren().addAll(
            new Label("Send Message to Admin"),
            messageArea,
            sendButton
        );

        adminStage.setScene(new Scene(adminLayout, 400, 300));
        adminStage.show();
    }

    /**
     * Displays the instructor comments window.
     * This window allows staff to:
     * <ul>
     *   <li>Select an instructor from a dropdown list of available instructors</li>
     *   <li>View existing comments for the selected instructor</li>
     *   <li>Add new comments for the instructor</li>
     *   <li>See comment history with timestamps</li>
     * </ul>
     * 
     * @throws SQLException if there is an error accessing the database
     */
    private void showInstructorCommentsWindow() {
        Stage commentStage = new Stage();
        commentStage.setTitle("Instructor Comments");

        // Create instructor selection
        ComboBox<String> instructorComboBox = new ComboBox<>();
        try {
            List<String> users = databaseHelper.getAllUsers();
            List<String> instructors = new ArrayList<>();
            for (String user : users) {
                if (user.toLowerCase().contains("instructor")) {
                    instructors.add(user.split(" -")[0]);
                }
            }
            instructorComboBox.setItems(FXCollections.observableArrayList(instructors));
        } catch (SQLException ex) {
            showAlert("Error loading instructors: " + ex.getMessage());
        }

        // Create comment list view
        ListView<Map<String, Object>> commentListView = new ListView<>(commentsList);
        commentListView.setCellFactory(lv -> new ListCell<Map<String, Object>>() {
            @Override
            protected void updateItem(Map<String, Object> item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String staff = (String) item.get("staff");
                    String comment = (String) item.get("comment");
                    String timestamp = item.get("timestamp").toString();
                    setText(String.format("%s: %s (%s)", staff, comment, timestamp));
                }
            }
        });

        // Create comment input area
        TextArea commentArea = new TextArea();
        commentArea.setPromptText("Enter your comment");
        Button addCommentButton = new Button("Add Comment");
        addCommentButton.setOnAction(e -> {
            String instructor = instructorComboBox.getValue();
            String comment = commentArea.getText();
            if (instructor != null && !comment.isEmpty()) {
                try {
                    if (databaseHelper.addStaffComment(user.getUserName(), instructor, comment)) {
                        commentArea.clear();
                        refreshComments(instructor);
                    } else {
                        showAlert("Failed to add comment");
                    }
                } catch (SQLException ex) {
                    showAlert("Database error: " + ex.getMessage());
                }
            }
        });

        // Refresh comments when instructor is selected
        instructorComboBox.setOnAction(e -> {
            String selectedInstructor = instructorComboBox.getValue();
            if (selectedInstructor != null) {
                try {
                    refreshComments(selectedInstructor);
                } catch (SQLException ex) {
                    showAlert("Error loading comments: " + ex.getMessage());
                }
            }
        });

        // Create layout
        VBox commentLayout = new VBox(10);
        commentLayout.setStyle("-fx-padding: 20;");
        commentLayout.getChildren().addAll(
            new Label("Select Instructor"),
            instructorComboBox,
            new Label("Add New Comment"),
            commentArea,
            addCommentButton,
            new Label("Comment History"),
            commentListView
        );

        commentStage.setScene(new Scene(commentLayout, 600, 500));
        commentStage.show();
    }

    /**
     * Refreshes the messages list by fetching the latest messages from the database.
     * This method:
     * <ul>
     *   <li>Clears the existing messages list</li>
     *   <li>Fetches new messages from the database</li>
     *   <li>Updates the observable messages list which automatically updates the UI</li>
     * </ul>
     * 
     * @throws SQLException if there is an error accessing the database
     */
    private void refreshMessages() throws SQLException {
        messagesList.clear();
		messagesList.addAll(databaseHelper.getPrivateMessages(user.getUserName()));
    }

    /**
     * Refreshes the comments list for a specific instructor.
     * This method:
     * <ul>
     *   <li>Clears the existing comments list</li>
     *   <li>Fetches new comments for the specified instructor</li>
     *   <li>Updates the observable comments list which automatically updates the UI</li>
     * </ul>
     * 
     * @param instructorUsername The username of the instructor whose comments to refresh
     * @throws SQLException if there is an error accessing the database
     * @throws IllegalArgumentException if instructorUsername is null or empty
     */
    private void refreshComments(String instructorUsername) throws SQLException {
        commentsList.clear();
		commentsList.addAll(databaseHelper.getStaffComments(instructorUsername));
    }

    /**
     * Displays an alert dialog with the specified message.
     * This method is used to:
     * <ul>
     *   <li>Show error messages to the user</li>
     *   <li>Display success notifications</li>
     *   <li>Inform the user about important events</li>
     * </ul>
     * 
     * @param message The message to display in the alert dialog
     * @throws IllegalArgumentException if message is null or empty
     */
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Notification");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Shows the admin requests page.
     */
    private void showAdminRequests() {
    	AdminRequestPage adminRequestPage = new AdminRequestPage(databaseHelper, user);
        adminRequestPage.show(primaryStage);
    }
}
