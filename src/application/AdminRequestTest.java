package application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;
import databasePart1.DatabaseHelper;
import java.sql.SQLException;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

/**
 * Test class for Admin Request functionality.
 * This class tests the implementation of the admin request user story:
 * <ul>
 *   <li>Instructors can create admin requests</li>
 *   <li>Admins can process requests</li>
 *   <li>Staff can view requests</li>
 *   <li>Instructors can reopen closed requests</li>
 *   <li>All roles can view closed requests</li>
 * </ul>
 */
public class AdminRequestTest {
    private DatabaseHelper databaseHelper;
    private User instructorUser;
    private User adminUser;
    private User staffUser;

    /**
     * Sets up the test environment before each test.
     * This method:
     * <ul>
     *   <li>Initializes the database connection</li>
     *   <li>Creates test users (instructor, admin, staff)</li>
     *   <li>Cleans up existing test data</li>
     * </ul>
     * 
     * @throws SQLException if database operations fail
     */
    @BeforeEach
    public void setUp() throws SQLException {
        databaseHelper = new DatabaseHelper();
        databaseHelper.connectToDatabase();
        
        // Clean up existing data
        cleanupDatabase();
        
        // Create test users
        instructorUser = new User("testInstructor", "password", "instructor");
        adminUser = new User("testAdmin", "password", "admin");
        staffUser = new User("testStaff", "password", "staff");
        
        List<String> instructorRole = new ArrayList<>();
        instructorRole.add("instructor");
        databaseHelper.register(instructorUser, instructorRole);
        
        List<String> adminRole = new ArrayList<>();
        adminRole.add("admin");
        databaseHelper.register(adminUser, adminRole);
        
        List<String> staffRole = new ArrayList<>();
        staffRole.add("staff");
        databaseHelper.register(staffUser, staffRole);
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
            stmt.execute("TRUNCATE TABLE admin_requests");
            stmt.execute("TRUNCATE TABLE cse360users");
            stmt.execute("TRUNCATE TABLE roles");
            stmt.execute("TRUNCATE TABLE user_roles");
            
            // Re-enable foreign key checks
            stmt.execute("SET REFERENTIAL_INTEGRITY TRUE");
            
            // Reset auto-increment columns
            stmt.execute("ALTER TABLE admin_requests ALTER COLUMN id RESTART WITH 1");
            stmt.execute("ALTER TABLE cse360users ALTER COLUMN id RESTART WITH 1");
        }
    }

    /**
     * Tests that instructors can create admin requests.
     * This test verifies that:
     * <ul>
     *   <li>An instructor can create a new request</li>
     *   <li>The request is stored in the database</li>
     *   <li>The request has the correct status and creator</li>
     * </ul>
     * 
     * @throws SQLException if database operations fail
     */
    @Test
    @DisplayName("Test instructor can create admin request")
    public void testCreateAdminRequest() throws SQLException {
        String description = "Test admin request";
        assertTrue(databaseHelper.createAdminRequest(instructorUser.getUserName(), description));
        
        List<Map<String, Object>> requests = databaseHelper.getAdminRequests(instructorUser.getUserName(), "instructor");
        assertFalse(requests.isEmpty());
        assertEquals(description, requests.get(0).get("description"));
        assertEquals("OPEN", requests.get(0).get("status"));
        assertEquals(instructorUser.getUserName(), requests.get(0).get("instructor_username"));
    }

    /**
     * Tests that admins can process requests.
     * This test verifies that:
     * <ul>
     *   <li>An admin can update a request's status</li>
     *   <li>The admin's username is recorded</li>
     *   <li>The action taken is stored</li>
     * </ul>
     * 
     * @throws SQLException if database operations fail
     */
    @Test
    @DisplayName("Test admin can process request")
    public void testProcessAdminRequest() throws SQLException {
        // Create a test request
        databaseHelper.createAdminRequest(instructorUser.getUserName(), "Test request");
        
        // Get the request ID
        List<Map<String, Object>> requests = databaseHelper.getAdminRequests(instructorUser.getUserName(), "instructor");
        int requestId = (Integer) requests.get(0).get("id");
        
        // Process the request
        String actionTaken = "Request processed";
        assertTrue(databaseHelper.updateAdminRequest(requestId, "CLOSED", adminUser.getUserName(), actionTaken));
        
        // Verify the request is closed
        List<Map<String, Object>> closedRequests = databaseHelper.getClosedAdminRequests();
        assertFalse(closedRequests.isEmpty());
        assertEquals("CLOSED", closedRequests.get(0).get("status"));
        assertEquals(adminUser.getUserName(), closedRequests.get(0).get("admin_username"));
        assertEquals(actionTaken, closedRequests.get(0).get("action_taken"));
    }

    /**
     * Tests that instructors can reopen closed requests.
     * This test verifies that:
     * <ul>
     *   <li>An instructor can reopen a closed request</li>
     *   <li>The new request is linked to the original</li>
     *   <li>The new request has the correct status</li>
     * </ul>
     * 
     * @throws SQLException if database operations fail
     */
    @Test
    @DisplayName("Test instructor can reopen request")
    public void testReopenAdminRequest() throws SQLException {
        // Create and close a test request
        databaseHelper.createAdminRequest(instructorUser.getUserName(), "Test request");
        List<Map<String, Object>> requests = databaseHelper.getAdminRequests(instructorUser.getUserName(), "instructor");
        int requestId = (Integer) requests.get(0).get("id");
        databaseHelper.updateAdminRequest(requestId, "CLOSED", adminUser.getUserName(), "Processed");
        
        // Reopen the request
        String newDescription = "Updated request description";
        assertTrue(databaseHelper.reopenAdminRequest(requestId, instructorUser.getUserName(), newDescription));
        
        // Verify the reopened request
        List<Map<String, Object>> reopenedRequests = databaseHelper.getAdminRequests(instructorUser.getUserName(), "instructor");
        assertFalse(reopenedRequests.isEmpty());
        assertEquals("REOPENED", reopenedRequests.get(0).get("status"));
        assertEquals(newDescription, reopenedRequests.get(0).get("description"));
        assertEquals(requestId, reopenedRequests.get(0).get("original_request_id"));
    }

    /**
     * Tests that staff can view all requests.
     * This test verifies that:
     * <ul>
     *   <li>Staff can see open requests</li>
     *   <li>Staff can see closed requests</li>
     *   <li>Staff can see reopened requests</li>
     * </ul>
     * 
     * @throws SQLException if database operations fail
     */
    @Test
    @DisplayName("Test staff can view all requests")
    public void testStaffViewRequests() throws SQLException {
        // Create some test requests
        databaseHelper.createAdminRequest(instructorUser.getUserName(), "Open request");
        databaseHelper.createAdminRequest(instructorUser.getUserName(), "Another request");
        
        // Close one request
        List<Map<String, Object>> requests = databaseHelper.getAdminRequests(instructorUser.getUserName(), "instructor");
        int requestId = (Integer) requests.get(0).get("id");
        databaseHelper.updateAdminRequest(requestId, "CLOSED", adminUser.getUserName(), "Processed");
        
        // Verify staff can see all requests
        List<Map<String, Object>> staffRequests = databaseHelper.getAdminRequests(staffUser.getUserName(), "staff");
        assertFalse(staffRequests.isEmpty());
        
        List<Map<String, Object>> closedRequests = databaseHelper.getClosedAdminRequests();
        assertFalse(closedRequests.isEmpty());
    }
} 