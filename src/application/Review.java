package application;

/**
 * The Review class represents a review of an answer in the system.
 * It contains the review's details such as ID, text, and feedback count.
 */
public class Review {
    private int id;
    private String text;
    private int feedbackCount;

    /**
     * Constructs a new Review object with the specified details.
     * 
     * @param id The unique identifier of the review
     * @param text The text content of the review
     * @param feedbackCount The initial count of feedback (upvotes/downvotes)
     */
    public Review(int id, String text, int feedbackCount) {
        this.id = id;
        this.text = text;
        this.feedbackCount = feedbackCount;
    }

    /**
     * Gets the unique identifier of the review.
     * 
     * @return The review ID
     */
    public int getId() {
        return id;
    }
    
    /**
     * Gets the text content of the review.
     * 
     * @return The review text
     */
    public String getText() {
        return text;
    }
    
    /**
     * Gets the current feedback count (similar to Reddit's upvote/downvote system).
     * 
     * @return The number of feedback points
     */
    public int getFeedbackCount() {
        return feedbackCount;
    }
    
    /**
     * Adds a positive feedback point to the review.
     */
    public void addFeedback() {
        feedbackCount++;
    }
    
    /**
     * Removes a feedback point from the review.
     * Note: The count can go below zero.
     */
    public void removeFeedback() {
        feedbackCount--; // Optionally, add a check so it doesn't drop below zero.
    }
}
