package application;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.Collections;

import databasePart1.*;

/**
 * The SetupAdmin class handles the setup process for creating an administrator account.
 * This is intended to be used by the first user to initialize the system with admin credentials.
 */
public class AdminSetupPage {
	
    private final DatabaseHelper databaseHelper;

    public AdminSetupPage(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    public void show(Stage primaryStage) {
    	Label infoLabel = new Label("Administrator Setup: As a new user, you are setting up an admin account.");
    	infoLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: beige;");
    	
    	// Input fields for userName and password
        TextField userNameField = new TextField();
        userNameField.setPromptText("Enter Admin UserName");
        userNameField.setMaxWidth(250);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter Password");
        passwordField.setMaxWidth(250);

        Button setupButton = new Button("Setup");
        
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12px;");
        
        
        setupButton.setOnAction(a -> {
        	// Retrieve user input
            String userName = userNameField.getText();
            String password = passwordField.getText();
            
            String usernameValidationResult = UserNameRecognizer.checkForValidUserName(userName);
            String passwordValidationResult = PasswordEvaluator.evaluatePassword(password);
            
            if (!usernameValidationResult.isEmpty()) {
            	errorLabel.setText("UserName Error: " + usernameValidationResult);
            	return;
            }
            
            if (!passwordValidationResult.isEmpty()) {
            	errorLabel.setText("Password Error: " + passwordValidationResult);
            	return;
            }
            
            try {
            	// Create a new User object with admin role and register in the database
            	User user=new User(userName, password, "admin");
                databaseHelper.register(user, Collections.singletonList("admin"));
                System.out.println("Administrator setup completed.");
                
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Registration completed.");
                alert.setHeaderText(null);
                alert.setContentText("Admin account created. Please log in.");
                alert.showAndWait();
                
                
                new UserLoginPage(databaseHelper).show(primaryStage);
                // Navigate to the Welcome Login Page
                //new WelcomeLoginPage(databaseHelper).show(primaryStage,user);
            } catch (SQLException e) {
                System.err.println("Database error: " + e.getMessage());
                e.printStackTrace();
            }
        });

        VBox layout = new VBox(10, infoLabel, userNameField, passwordField, setupButton, errorLabel);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center; -fx-background-color: linear-gradient(to right, #800000, #FFD700);");
        //layout.setStyle("-fx-padding: 20; -fx-alignment: center; " + "-fx-background-image: url('/application/resources/background.jpg'); " +"-fx-background-size: cover;");

        primaryStage.setScene(new Scene(layout, 800, 400));
        primaryStage.setTitle("Administrator Setup");
        primaryStage.show();
    }
}
