package application;

/**
 * The ReviewerRequest class represents a request from a student to become a reviewer.
 * It contains information about the request, including the student who made the request,
 * the status of the request (pending, approved, or rejected), and any comments from the instructor.
 */
public class ReviewerRequest {
    private int id;
    private String studentUsername;
    private String status; // "pending", "approved", "rejected"
    private String instructorComment;
    private String requestDate;
    
    /**
     * Constructs a new reviewer request with the specified details.
     * 
     * @param id The unique identifier for the request
     * @param studentUsername The username of the student making the request
     * @param status The current status of the request ("pending", "approved", or "rejected")
     * @param instructorComment Any comments from the instructor regarding the request
     * @param requestDate The date and time when the request was made
     */
    public ReviewerRequest(int id, String studentUsername, String status, String instructorComment, String requestDate) {
        this.id = id;
        this.studentUsername = studentUsername;
        this.status = status;
        this.instructorComment = instructorComment;
        this.requestDate = requestDate;
    }
    
    /**
     * Gets the unique identifier of the request.
     * 
     * @return The request ID
     */
    public int getId() {
        return id;
    }
    
    /**
     * Sets the unique identifier of the request.
     * 
     * @param id The new request ID
     */
    public void setId(int id) {
        this.id = id;
    }
    
    /**
     * Gets the username of the student who made the request.
     * 
     * @return The student's username
     */
    public String getStudentUsername() {
        return studentUsername;
    }
    
    /**
     * Sets the username of the student who made the request.
     * 
     * @param studentUsername The new student username
     */
    public void setStudentUsername(String studentUsername) {
        this.studentUsername = studentUsername;
    }
    
    /**
     * Gets the current status of the request.
     * 
     * @return The request status ("pending", "approved", or "rejected")
     */
    public String getStatus() {
        return status;
    }
    
    /**
     * Sets the status of the request.
     * 
     * @param status The new status ("pending", "approved", or "rejected")
     */
    public void setStatus(String status) {
        this.status = status;
    }
    
    /**
     * Gets any comments from the instructor regarding the request.
     * 
     * @return The instructor's comments
     */
    public String getInstructorComment() {
        return instructorComment;
    }
    
    /**
     * Sets the instructor's comments for the request.
     * 
     * @param instructorComment The new instructor comments
     */
    public void setInstructorComment(String instructorComment) {
        this.instructorComment = instructorComment;
    }
    
    /**
     * Gets the date and time when the request was made.
     * 
     * @return The request date and time
     */
    public String getRequestDate() {
        return requestDate;
    }
    
    /**
     * Sets the date and time when the request was made.
     * 
     * @param requestDate The new request date and time
     */
    public void setRequestDate(String requestDate) {
        this.requestDate = requestDate;
    }
} 