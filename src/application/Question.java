package application;

/**
 * The Question class represents a question entity in the system.
 * It contains the question's details such as ID, text, and author.
 */
public class Question {
    private static int idCounter = 1;
    private int id;
    private String text;
    private String Author;

    /**
     * Constructs a new Question object with the specified text and author.
     * The ID is automatically generated using a static counter.
     * 
     * @param text The text content of the question
     * @param author The username of the author who posted the question
     */
    public Question(String text, String author) {
        this.id = idCounter++;
        this.text = text;
        this.Author = author;
    }

    /**
     * Gets the text content of the question.
     * 
     * @return The question text
     */
    public String getText() {
        return text;
    }

    /**
     * Gets the text content of the question.
     * This is an alias for getText() for backward compatibility.
     * 
     * @return The question text
     */
    public String getQuestionText() {
        return text;
    }

    /**
     * Gets the author of the question.
     * 
     * @return The username of the author
     */
    public String getAuthor() {
        return Author;
    }

    /**
     * Gets the unique identifier of the question.
     * 
     * @return The question ID
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the text content of the question.
     * 
     * @param text The new text content
     */
    public void setText(String text) {
        this.text = text;
    }

    /**
     * Returns a string representation of the question.
     * Format: "Q{id} {text} (Posted by {author})"
     * 
     * @return A string representation of the question
     */
    @Override
    public String toString() {
        return "Q" + id + " " + text + " (Posted by " + Author + ")";
    }
}
