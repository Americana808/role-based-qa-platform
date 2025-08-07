package application;

import java.util.ArrayList;
import java.util.List;

/**
 * The Answer class represents an answer to a question in the system.
 * It contains the answer's details such as ID, question ID, text, author, and reviews.
 */
public class Answer {
    private int id;
    private int questionId;
    private String text;
    private String author;
    private boolean isAccepted;
    private List<Review> reviews;

    /**
     * Constructs a new Answer object with the specified details.
     * 
     * @param id The unique identifier of the answer
     * @param questionId The ID of the question this answer belongs to
     * @param text The text content of the answer
     * @param author The username of the author who posted the answer
     */
    public Answer(int id, int questionId, String text, String author) {
        this.id = id;
        this.questionId = questionId;
        this.text = text;
        this.author = author;
        this.isAccepted = false;
        this.reviews = new ArrayList<>();
    }
    
    /**
     * Sets the text content of the answer.
     * 
     * @param text The new text content
     */
    public void setText(String text) { this.text = text; }

    /**
     * Sets whether the answer has been accepted.
     * 
     * @param isAccepted true if the answer is accepted, false otherwise
     */
    public void setAccepted(boolean isAccepted) {this.isAccepted = isAccepted;}

    /**
     * Gets the unique identifier of the answer.
     * 
     * @return The answer ID
     */
    public int getId() { 
        return id; 
    }

    /**
     * Gets the ID of the question this answer belongs to.
     * 
     * @return The question ID
     */
    public int getQuestionId() { 
        return questionId; 
    }

    /**
     * Gets the text content of the answer.
     * 
     * @return The answer text
     */
    public String getText() { 
        return text; 
    }

    /**
     * Gets the author of the answer.
     * 
     * @return The username of the author
     */
    public String getAuthor() { 
        return author; 
    }

    /**
     * Checks if the answer has been accepted.
     * 
     * @return true if the answer is accepted, false otherwise
     */
    public boolean isAccepted() { 
        return isAccepted; 
    }

    /**
     * Gets the list of reviews for this answer.
     * 
     * @return The list of Review objects
     */
    public List<Review> getReviews() { 
        return reviews; 
    }

    /**
     * Adds a review to this answer.
     * 
     * @param review The Review object to add
     */
    public void addReview(Review review) {
        reviews.add(review);
    }
    
    /**
     * Returns a string representation of the answer.
     * Format: "A{id} {text} (Posted by {author})"
     * 
     * @return A string representation of the answer
     */
    @Override
    public String toString() {
        return "A" + id + " " + text + " (Posted by " + author + ")";
    }
}
