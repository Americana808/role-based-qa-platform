package application;

import java.util.List;

/**
 * The InstructorModerationStore interface defines the contract for storing and managing
 * content that requires moderation by instructors. It provides methods for:
 * - Retrieving content items of a specific type
 * - Flagging inappropriate content
 * - Adding instructor notes to content
 */
public interface InstructorModerationStore {
	/**
	 * Retrieves all content items of the specified type that require moderation.
	 * 
	 * @param type The type of content to retrieve (QUESTION, ANSWER, or FEEDBACK)
	 * @return A list of moderation items
	 */
	List<InstructorModerationItem> fetchAll(InstructorModerationItem.Type type);

	/**
	 * Flags a content item as inappropriate or requiring attention.
	 * 
	 * @param item The content item to flag
	 */
	void flagItem(InstructorModerationItem item);

	/**
	 * Adds an instructor's note to a content item.
	 * 
	 * @param item The content item to add the note to
	 * @param note The instructor's note
	 */
	void addNote(InstructorModerationItem item, String note);
}
