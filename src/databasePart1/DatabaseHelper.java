package databasePart1;
import application.Answer;
import application.Question;
import application.Review;
import application.ReviewerRequest;
import application.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.sql.Connection;


/**
 * The DatabaseHelper class is responsible for managing the connection to the database,
 * performing operations such as user registration, login validation, and handling invitation codes.
 */
public class DatabaseHelper {

	// JDBC driver name and database URL 
	static final String JDBC_DRIVER = "org.h2.Driver";   
	static final String DB_URL = "jdbc:h2:~/FoundationDatabase";  

	//  Database credentials 
	static final String USER = "sa"; 
	static final String PASS = ""; 

	private Connection connection = null;
	private Statement statement = null; 
	//	PreparedStatement pstmt

	public void connectToDatabase() throws SQLException {
		try {
			Class.forName(JDBC_DRIVER); // Load the JDBC driver
			System.out.println("Connecting to database...");
			connection = DriverManager.getConnection(DB_URL, USER, PASS);
			statement = connection.createStatement(); 
			// You can use this command to clear the database and restart from fresh.
			//statement.execute("DROP ALL OBJECTS");

			createTables();  // Create the necessary tables if they don't exist
		} catch (ClassNotFoundException e) {
			System.err.println("JDBC Driver not found: " + e.getMessage());
		}
	}

	public Connection getConnection() {
        	return connection;
    	}

	private void createTables() throws SQLException {
		String userTable = "CREATE TABLE IF NOT EXISTS cse360users ("
				+ "id INT AUTO_INCREMENT PRIMARY KEY, "
				+ "userName VARCHAR(255) UNIQUE, "
				+ "password VARCHAR(255), "
				+ "role VARCHAR(20))";
		statement.execute(userTable);
		
		// Create the reviewer_requests table
		createReviewerRequestsTable();
		
		// Create the admin_requests table
		String adminRequestsTable = "CREATE TABLE IF NOT EXISTS admin_requests ("
				+ "id INT AUTO_INCREMENT PRIMARY KEY, "
				+ "instructor_username VARCHAR(255), "
				+ "description TEXT, "
				+ "status VARCHAR(20) DEFAULT 'OPEN', "
				+ "admin_username VARCHAR(255), "
				+ "action_taken TEXT, "
				+ "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
				+ "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
				+ "original_request_id INT, "
				+ "FOREIGN KEY (instructor_username) REFERENCES cse360users(userName), "
				+ "FOREIGN KEY (admin_username) REFERENCES cse360users(userName), "
				+ "FOREIGN KEY (original_request_id) REFERENCES admin_requests(id))";
		statement.execute(adminRequestsTable);
		
		//Create the roles table
		String roleTable = "CREATE TABLE IF NOT EXISTS roles("
				+ "id INT AUTO_INCREMENT PRIMARY KEY, "
				+ "roleName VARCHAR(20) UNIQUE)";
		statement.execute(roleTable);
		
		String userRolesTable = "CREATE TABLE IF NOT EXISTS user_roles("
				+ "user_id INT, "
				+ "role_id INT, "
				+ "FOREIGN KEY (user_id) REFERENCES cse360users(id), "
				+ "FOREIGN KEY (role_id) REFERENCES roles(id), "
				+ "PRIMARY KEY (user_id, role_id))";
		statement.execute(userRolesTable);
		
		// Create private messages table
		String privateMessagesTable = "CREATE TABLE IF NOT EXISTS private_messages ("
				+ "id INT AUTO_INCREMENT PRIMARY KEY, "
				+ "sender_id INT, "
				+ "receiver_id INT, "
				+ "message_text TEXT, "
				+ "timestamp DATETIME DEFAULT CURRENT_TIMESTAMP, "
				+ "is_read BOOLEAN DEFAULT FALSE, "
				+ "FOREIGN KEY (sender_id) REFERENCES cse360users(id), "
				+ "FOREIGN KEY (receiver_id) REFERENCES cse360users(id))";
		statement.execute(privateMessagesTable);
		
		// Create staff comments table
		String staffCommentsTable = "CREATE TABLE IF NOT EXISTS staff_comments ("
				+ "id INT AUTO_INCREMENT PRIMARY KEY, "
				+ "staff_id INT, "
				+ "instructor_id INT, "
				+ "comment_text TEXT, "
				+ "timestamp DATETIME DEFAULT CURRENT_TIMESTAMP, "
				+ "is_read BOOLEAN DEFAULT FALSE, "
				+ "FOREIGN KEY (staff_id) REFERENCES cse360users(id), "
				+ "FOREIGN KEY (instructor_id) REFERENCES cse360users(id))";
		statement.execute(staffCommentsTable);

		// Create questions table
		String questionsTable = "CREATE TABLE IF NOT EXISTS questions ("
				+ "id INT AUTO_INCREMENT PRIMARY KEY, "
				+ "text TEXT NOT NULL, "
				+ "author VARCHAR(255) NOT NULL, "
				+ "FOREIGN KEY (author) REFERENCES cse360users(userName))";
		statement.execute(questionsTable);

		// Create answers table
		String answersTable = "CREATE TABLE IF NOT EXISTS answers ("
				+ "id INT AUTO_INCREMENT PRIMARY KEY, "
				+ "question_id INT NOT NULL, "
				+ "text TEXT NOT NULL, "
				+ "author VARCHAR(255) NOT NULL, "
				+ "is_accepted BOOLEAN DEFAULT FALSE, "
				+ "FOREIGN KEY (question_id) REFERENCES questions(id), "
				+ "FOREIGN KEY (author) REFERENCES cse360users(userName))";
		statement.execute(answersTable);
		
		// Create forum posts table
		String forumPostsTable = "CREATE TABLE IF NOT EXISTS forum_posts ("
				+ "id INT AUTO_INCREMENT PRIMARY KEY, "
				+ "title VARCHAR(255) NOT NULL, "
				+ "content TEXT NOT NULL, "
				+ "author VARCHAR(255) NOT NULL, "
				+ "timestamp DATETIME DEFAULT CURRENT_TIMESTAMP, "
				+ "FOREIGN KEY (author) REFERENCES cse360users(userName))";
		statement.execute(forumPostsTable);
		
		String[] defaultRoles = {"admin", "student", "instructor", "staff", "reviewer"};
		for (String role : defaultRoles) {
			String insertRole = "MERGE INTO roles (roleName) KEY (roleName) VALUES (?)";
			try (PreparedStatement pstmt = connection.prepareStatement(insertRole)){
				pstmt.setString(1, role);
				pstmt.executeUpdate();
			}
		}
		
		// Create the invitation codes table
		String invitationCodesTable = "CREATE TABLE IF NOT EXISTS InvitationCodes ("
				+ "code VARCHAR(10) PRIMARY KEY, "
				+ "isUsed BOOLEAN DEFAULT FALSE)";
		statement.execute(invitationCodesTable);
	}


