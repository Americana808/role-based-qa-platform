package application;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import databasePart1.DatabaseHelper;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

//import UserNameRecognizer.java;

/**
 * SetupAccountPage class handles the account setup process for new users.
 * Users provide their userName, password, and a valid invitation code to register.
 */
public class SetupAccountPage {
	
    private final DatabaseHelper databaseHelper;
    // DatabaseHelper to handle database operations.
    public SetupAccountPage(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    /**
     * Displays the Setup Account page in the provided stage.
     * @param primaryStage The primary stage where the scene will be displayed.
     */
    public void show(Stage primaryStage) {
    	// Input fields for userName, password, and invitation code
    	
    	TextField userNameField = new TextField();
        userNameField.setPromptText("Enter userName");
        userNameField.setMaxWidth(250);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter Password");
        passwordField.setMaxWidth(250);
        
        TextField inviteCodeField = new TextField();
        inviteCodeField.setPromptText("Enter InvitationCode");
        
        inviteCodeField.setMaxWidth(250);
        
        Label roleLabel = new Label("Select your role(s)");
        CheckBox studentCheckBox = new CheckBox("Student");
        CheckBox instructorCheckBox = new CheckBox("Instructor");
        CheckBox staffCheckBox = new CheckBox("Staff");
        CheckBox reviewerCheckBox = new CheckBox("Reviewer");
        
        // Label to display error messages for invalid input or registration issues
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12px;");
        

        Button setupButton = new Button("Setup");
        
        setupButton.setOnAction(a -> {
        	// Retrieve user input
      
            String userName = userNameField.getText();
            String password = passwordField.getText();
            String code = inviteCodeField.getText();
            
            
            
            //Validate username and password
            String userNameValidationResult = UserNameRecognizer.checkForValidUserName(userName);
            String passwordValidationResult = PasswordEvaluator.evaluatePassword(password);
            
            if (!userNameValidationResult.isEmpty()) {
            	errorLabel.setText("UserName Error: " + userNameValidationResult);
            	return;
            }
            
            if (!passwordValidationResult.isEmpty()) {
            	errorLabel.setText("Password error: " + passwordValidationResult);
            	return;
            }
            
            List<String> selectedRoles = new ArrayList<>();
            if (studentCheckBox.isSelected()) selectedRoles.add("student");
            if (instructorCheckBox.isSelected()) selectedRoles.add("instructor");
            if (staffCheckBox.isSelected()) selectedRoles.add("staff");
            if (reviewerCheckBox.isSelected()) selectedRoles.add("reviewer");
            
            if (selectedRoles.isEmpty()) {
            	errorLabel.setText("Please select at least one role.");
            	return;
            }
            
            
            try {
            	// Check if the user already exists
            	if(!databaseHelper.doesUserExist(userName)) {
            		
            		// Validate the invitation code
            		if(databaseHelper.validateInvitationCode(code)) {
            			
            			// Create a new user and register them in the database
		            	User user=new User(userName, password, selectedRoles.get(0));
		                databaseHelper.register(user, selectedRoles);
		                
		                if (selectedRoles.size() > 1) {
		                	showRoleSelectionScreen(primaryStage, selectedRoles, user);
		                } else {
		                	redirectToRoleScreen(primaryStage, selectedRoles.get(0), user);
		                }
		                
		             // Navigate to the Welcome Login Page
		                //new WelcomeLoginPage(databaseHelper).show(primaryStage,user);
            		}
            		else {
            			errorLabel.setText("Please enter a valid invitation code");
            		}
            	}
            	else {
            		errorLabel.setText("This useruserName is taken!!.. Please use another to setup an account");
            	}
            	
            } catch (SQLException e) {
                System.err.println("Database error: " + e.getMessage());
                e.printStackTrace();
            }
        });
        
        Button back = new Button("back");
        back.setOnAction(e -> SetupLoginSelectionPage.back(primaryStage, databaseHelper));

        VBox layout = new VBox(10);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center;");
        layout.getChildren().addAll(userNameField, passwordField,inviteCodeField, roleLabel, studentCheckBox, instructorCheckBox, staffCheckBox, reviewerCheckBox, setupButton, back, errorLabel);

        primaryStage.setScene(new Scene(layout, 800, 400));
        primaryStage.setTitle("Account Setup");
        primaryStage.show();
    }
    
    
    private void showRoleSelectionScreen(Stage primaryStage, List<String> roles, User user) {
    	Stage roleStage = new Stage();
    	roleStage.setTitle("Select your role");
    	
    	VBox layout = new VBox(10);
    	layout.setStyle("-fx-padding: 20; -fx-alignment: center;");
    	
    	Label label = new Label("Select the role you want to use: ");
    	layout.getChildren().add(label);
    	
    	for (String role : roles) {
    		Button roleButton = new Button(role);
    		roleButton.setOnAction(e -> {
    			redirectToRoleScreen(primaryStage, role, user);
    			roleStage.close();
    		});
    		layout.getChildren().add(roleButton);
    	}
    	
    	Scene scene = new Scene(layout, 300, 200);
    	roleStage.setScene(scene);
    	roleStage.show();
    }
    
    private void redirectToRoleScreen(Stage primaryStage, String role, User user) {
        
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
}