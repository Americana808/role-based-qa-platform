package application;

/**
 * The InstructorModerationItem class represents an item that requires moderation by instructors.
 * It can be a question, answer, or feedback that needs to be reviewed for appropriateness
 * and quality.
 */
public class InstructorModerationItem {
	/**
	 * The type of content that requires moderation.
	 */
	public enum Type { QUESTION, ANSWER, FEEDBACK }
	
	private final Type type;
	private final int id;
	private final String author;
	private final String text;
	private boolean flagged = false;
	private String instructorsNote = "";
	
	/**
	 * Constructs a new InstructorModerationItem with the specified details.
	 * 
	 * @param type The type of content (QUESTION, ANSWER, or FEEDBACK)
	 * @param id The unique identifier of the content
	 * @param author The username of the content author
	 * @param text The text content that needs moderation
	 */
	public InstructorModerationItem(Type type, int id, String author, String text) {
		this.type = type;
		this.id = id;
		this.author = author;
		this.text = text;
	}
	
	/**
	 * Gets the type of content requiring moderation.
	 * 
	 * @return The content type (QUESTION, ANSWER, or FEEDBACK)
	 */
	public Type getType()					{ return type; }

	/**
	 * Gets the unique identifier of the content.
	 * 
	 * @return The content ID
	 */
	public int getid() 						{ return id; }

	/**
	 * Gets the username of the content author.
	 * 
	 * @return The author's username
	 */
	public String getAuthor() 				{ return author; }

	/**
	 * Gets the text content that needs moderation.
	 * 
	 * @return The content text
	 */
	public String getText() 				{ return text; }

	/**
	 * Checks if the content has been flagged as inappropriate.
	 * 
	 * @return true if the content is flagged, false otherwise
	 */
	public boolean isFlagged() 				{ return flagged; }

	/**
	 * Gets any notes added by instructors regarding the content.
	 * 
	 * @return The instructor's notes
	 */
	public String getInstructorNote() 		{ return instructorsNote; }
	
	/**
	 * Sets whether the content has been flagged as inappropriate.
	 * 
	 * @param f true to flag the content, false to unflag it
	 */
	public void setFlagged(boolean f) 			{ flagged = f; }

	/**
	 * Sets the instructor's notes for the content.
	 * 
	 * @param n The new instructor notes
	 */
	public void setInstructorsNote(String n) 	{ instructorsNote = n; }
}