	// Check if the database is empty
	public boolean isDatabaseEmpty() throws SQLException {
		String query = "SELECT COUNT(*) AS count FROM cse360users";
		ResultSet resultSet = statement.executeQuery(query);
		if (resultSet.next()) {
			return resultSet.getInt("count") == 0;
		}
		return true;
	}

	// Registers a new user in the database.
	public void register(User user, List<String> roles) throws SQLException {
		//If this is the first user, set their role to admin by default
		if (isDatabaseEmpty()) {
			roles = new ArrayList<>();
			roles.add("admin");
		}
		
		String insertUser = "INSERT INTO cse360users (userName, password, role) VALUES (?, ?, ?)";
		try (PreparedStatement pstmt = connection.prepareStatement(insertUser, Statement.RETURN_GENERATED_KEYS)) {
			pstmt.setString(1, user.getUserName());
			pstmt.setString(2, user.getPassword());
			pstmt.setString(3, roles.get(0));
			pstmt.executeUpdate();
			
			ResultSet generatedKeys = pstmt.getGeneratedKeys();
			if (generatedKeys.next()) {
				int userId = generatedKeys.getInt(1);
				assignRolesToUser(userId, roles);
			}
		}
	}
	
	private void assignRolesToUser(int userId, List<String> roles) throws SQLException{
		String getRoleIdQuery = "SELECT id FROM roles WHERE roleName = ?";
		String insertUserRoleQuery = "INSERT INTO user_roles (user_id, role_id) VALUES (?, ?)";
		
		for (String role : roles) {
			//String insertRole = "INSERT INTO roles (roleName) VALUES (?) ON CONFLICT(roleName) DO NOTHING";
			try (PreparedStatement pstmtRole = connection.prepareStatement(getRoleIdQuery)) {
				pstmtRole.setString(1, role);
				ResultSet rs = pstmtRole.executeQuery();
				if (rs.next()) {
					int roleId = rs.getInt("id");
					try (PreparedStatement pstmtUserRole = connection.prepareStatement(insertUserRoleQuery)){
						pstmtUserRole.setInt(1, userId);
						pstmtUserRole.setInt(2, roleId);
						pstmtUserRole.executeUpdate();
					}
				}
			}
		}
	}
	
