package application;

/**
 * The TrustedReviewer class represents a reviewer who has been identified as trustworthy
 * based on their performance and feedback. It includes a weight value that indicates
 * the reviewer's reliability score.
 */
public class TrustedReviewer {
    private String reviewerUsername;
    private int weight;

    /**
     * Constructs a new TrustedReviewer object with the specified username and weight.
     * 
     * @param reviewerUsername The username of the trusted reviewer
     * @param weight The reliability weight/score of the reviewer (higher values indicate greater trust)
     */
    public TrustedReviewer(String reviewerUsername, int weight) {
        this.reviewerUsername = reviewerUsername;
        this.weight = weight;
    }

    /**
     * Gets the username of the trusted reviewer.
     * 
     * @return The reviewer's username
     */
    public String getReviewerUsername() {
        return reviewerUsername;
    }

    /**
     * Gets the reliability weight/score of the reviewer.
     * 
     * @return The reviewer's weight value
     */
    public int getWeight() {
        return weight;
    }

    /**
     * Sets the reliability weight/score of the reviewer.
     * 
     * @param weight The new weight value
     */
    public void setWeight(int weight) {
        this.weight = weight;
    }

    /**
     * Returns a string representation of the trusted reviewer.
     * Format: "{username} (Weight: {weight})"
     * 
     * @return A string representation of the trusted reviewer
     */
    @Override
    public String toString() {
        return reviewerUsername + " (Weight: " + weight + ")";
    }
}
