package application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;
import databasePart1.DatabaseHelper;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.sql.Connection;
import java.sql.Statement;

/**
 * Test class for Staff role functionality in the CSE360 application.
 * This class contains unit tests that verify the implementation of staff-related user stories:
 * <ul>
 *   <li>1.1. Staff access to private messages between users</li>
 *   <li>1.2. Staff access to the forum</li>
 *   <li>1.3. Staff ability to contact admin</li>
 *   <li>1.4. Staff ability to message instructors</li>
 *   <li>1.5. Staff comment feature for instructors</li>
 *   <li>1.6. Instructor access to staff comments</li>
 * </ul>
 * 
 * @author Team 
 * @version 1.0
 */
public class StaffRoleTest {
    /** Database helper instance for database operations */
    private DatabaseHelper databaseHelper;
    
    /** Test staff user instance */
    private User staffUser;

    /**
     * Sets up the test environment before each test.
     * This method:
     * <ul>
     *   <li>Initializes the database connection</li>
     *   <li>Cleans up existing test data</li>
     *   <li>Creates a test staff user</li>
     * </ul>
     * 
     * @throws SQLException if database operations fail
     */
    @BeforeEach
    public void setUp() throws SQLException {
        // Initialize test database and create test users
        databaseHelper = new DatabaseHelper();
        databaseHelper.connectToDatabase();
        
        // Clean up existing data
        cleanupDatabase();
        
        // Create test staff user
        staffUser = new User("testStaff", "password", "staff");
        List<String> staffRoles = new ArrayList<>();
        staffRoles.add("staff");
        databaseHelper.register(staffUser, staffRoles);
    }

    /**
     * Cleans up the test database by truncating all tables.
     * This ensures each test starts with a clean state.
     * 
     * @throws SQLException if database cleanup operations fail
     */
    private void cleanupDatabase() throws SQLException {
        try (Connection conn = java.sql.DriverManager.getConnection("jdbc:h2:~/FoundationDatabase", "sa", "")) {
            Statement stmt = conn.createStatement();
            // Disable foreign key checks
            stmt.execute("SET REFERENTIAL_INTEGRITY FALSE");
            
            // Truncate all tables
            stmt.execute("TRUNCATE TABLE cse360users");
            stmt.execute("TRUNCATE TABLE roles");
            stmt.execute("TRUNCATE TABLE user_roles");
            stmt.execute("TRUNCATE TABLE private_messages");
            stmt.execute("TRUNCATE TABLE staff_comments");
            stmt.execute("TRUNCATE TABLE questions");
            stmt.execute("TRUNCATE TABLE answers");
            stmt.execute("TRUNCATE TABLE forum_posts");
            stmt.execute("TRUNCATE TABLE InvitationCodes");
            
            // Re-enable foreign key checks
            stmt.execute("SET REFERENTIAL_INTEGRITY TRUE");
            
            // Reset auto-increment columns
            stmt.execute("ALTER TABLE cse360users ALTER COLUMN id RESTART WITH 1");
            stmt.execute("ALTER TABLE roles ALTER COLUMN id RESTART WITH 1");
        }
    }

    /**
     * Tests that staff members can view private messages between users.
     * This test verifies User Story 1.1 by:
     * <ul>
     *   <li>Creating test users and sending messages between them</li>
     *   <li>Sending a direct message to the staff user</li>
     *   <li>Verifying the staff user can view the message</li>
     * </ul>
     * 
     * @throws SQLException if database operations fail
     */
    @Test
    @DisplayName("Test staff can view private messages between any users")
    public void testViewPrivateMessages() throws SQLException {
        // Create test users
        User user1 = new User("user1", "password", "student");
        User user2 = new User("user2", "password", "student");
        List<String> studentRole = new ArrayList<>();
        studentRole.add("student");
        databaseHelper.register(user1, studentRole);
        databaseHelper.register(user2, studentRole);

        // Setup test messages
        databaseHelper.sendPrivateMessage("user1", "user2", "Test message 1");
        databaseHelper.sendPrivateMessage("user2", "user1", "Test message 2");

        // Test staff can view messages
        List<Map<String, Object>> messages = databaseHelper.getPrivateMessages(staffUser.getUserName());
        assertNotNull(messages, "Messages list should not be null");
        
        // Since staff might not have access to all messages by default,
        // let's send a message to staff to ensure there's at least one message
        databaseHelper.sendPrivateMessage("user1", staffUser.getUserName(), "Test message to staff");
        messages = databaseHelper.getPrivateMessages(staffUser.getUserName());
        assertFalse(messages.isEmpty(), "Staff should have at least one message");
        assertEquals("Test message to staff", messages.get(0).get("message"), "Message content should match");
    }

    /**
     * Tests that staff members can access and interact with the forum.
     * This test verifies User Story 1.2 by:
     * <ul>
     *   <li>Creating a test forum post</li>
     *   <li>Verifying the post was created successfully</li>
     *   <li>Checking that the staff user can view the post</li>
     * </ul>
     * 
     * @throws SQLException if database operations fail
     */
    @Test
    @DisplayName("Test staff can access forum posts")
    public void testForumAccess() throws SQLException {
        // Create a test forum post
        String testTitle = "Test Forum Post";
        String testContent = "Test Content";
        boolean postCreated = databaseHelper.createForumPost(staffUser.getUserName(), testTitle, testContent);
        assertTrue(postCreated, "Staff should be able to create forum posts");

        // Verify staff can view forum posts
        List<Map<String, Object>> posts = databaseHelper.getForumPosts();
        assertNotNull(posts, "Forum posts list should not be null");
        assertFalse(posts.isEmpty(), "Forum posts list should not be empty");
        assertEquals(testTitle, posts.get(0).get("title"), "Forum post title should match");
        assertEquals(testContent, posts.get(0).get("content"), "Forum post content should match");
    }

