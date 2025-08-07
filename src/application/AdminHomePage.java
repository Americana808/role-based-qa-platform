package application;

import databasePart1.DatabaseHelper;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.sql.SQLException;
import java.util.List;

public class AdminHomePage {
    private DatabaseHelper databaseHelper;
    private User user;
    private Stage primaryStage;
    private ListView<String> userList;
    private TextField usernameField;
    private TextField roleField;
    private Button addRoleButton;
    private Button removeRoleButton;
    private Label adminLabel;

    public AdminHomePage(DatabaseHelper databaseHelper, User user) {
        this.databaseHelper = databaseHelper;
        this.user = user;
    }
    
    public static void quit(Stage primaryStage, DatabaseHelper databaseHelper, User user) {
    	System.out.println("Quiting...");
    	AdminHomePage adminPage = new AdminHomePage(databaseHelper, user);
    	adminPage.show(primaryStage);
    }

    public void show(Stage primaryStage) {
        this.primaryStage = primaryStage;
        adminLabel = new Label("Hello, Admin!");
        adminLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        userList = new ListView<>();
        try {
            List<String> users = databaseHelper.getAllUsers();
            userList.getItems().addAll(users);
        } catch (SQLException e) {
            userList.getItems().add("Error loading users.");
            e.printStackTrace();
        }

        usernameField = new TextField();
        usernameField.setPromptText("Enter Username");

        roleField = new TextField();
        roleField.setPromptText("Enter Role");

        addRoleButton = new Button("Add Role");
        addRoleButton.setOnAction(e -> {
            try {
                boolean success = databaseHelper.addRoleToUser(usernameField.getText(), roleField.getText());
                if (success) {
                    Alert alert = new Alert(Alert.AlertType.INFORMATION, "Role added successfully!", ButtonType.OK);
                    alert.showAndWait();
                    userList.getItems().setAll(databaseHelper.getAllUsers()); // Refresh list
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        removeRoleButton = new Button("Remove Role");
        removeRoleButton.setOnAction(e -> {
            try {
                boolean success = databaseHelper.removeRoleFromUser(usernameField.getText(), roleField.getText());
                if (success) {
                    Alert alert = new Alert(Alert.AlertType.INFORMATION, "Role removed successfully!", ButtonType.OK);
                    alert.showAndWait();
                    userList.getItems().setAll(databaseHelper.getAllUsers()); // Refresh list
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        Button logoutButton = new Button("Logout");
        logoutButton.setOnAction(e -> UserLoginPage.logout(primaryStage, databaseHelper));

        Button inviteButton = new Button("Invite");
        inviteButton.setOnAction(e -> {
            new InvitationPage().show(databaseHelper, primaryStage, user);
        });

        Button adminRequestsButton = new Button("Manage Admin Requests");
        adminRequestsButton.setOnAction(e -> showAdminRequests());

        VBox layout = new VBox(10, logoutButton, inviteButton, adminLabel, userList, usernameField, roleField, addRoleButton, removeRoleButton, adminRequestsButton);
        layout.setStyle("-fx-alignment: center; -fx-padding: 20;");

        Scene adminScene = new Scene(layout, 800, 600);
        primaryStage.setScene(adminScene);
        primaryStage.setTitle("Admin Page");
        primaryStage.show();
    }

    /**
     * Shows the admin requests page.
     */
    private void showAdminRequests() {
        AdminRequestPage adminRequestPage = new AdminRequestPage(databaseHelper, user);
        adminRequestPage.show(primaryStage);
    }
}