	public List<String> getUserRoles(String userName) throws SQLException {
		List<String> roles = new ArrayList<>();
		System.out.println("Getting roles for user: " + userName);
		
		// First check the primary role in cse360users
		String primaryRoleQuery = "SELECT role FROM cse360users WHERE userName = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(primaryRoleQuery)) {
			pstmt.setString(1, userName);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				String primaryRole = rs.getString("role");
				System.out.println("Primary role from cse360users: " + primaryRole);
				if (primaryRole != null && !primaryRole.isEmpty()) {
					roles.add(primaryRole);
				}
			} else {
				System.out.println("No user found with username: " + userName);
			}
		}
		
		// Then check roles in user_roles table
		String query = "SELECT r.roleName " +
	               "FROM roles r " +
	               "JOIN user_roles ur ON r.id = ur.role_id " +
	               "JOIN cse360users u ON ur.user_id = u.id " +
	               "WHERE u.userName = ?";
		
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, userName);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				String role = rs.getString("roleName");
				System.out.println("Role from user_roles: " + role);
				if (!roles.contains(role)) {
					roles.add(role);
				}
			}
		}
		
		// If we found a primary role but no roles in user_roles, add the primary role to user_roles
		if (roles.size() == 1) {
			String primaryRole = roles.get(0);
			System.out.println("Adding primary role to user_roles: " + primaryRole);
			addRoleToUserRoles(userName, primaryRole);
		}
		
		System.out.println("Final roles for user " + userName + ": " + roles);
		return roles;
	}
	
	// Helper method to add a role to the user_roles table
	private void addRoleToUserRoles(String userName, String roleName) throws SQLException {
		// First get the user ID
		String userIdQuery = "SELECT id FROM cse360users WHERE userName = ?";
		int userId = -1;
		try (PreparedStatement pstmt = connection.prepareStatement(userIdQuery)) {
			pstmt.setString(1, userName);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				userId = rs.getInt("id");
			}
		}
		
		if (userId == -1) {
			return; // User not found
		}
		
		// Then get the role ID
		String roleIdQuery = "SELECT id FROM roles WHERE roleName = ?";
		int roleId = -1;
		try (PreparedStatement pstmt = connection.prepareStatement(roleIdQuery)) {
			pstmt.setString(1, roleName);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				roleId = rs.getInt("id");
			}
		}
		
		if (roleId == -1) {
			return; // Role not found
		}
		
		// Check if the role is already assigned to the user
		String checkQuery = "SELECT COUNT(*) FROM user_roles WHERE user_id = ? AND role_id = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(checkQuery)) {
			pstmt.setInt(1, userId);
			pstmt.setInt(2, roleId);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next() && rs.getInt(1) > 0) {
				return; // Role already assigned
			}
		}
		
		// Add the role to the user
		String insertQuery = "INSERT INTO user_roles (user_id, role_id) VALUES (?, ?)";
		try (PreparedStatement pstmt = connection.prepareStatement(insertQuery)) {
			pstmt.setInt(1, userId);
			pstmt.setInt(2, roleId);
			pstmt.executeUpdate();
		}
	}

	// Validates a user's login credentials.
	public boolean login(User user) throws SQLException {
		String query = "SELECT * FROM cse360users WHERE userName = ? AND password = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			//pstmt.setString(1, user.getName());
			pstmt.setString(1, user.getUserName());
			pstmt.setString(2, user.getPassword());
			try (ResultSet rs = pstmt.executeQuery()) {
				return rs.next();
			}
		}
	}
	
	// Checks if a user already exists in the database based on their userName.
	public boolean doesUserExist(String userName) {
	    String query = "SELECT COUNT(*) FROM cse360users WHERE userName = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        
	        pstmt.setString(1, userName);
	        ResultSet rs = pstmt.executeQuery();
	        
	        if (rs.next()) {
	            // If the count is greater than 0, the user exists
	            return rs.getInt(1) > 0;
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return false; // If an error occurs, assume user doesn't exist
	}
	
	// Retrieves the role of a user from the database using their UserName.
	public String getUserRole(String userName) {
	    String query = "SELECT role FROM cse360users WHERE userName = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, userName);
	        ResultSet rs = pstmt.executeQuery();
	        
	        if (rs.next()) {
	            return rs.getString("role"); // Return the role if user exists
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return null; // If no user exists or an error occurs
	}
	
	// Generates a new invitation code and inserts it into the database.
	public String generateInvitationCode() {
	    String code = UUID.randomUUID().toString().substring(0, 4); // Generate a random 4-character code
	    String query = "INSERT INTO InvitationCodes (code) VALUES (?)";

	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, code);
	        pstmt.executeUpdate();
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

	    return code;
	}
	
	// Validates an invitation code to check if it is unused.
	public boolean validateInvitationCode(String code) {
	    String query = "SELECT * FROM InvitationCodes WHERE code = ? AND isUsed = FALSE";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, code);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) {
	            // Mark the code as used
	            markInvitationCodeAsUsed(code);
	            return true;
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return false;
	}
	
	
	// Marks the invitation code as used in the database.
	private void markInvitationCodeAsUsed(String code) {
	    String query = "UPDATE InvitationCodes SET isUsed = TRUE WHERE code = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, code);
	        pstmt.executeUpdate();
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	}
	
	public List<String> getAllUsers() throws SQLException {
	    List<String> users = new ArrayList<>();
	    
	    String query = "SELECT u.userName, COALESCE(GROUP_CONCAT(r.roleName), 'No Role') AS roles "
	                 + "FROM cse360users u "
	                 + "LEFT JOIN user_roles ur ON u.id = ur.user_id "
	                 + "LEFT JOIN roles r ON ur.role_id = r.id "
	                 + "GROUP BY u.userName";

	    try (PreparedStatement pstmt = connection.prepareStatement(query);
	         ResultSet rs = pstmt.executeQuery()) {

	        while (rs.next()) {
	            String username = rs.getString("userName");
	            String roles = rs.getString("roles");
	            users.add(username + " - Roles: " + roles);
	        }
	    }
	    return users;
	}
	
	public boolean addRoleToUser(String userName, String role) throws SQLException {
	    if (role.equalsIgnoreCase("admin")) {
	        System.out.println("Not allowed to manually add 'admin' role!");
	        return false;
	    }

	    String query = "INSERT INTO user_roles (user_id, role_id) " +
	                   "SELECT u.id, r.id FROM cse360users u, roles r " +
	                   "WHERE u.userName = ? AND r.roleName = ?";

	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, userName);
	        pstmt.setString(2, role);
	        int rowsAffected = pstmt.executeUpdate();
	        return rowsAffected > 0;
	    }
	}
	
	public boolean removeRoleFromUser(String userName, String role) throws SQLException {
	    // Check if it's the last admin
	    if (role.equalsIgnoreCase("admin")) {
	        String checkQuery = "SELECT COUNT(*) FROM user_roles ur " +
	                            "JOIN roles r ON ur.role_id = r.id " +
	                            "WHERE r.roleName = 'admin'";

	        try (PreparedStatement checkStmt = connection.prepareStatement(checkQuery);
	             ResultSet rs = checkStmt.executeQuery()) {

	            if (rs.next() && rs.getInt(1) <= 1) {
	                System.out.println("Cannot remove the last admin!");
	                return false;
	            }
	        }
	    }

	    String query = "DELETE FROM user_roles WHERE user_id = " +
	                   "(SELECT id FROM cse360users WHERE userName = ?) " +
	                   "AND role_id = (SELECT id FROM roles WHERE roleName = ?)";

	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, userName);
	        pstmt.setString(2, role);
	        int rowsAffected = pstmt.executeUpdate();
	        return rowsAffected > 0;
	    }
	}

	// Closes the database connection and statement.
	public void closeConnection() {
		try{ 
			if(statement!=null) statement.close(); 
		} catch(SQLException se2) { 
			se2.printStackTrace();
		} 
		try { 
			if(connection!=null) connection.close(); 
		} catch(SQLException se){ 
			se.printStackTrace(); 
		} 
	}

	/**
	 * Creates a new reviewer request in the database.
	 * 
	 * @param studentUsername The username of the student making the request
	 * @return true if the request was successfully created, false otherwise
	 */
	public boolean createReviewerRequest(String studentUsername) {
		String sql = "INSERT INTO reviewer_requests (student_username, status, request_date) VALUES (?, 'pending', CURRENT_TIMESTAMP)";
		try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
			pstmt.setString(1, studentUsername);
			return pstmt.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	/**
	 * Updates the status of a reviewer request and updates the user's role if approved.
	 * 
	 * @param requestId The ID of the request to update
	 * @param status The new status ("approved" or "rejected")
	 * @param instructorComment Any comments from the instructor
	 * @return true if the update was successful, false otherwise
	 */
	public boolean updateReviewerRequest(int requestId, String status, String instructorComment) {
		String getUsernameQuery = "SELECT student_username FROM reviewer_requests WHERE id = ?";
		String updateRequestQuery = "UPDATE reviewer_requests SET status = ?, instructor_comment = ? WHERE id = ?";
		String updateUserRoleQuery = "UPDATE cse360users SET role = 'reviewer' WHERE userName = ? AND role != 'reviewer'";
		String insertUserRoleQuery = "INSERT INTO user_roles (user_id, role_id) " +
								   "SELECT u.id, r.id FROM cse360users u, roles r " +
								   "WHERE u.userName = ? AND r.roleName = 'reviewer' " +
								   "AND NOT EXISTS (SELECT 1 FROM user_roles ur WHERE ur.user_id = u.id AND ur.role_id = r.id)";

		try {
			// First get the student username
			String studentUsername = null;
			try (PreparedStatement pstmt = connection.prepareStatement(getUsernameQuery)) {
				pstmt.setInt(1, requestId);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
					studentUsername = rs.getString("student_username");
				}
			}

			if (studentUsername == null) {
				return false;
			}

			// Update the request status
			try (PreparedStatement pstmt = connection.prepareStatement(updateRequestQuery)) {
				pstmt.setString(1, status);
				pstmt.setString(2, instructorComment);
				pstmt.setInt(3, requestId);
				pstmt.executeUpdate();
			}

			// If the request is approved, update the user's role
			if (status.equalsIgnoreCase("approved")) {
				// Update the primary role in cse360users
				try (PreparedStatement pstmt = connection.prepareStatement(updateUserRoleQuery)) {
					pstmt.setString(1, studentUsername);
					pstmt.executeUpdate();
				}

				// Add the reviewer role to user_roles if it doesn't exist
				try (PreparedStatement pstmt = connection.prepareStatement(insertUserRoleQuery)) {
					pstmt.setString(1, studentUsername);
					pstmt.executeUpdate();
				}
			}

			return true;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	/**
	 * Retrieves all reviewer requests from the database.
	 * 
	 * @return A list of ReviewerRequest objects
	 */
	public List<ReviewerRequest> getAllReviewerRequests() {
		List<ReviewerRequest> requests = new ArrayList<>();
		String sql = "SELECT * FROM reviewer_requests ORDER BY request_date DESC";
		try (Statement stmt = connection.createStatement();
			 ResultSet rs = stmt.executeQuery(sql)) {
			while (rs.next()) {
				requests.add(new ReviewerRequest(
					rs.getInt("id"),
					rs.getString("student_username"),
					rs.getString("status"),
					rs.getString("instructor_comment"),
					rs.getString("request_date")
				));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return requests;
	}

	/**
	 * Retrieves all pending reviewer requests from the database.
	 * 
	 * @return A list of pending ReviewerRequest objects
	 */
	public List<ReviewerRequest> getPendingReviewerRequests() {
		List<ReviewerRequest> requests = new ArrayList<>();
		String sql = "SELECT * FROM reviewer_requests WHERE status = 'pending' ORDER BY request_date DESC";
		try (Statement stmt = connection.createStatement();
			 ResultSet rs = stmt.executeQuery(sql)) {
			while (rs.next()) {
				requests.add(new ReviewerRequest(
					rs.getInt("id"),
					rs.getString("student_username"),
					rs.getString("status"),
					rs.getString("instructor_comment"),
					rs.getString("request_date")
				));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return requests;
	}

	/**
	 * Creates the reviewer_requests table if it doesn't exist.
	 */
	private void createReviewerRequestsTable() {
		createReviewerRequestsTableH2();
	}
	
	/**
	 * Creates the reviewer_requests table with H2-compatible syntax.
	 */
	private void createReviewerRequestsTableH2() {
		String sql = "CREATE TABLE IF NOT EXISTS reviewer_requests (" +
					"id INT AUTO_INCREMENT PRIMARY KEY," +
					"student_username VARCHAR(255) NOT NULL," +
					"status VARCHAR(50) NOT NULL," +
					"instructor_comment TEXT," +
					"request_date VARCHAR(50) NOT NULL," +
					"FOREIGN KEY (student_username) REFERENCES cse360users(userName))";
		try (Statement stmt = connection.createStatement()) {
			stmt.execute(sql);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * Retrieves all reviews submitted by a specific reviewer.
	 * 
	 * @param reviewer The username of the reviewer
	 * @return A list of Review objects
	 */
	public List<Review> getReviewsByReviewer(String reviewer) {
        List<Review> reviews = new ArrayList<>();
        String query = "SELECT id, text, feedback_count FROM reviews WHERE reviewer = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, reviewer);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                reviews.add(new Review(
                    rs.getInt("id"),
                    rs.getString("text"),
                    rs.getInt("feedback_count")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return reviews;
    }

	/**
	 * Sends a private message from one user to another.
	 * 
	 * @param senderUsername The username of the sender
	 * @param receiverUsername The username of the receiver
	 * @param messageText The content of the message
	 * @return true if the message was sent successfully, false otherwise
	 * @throws SQLException if a database access error occurs
	 */
	public boolean sendPrivateMessage(String senderUsername, String receiverUsername, String messageText) throws SQLException {
		String sql = "INSERT INTO private_messages (sender_id, receiver_id, message_text) " +
					"SELECT s.id, r.id, ? FROM cse360users s, cse360users r " +
					"WHERE s.userName = ? AND r.userName = ?";
		
		try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
			pstmt.setString(1, messageText);
			pstmt.setString(2, senderUsername);
			pstmt.setString(3, receiverUsername);
			return pstmt.executeUpdate() > 0;
		}
	}
	
	/**
	 * Retrieves all private messages for a user.
	 * 
	 * @param username The username to get messages for
	 * @return A list of message objects containing sender, receiver, message text, and timestamp
	 * @throws SQLException if a database access error occurs
	 */
	public List<Map<String, Object>> getPrivateMessages(String username) throws SQLException {
		List<Map<String, Object>> messages = new ArrayList<>();
		String sql = "SELECT pm.*, " +
					"s.userName as sender_name, r.userName as receiver_name " +
					"FROM private_messages pm " +
					"JOIN cse360users s ON pm.sender_id = s.id " +
					"JOIN cse360users r ON pm.receiver_id = r.id " +
					"WHERE s.userName = ? OR r.userName = ? " +
					"ORDER BY pm.timestamp DESC";
		
		try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
			pstmt.setString(1, username);
			pstmt.setString(2, username);
			ResultSet rs = pstmt.executeQuery();
			
			while (rs.next()) {
				Map<String, Object> message = new HashMap<>();
				message.put("id", rs.getInt("id"));
				message.put("sender", rs.getString("sender_name"));
				message.put("receiver", rs.getString("receiver_name"));
				message.put("message", rs.getString("message_text"));
				message.put("timestamp", rs.getTimestamp("timestamp"));
				message.put("is_read", rs.getBoolean("is_read"));
				messages.add(message);
			}
		}
		return messages;
	}
	
	/**
	 * Adds a staff comment for an instructor.
	 * 
	 * @param staffUsername The username of the staff member
	 * @param instructorUsername The username of the instructor
	 * @param commentText The content of the comment
	 * @return true if the comment was added successfully, false otherwise
	 * @throws SQLException if a database access error occurs
	 */
	public boolean addStaffComment(String staffUsername, String instructorUsername, String commentText) throws SQLException {
		String sql = "INSERT INTO staff_comments (staff_id, instructor_id, comment_text) " +
					"SELECT s.id, i.id, ? FROM cse360users s, cse360users i " +
					"WHERE s.userName = ? AND i.userName = ?";
		
		try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
			pstmt.setString(1, commentText);
			pstmt.setString(2, staffUsername);
			pstmt.setString(3, instructorUsername);
			return pstmt.executeUpdate() > 0;
		}
	}
	
	/**
	 * Retrieves all staff comments for an instructor.
	 * 
	 * @param instructorUsername The username of the instructor
	 * @return A list of comment objects containing staff member, comment text, and timestamp
	 * @throws SQLException if a database access error occurs
	 */
	public List<Map<String, Object>> getStaffComments(String instructorUsername) throws SQLException {
		List<Map<String, Object>> comments = new ArrayList<>();
		String sql = "SELECT sc.*, s.userName as staff_name " +
					"FROM staff_comments sc " +
					"JOIN cse360users s ON sc.staff_id = s.id " +
					"JOIN cse360users i ON sc.instructor_id = i.id " +
					"WHERE i.userName = ? " +
					"ORDER BY sc.timestamp DESC";
		
		try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
			pstmt.setString(1, instructorUsername);
			ResultSet rs = pstmt.executeQuery();
			
			while (rs.next()) {
				Map<String, Object> comment = new HashMap<>();
				comment.put("id", rs.getInt("id"));
				comment.put("staff", rs.getString("staff_name"));
				comment.put("comment", rs.getString("comment_text"));
				comment.put("timestamp", rs.getTimestamp("timestamp"));
				comment.put("is_read", rs.getBoolean("is_read"));
				comments.add(comment);
			}
		}
		return comments;
	}
	
	/**
	 * Marks a private message as read.
	 * 
	 * @param messageId The ID of the message to mark as read
	 * @return true if the message was marked as read successfully, false otherwise
	 * @throws SQLException if a database access error occurs
	 */
	public boolean markMessageAsRead(int messageId) throws SQLException {
		String sql = "UPDATE private_messages SET is_read = TRUE WHERE id = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
			pstmt.setInt(1, messageId);
			return pstmt.executeUpdate() > 0;
		}
	}
	
	/**
	 * Marks a staff comment as read.
	 * 
	 * @param commentId The ID of the comment to mark as read
	 * @return true if the comment was marked as read successfully, false otherwise
	 * @throws SQLException if a database access error occurs
	 */
	public boolean markCommentAsRead(int commentId) throws SQLException {
		String sql = "UPDATE staff_comments SET is_read = TRUE WHERE id = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
			pstmt.setInt(1, commentId);
			return pstmt.executeUpdate() > 0;
		}
	}

	/**
	 * Adds a question to the database.
	 * 
	 * @param question The question to add
	 * @return true if the question was added successfully, false otherwise
	 */
	public boolean addQuestion(Question question) {
		String sql = "INSERT INTO questions (id, text, author) VALUES (?, ?, ?)";
		try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
			pstmt.setInt(1, question.getId());
			pstmt.setString(2, question.getText());
			pstmt.setString(3, question.getAuthor());
			return pstmt.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	/**
	 * Retrieves all questions from the database.
	 * 
	 * @return A list of Question objects
	 */
	public List<Question> getQuestions() {
		List<Question> questions = new ArrayList<>();
		String sql = "SELECT * FROM questions ORDER BY id";
		try (Statement stmt = connection.createStatement();
			 ResultSet rs = stmt.executeQuery(sql)) {
			while (rs.next()) {
				questions.add(new Question(
					rs.getString("text"),
					rs.getString("author")
				));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return questions;
	}

	/**
	 * Adds an answer to the database.
	 * 
	 * @param answer The answer to add
	 * @return true if the answer was added successfully, false otherwise
	 */
	public boolean addAnswer(Answer answer) {
		String sql = "INSERT INTO answers (id, question_id, text, author) VALUES (?, ?, ?, ?)";
		try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
			pstmt.setInt(1, answer.getId());
			pstmt.setInt(2, answer.getQuestionId());
			pstmt.setString(3, answer.getText());
			pstmt.setString(4, answer.getAuthor());
			return pstmt.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}
	
	/**
	 * Saves reviewer experience information.
	 * 
	 * @param reviewerUsername The username of the reviewer
	 * @param experience The experience information to save
	 */
	public void saveReviewerExperience(String reviewerUsername, String experience) {
	    // You can expand later to store in DB if needed.
	    System.out.println("Experience for " + reviewerUsername + ": " + experience);
	}

	/**
	 * Retrieves feedback received by a reviewer.
	 * 
	 * @param reviewerUsername The username of the reviewer
	 * @return A list of feedback strings
	 */
	public List<String> getFeedbacksReceived(String reviewerUsername) {
	    return ReviewerFeedbackManager.getAllFeedbackForReviewer(reviewerUsername);
	}


	/**
	 * Retrieves all answers for a specific question.
	 * 
	 * @param questionId The ID of the question
	 * @return A list of Answer objects
	 */
	public List<Answer> getAnswersForQuestion(int questionId) {
		List<Answer> answers = new ArrayList<>();
		String sql = "SELECT * FROM answers WHERE question_id = ? ORDER BY id";
		try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
			pstmt.setInt(1, questionId);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				answers.add(new Answer(
					rs.getInt("id"),
					rs.getInt("question_id"),
					rs.getString("text"),
					rs.getString("author")
				));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return answers;
	}

	/**
	 * Represents a private message between users.
	 */
	public static class Message {
		private int id;
		private String sender;
		private String receiver;
		private String messageText;
		private java.sql.Timestamp timestamp;
		private boolean isRead;

		public Message(int id, String sender, String receiver, String messageText, java.sql.Timestamp timestamp, boolean isRead) {
			this.id = id;
			this.sender = sender;
			this.receiver = receiver;
			this.messageText = messageText;
			this.timestamp = timestamp;
			this.isRead = isRead;
		}

		public int getId() { return id; }
		public String getSender() { return sender; }
		public String getReceiver() { return receiver; }
		public String getMessageText() { return messageText; }
		public java.sql.Timestamp getTimestamp() { return timestamp; }
		public boolean isRead() { return isRead; }
	}

	/**
	 * Represents a staff comment for an instructor.
	 */
	public static class Comment {
		private int id;
		private String staff;
		private String comment;
		private java.sql.Timestamp timestamp;
		private boolean isRead;

		public Comment(int id, String staff, String comment, java.sql.Timestamp timestamp, boolean isRead) {
			this.id = id;
			this.staff = staff;
			this.comment = comment;
			this.timestamp = timestamp;
			this.isRead = isRead;
		}

		public int getId() { return id; }
		public String getStaff() { return staff; }
		public String getComment() { return comment; }
		public java.sql.Timestamp getTimestamp() { return timestamp; }
		public boolean isRead() { return isRead; }
	}

	/**
	 * Creates a new forum post.
	 * 
	 * @param authorUsername The username of the author
	 * @param title The title of the post
	 * @param content The content of the post
	 * @return true if the post was created successfully, false otherwise
	 * @throws SQLException if a database access error occurs
	 */
	public boolean createForumPost(String authorUsername, String title, String content) throws SQLException {
		if (title == null || title.trim().isEmpty() || content == null || content.trim().isEmpty()) {
			return false;
		}

		String insertPost = "INSERT INTO forum_posts (title, content, author) VALUES (?, ?, ?)";
		try (PreparedStatement pstmt = connection.prepareStatement(insertPost)) {
			pstmt.setString(1, title);
			pstmt.setString(2, content);
			pstmt.setString(3, authorUsername);
			return pstmt.executeUpdate() > 0;
		}
	}

	/**
	 * Retrieves all forum posts.
	 * 
	 * @return A list of forum post objects containing title, content, author, and timestamp
	 * @throws SQLException if a database access error occurs
	 */
	public List<Map<String, Object>> getForumPosts() throws SQLException {
		List<Map<String, Object>> posts = new ArrayList<>();
		String query = "SELECT * FROM forum_posts ORDER BY timestamp DESC";
		
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Map<String, Object> post = new HashMap<>();
				post.put("id", rs.getInt("id"));
				post.put("title", rs.getString("title"));
				post.put("content", rs.getString("content"));
				post.put("author", rs.getString("author"));
				post.put("timestamp", rs.getTimestamp("timestamp"));
				posts.add(post);
			}
		}
		return posts;
	}

	/**
	 * Creates a new admin request in the database.
	 * 
	 * @param instructorUsername The username of the instructor making the request
	 * @param description The description of the request
	 * @return true if the request was created successfully, false otherwise
	 * @throws SQLException if there is an error accessing the database
	 */
	public boolean createAdminRequest(String instructorUsername, String description) throws SQLException {
		String sql = "INSERT INTO admin_requests (instructor_username, description, status, created_at) VALUES (?, ?, 'OPEN', CURRENT_TIMESTAMP)";
		try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
			pstmt.setString(1, instructorUsername);
			pstmt.setString(2, description);
			return pstmt.executeUpdate() > 0;
		}
	}

	/**
	 * Updates the status of an admin request.
	 * 
	 * @param requestId The ID of the request to update
	 * @param status The new status (OPEN, CLOSED, REOPENED)
	 * @param adminUsername The username of the admin performing the action
	 * @param actionTaken Description of the action taken
	 * @return true if the request was updated successfully, false otherwise
	 * @throws SQLException if there is an error accessing the database
	 */
	public boolean updateAdminRequest(int requestId, String status, String adminUsername, String actionTaken) throws SQLException {
		String sql = "UPDATE admin_requests SET status = ?, admin_username = ?, action_taken = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
			pstmt.setString(1, status);
			pstmt.setString(2, adminUsername);
			pstmt.setString(3, actionTaken);
			pstmt.setInt(4, requestId);
			return pstmt.executeUpdate() > 0;
		}
	}

	/**
	 * Reopens a closed admin request.
	 * 
	 * @param requestId The ID of the request to reopen
	 * @param instructorUsername The username of the instructor reopening the request
	 * @param newDescription The updated description of the request
	 * @return true if the request was reopened successfully, false otherwise
	 * @throws SQLException if there is an error accessing the database
	 */
	public boolean reopenAdminRequest(int requestId, String instructorUsername, String newDescription) throws SQLException {
		String sql = "INSERT INTO admin_requests (instructor_username, description, status, original_request_id, created_at) " +
					 "VALUES (?, ?, 'REOPENED', ?, CURRENT_TIMESTAMP)";
		try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
			pstmt.setString(1, instructorUsername);
			pstmt.setString(2, newDescription);
			pstmt.setInt(3, requestId);
			return pstmt.executeUpdate() > 0;
		}
	}

	/**
	 * Gets admin requests based on user role.
	 * 
	 * @param username The username of the user
	 * @param role The role of the user (instructor, staff, admin)
	 * @return List of admin requests based on role permissions
	 * @throws SQLException if there is an error accessing the database
	 */
	public List<Map<String, Object>> getAdminRequests(String username, String role) throws SQLException {
		String sql;
		if (role.equals("admin")) {
			// Admins can see all requests
			sql = "SELECT ar.*, u.username as instructor_name " +
				  "FROM admin_requests ar " +
				  "JOIN cse360users u ON ar.instructor_username = u.username " +
				  "ORDER BY ar.created_at DESC";
		} else if (role.equals("instructor")) {
			// Instructors can see their own requests and all closed requests
			sql = "SELECT ar.*, u.username as instructor_name " +
				  "FROM admin_requests ar " +
				  "JOIN cse360users u ON ar.instructor_username = u.username " +
				  "WHERE ar.instructor_username = ? OR ar.status = 'CLOSED' " +
				  "ORDER BY ar.created_at DESC";
		} else if (role.equals("staff")) {
			// Staff can see all requests
			sql = "SELECT ar.*, u.username as instructor_name " +
				  "FROM admin_requests ar " +
				  "JOIN cse360users u ON ar.instructor_username = u.username " +
				  "ORDER BY ar.created_at DESC";
		} else {
			return new ArrayList<>();
		}
		
		try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
			if (role.equals("instructor")) {
				pstmt.setString(1, username);
			}
			ResultSet rs = pstmt.executeQuery();
			List<Map<String, Object>> requests = new ArrayList<>();
			while (rs.next()) {
				Map<String, Object> request = new HashMap<>();
				request.put("id", rs.getInt("id"));
				request.put("instructor_username", rs.getString("instructor_username"));
				request.put("description", rs.getString("description"));
				request.put("status", rs.getString("status"));
				request.put("created_at", rs.getTimestamp("created_at"));
				request.put("admin_username", rs.getString("admin_username"));
				request.put("action_taken", rs.getString("action_taken"));
				request.put("original_request_id", rs.getInt("original_request_id"));
				requests.add(request);
			}
			return requests;
		}
	}

	/**
	 * Gets all closed admin requests.
	 * This method is accessible to instructors, staff, and admins.
	 * 
	 * @return List of closed admin requests
	 * @throws SQLException if there is an error accessing the database
	 */
	public List<Map<String, Object>> getClosedAdminRequests() throws SQLException {
		String sql = "SELECT ar.*, u.username as instructor_name " +
					 "FROM admin_requests ar " +
					 "JOIN cse360users u ON ar.instructor_username = u.username " +
					 "WHERE ar.status = 'CLOSED' " +
					 "ORDER BY ar.created_at DESC";
		
		try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
			ResultSet rs = pstmt.executeQuery();
			List<Map<String, Object>> requests = new ArrayList<>();
			while (rs.next()) {
				Map<String, Object> request = new HashMap<>();
				request.put("id", rs.getInt("id"));
				request.put("instructor_username", rs.getString("instructor_username"));
				request.put("description", rs.getString("description"));
				request.put("status", rs.getString("status"));
				request.put("created_at", rs.getTimestamp("created_at"));
				request.put("admin_username", rs.getString("admin_username"));
				request.put("action_taken", rs.getString("action_taken"));
				requests.add(request);
			}
			return requests;
		}
	}

}
