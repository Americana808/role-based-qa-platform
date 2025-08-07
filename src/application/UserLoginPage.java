package application;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.*;

import databasePart1.*;

/**
 * The UserLoginPage class provides a login interface for users to access their accounts.
 * It validates the user's credentials and navigates to the appropriate page upon successful login.
 */
public class UserLoginPage {
	
    private final DatabaseHelper databaseHelper;

    public UserLoginPage(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }
    
    public static void logout(Stage primaryStage, DatabaseHelper databaseHelper) {
    	System.out.println("Logging out...");
    	UserLoginPage loginPage = new UserLoginPage(databaseHelper);
    	loginPage.show(primaryStage);
    }
    
    public void loginUser(Stage primaryStage, String userName, String password) throws SQLException {
    	List<String> roles = databaseHelper.getUserRoles(userName);
    	
    	if (roles.isEmpty()) {
    		 Alert alert = new Alert(Alert.AlertType.INFORMATION);
             alert.setTitle("Login Failed");
             alert.setHeaderText(null);
             alert.setContentText("Invalid credentials or no role assigned");
             alert.showAndWait();
             return;
    	}
    	
    	if (roles.size() == 1) {
    		redirectToRoleScreen(primaryStage, roles.get(0), userName);
    	} else {
    		showRoleSelectionScreen(primaryStage, roles, userName);
    	}
    	
    }

    private void showRoleSelectionScreen(Stage primaryStage, List<String> roles, String userName) {
    	Stage roleStage = new Stage();
    	roleStage.setTitle("Select your role");
    	
    	VBox layout = new VBox(10);
    	layout.setStyle("-fx-padding: 20; -fx-alignment: center;");
    	
    	Label label = new Label("Select the role you want to use: ");
    	layout.getChildren().add(label);
    	
    	for (String role : roles) {
    		Button roleButton = new Button(role);
    		roleButton.setOnAction(e -> {
    			redirectToRoleScreen(primaryStage, role, userName);
    			roleStage.close();
    		});
    		layout.getChildren().add(roleButton);
    	}
    	
    	Scene scene = new Scene(layout, 300, 200);
    	roleStage.setScene(scene);
    	roleStage.show();
    }
    
    private void redirectToRoleScreen(Stage primaryStage, String role, String userName) {
        // Create a user object with the provided username
        User user = new User(userName, "", role);
        
        switch (role.toLowerCase()) {
            case "admin":
                new AdminHomePage(databaseHelper, user).show(primaryStage);
                break;
            case "student":
                StudentHomePage studentPage = new StudentHomePage(databaseHelper);
                studentPage.setUser(user);
                studentPage.show(primaryStage);
                break;
            case "instructor":
                InstructorHomePage instructorPage = new InstructorHomePage();
                instructorPage.InstructorPage(databaseHelper, user);
                instructorPage.show(primaryStage);
                break;
            case "staff":
                StaffHomePage staffPage = new StaffHomePage(databaseHelper, user);
                staffPage.show(primaryStage);
                break;
            case "reviewer":
            	ReviewerHomePage reviewerHomePage = new ReviewerHomePage(databaseHelper, user);
            	reviewerHomePage.show(primaryStage);
                break;
            default:
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Error");
                alert.setHeaderText(null);
                alert.setContentText("Unknown role: " + role);
                alert.showAndWait();
                break;
        }
    }
    
    public void show(Stage primaryStage) {
    	Label infoLabel = new Label("Welcome! Log in on this screen.");
    	infoLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: beige;");
    	
    	// Input field for the user's userName, password
        TextField userNameField = new TextField();
        userNameField.setPromptText("Enter userName");
        userNameField.setMaxWidth(250);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter Password");
        passwordField.setMaxWidth(250);
        
        // Label to display error messages
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12px;");


        Button loginButton = new Button("Login");
        
        loginButton.setOnAction(a -> {
        	// Retrieve user inputs
            String userName = userNameField.getText();
            String password = passwordField.getText();
            
            System.out.println("Attempting to login user: " + userName);
            
            try {
            	User user = new User(userName, password, "");
            	
            	// First check if the user exists and credentials are valid
            	if (databaseHelper.login(user)) {
            		System.out.println("Login credentials valid for user: " + userName);
            		
            		// Retrieve the user's roles from the database
            		List<String> roles = databaseHelper.getUserRoles(userName);
            		System.out.println("Retrieved roles for user " + userName + ": " + roles);
            		
            		if (!roles.isEmpty()) {
            			if (roles.size() == 1) {
            				System.out.println("User has single role: " + roles.get(0));
            				redirectToRoleScreen(primaryStage, roles.get(0), userName);
            			} else {
            				System.out.println("User has multiple roles: " + roles);
            				showRoleSelectionScreen(primaryStage, roles, userName);
            			}
            		} else {
            			System.out.println("No roles found for user: " + userName);
            			errorLabel.setText("Error: No user information available.");
            		}
            	} else {
            		System.out.println("Invalid credentials for user: " + userName);
            		errorLabel.setText("Error logging in: Invalid credentials.");
            	}
            	
            } catch (SQLException e) {
                System.err.println("Database error: " + e.getMessage());
                e.printStackTrace();
                errorLabel.setText("Database error: " + e.getMessage());
            } 
        });
        
        Button back = new Button("back");
        back.setOnAction(e -> SetupLoginSelectionPage.back(primaryStage, databaseHelper));
        
        VBox layout = new VBox(10, infoLabel);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center; -fx-background-color: #FFD700");
        layout.getChildren().addAll(userNameField, passwordField, loginButton, back, errorLabel);

        primaryStage.setScene(new Scene(layout, 800, 400));
        primaryStage.setTitle("User Login");
        primaryStage.show();
    }
}