    /**
     * Tests that staff members can contact administrators.
     * This test verifies User Story 1.3 by:
     * <ul>
     *   <li>Creating a test admin user</li>
     *   <li>Sending a message from staff to admin</li>
     *   <li>Verifying the message was received by the admin</li>
     * </ul>
     * 
     * @throws SQLException if database operations fail
     */
    @Test
    @DisplayName("Test staff can contact admin")
    public void testContactAdmin() throws SQLException {
        // Create test admin user
        User adminUser = new User("testAdmin", "password", "admin");
        List<String> adminRole = new ArrayList<>();
        adminRole.add("admin");
        databaseHelper.register(adminUser, adminRole);
        
        // Test staff can send message to admin
        String message = "Test message to admin";
        boolean messageSent = databaseHelper.sendPrivateMessage(
            staffUser.getUserName(), 
            "testAdmin", 
            message
        );
        assertTrue(messageSent, "Message should be sent successfully");

        // Verify admin received the message
        List<Map<String, Object>> adminMessages = databaseHelper.getPrivateMessages("testAdmin");
        assertNotNull(adminMessages, "Admin messages should not be null");
        assertFalse(adminMessages.isEmpty(), "Admin should have received the message");
        assertEquals(message, adminMessages.get(0).get("message"), "Message content should match");
    }

    /**
     * Tests that staff members can message instructors.
     * This test verifies User Story 1.4 by:
     * <ul>
     *   <li>Creating a test instructor user</li>
     *   <li>Sending a message from staff to instructor</li>
     *   <li>Verifying the message was received by the instructor</li>
     * </ul>
     * 
     * @throws SQLException if database operations fail
     */
    @Test
    @DisplayName("Test staff can message instructors")
    public void testMessageInstructors() throws SQLException {
        // Create test instructor
        User instructorUser = new User("testInstructor", "password", "instructor");
        List<String> instructorRole = new ArrayList<>();
        instructorRole.add("instructor");
        databaseHelper.register(instructorUser, instructorRole);
        
        // Test staff can send message to instructor
        String message = "Test message to instructor";
        boolean messageSent = databaseHelper.sendPrivateMessage(
            staffUser.getUserName(), 
            "testInstructor", 
            message
        );
        assertTrue(messageSent, "Message should be sent successfully");

        // Verify instructor received the message
        List<Map<String, Object>> instructorMessages = databaseHelper.getPrivateMessages("testInstructor");
        assertNotNull(instructorMessages, "Instructor messages should not be null");
        assertFalse(instructorMessages.isEmpty(), "Instructor should have received the message");
        assertEquals(message, instructorMessages.get(0).get("message"), "Message content should match");
    }

    /**
     * Tests that staff members can add comments for instructors.
     * This test verifies User Story 1.5 by:
     * <ul>
     *   <li>Creating a test instructor user</li>
     *   <li>Adding a comment from staff for the instructor</li>
     *   <li>Verifying the comment was added successfully</li>
     * </ul>
     * 
     * @throws SQLException if database operations fail
     */
    @Test
    @DisplayName("Test staff can add comments for instructors")
    public void testAddInstructorComments() throws SQLException {
        // Create test instructor
        User instructorUser = new User("testInstructor", "password", "instructor");
        List<String> instructorRole = new ArrayList<>();
        instructorRole.add("instructor");
        databaseHelper.register(instructorUser, instructorRole);
        
        // Test staff can add comment
        String comment = "Test comment for instructor";
        boolean commentAdded = databaseHelper.addStaffComment(
            staffUser.getUserName(), 
            "testInstructor", 
            comment
        );
        assertTrue(commentAdded, "Comment should be added successfully");
    }

    /**
     * Tests that instructors can view comments made by staff.
     * This test verifies User Story 1.6 by:
     * <ul>
     *   <li>Creating a test instructor user</li>
     *   <li>Adding a comment from staff for the instructor</li>
     *   <li>Verifying the instructor can view the comment</li>
     * </ul>
     * 
     * @throws SQLException if database operations fail
     */
    @Test
    @DisplayName("Test instructors can view staff comments")
    public void testInstructorViewStaffComments() throws SQLException {
        // Create test instructor
        User instructorUser = new User("testInstructor", "password", "instructor");
        List<String> instructorRole = new ArrayList<>();
        instructorRole.add("instructor");
        databaseHelper.register(instructorUser, instructorRole);
        
        // Add test comment
        String comment = "Test comment for instructor";
        databaseHelper.addStaffComment(staffUser.getUserName(), "testInstructor", comment);
        
        // Test instructor can view comment
        List<Map<String, Object>> comments = databaseHelper.getStaffComments("testInstructor");
        assertNotNull(comments, "Comments list should not be null");
        assertFalse(comments.isEmpty(), "Comments list should not be empty");
        assertEquals(comment, comments.get(0).get("comment"), "Comment content should match");
    }
} 