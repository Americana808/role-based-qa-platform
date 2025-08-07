package application;

import application.InstructorModerationItem.Type;
import java.util.*;
import java.util.stream.*;

/**
 * The InstructorInMemoryModerationStore class provides an in-memory implementation
 * of the InstructorModerationStore interface. It stores moderation items in a list
 * and provides methods for filtering, flagging, and adding notes to items.
 */
public class InstructorInMemoryModerationStore implements InstructorModerationStore {
	private final List<InstructorModerationItem> items = new ArrayList<>();
	
	/**
	 * Constructs a new InstructorInMemoryModerationStore with some sample data.
	 * The sample data includes:
	 * - A question about polymorphism
	 * - An answer about polymorphism
	 * - A feedback comment
	 */
	public InstructorInMemoryModerationStore() {
		items.add(new InstructorModerationItem(Type.QUESTION, 1, "alice", "What is polymorphism?"));
		items.add(new InstructorModerationItem(Type.ANSWER, 2, "Bob", "It means that.."));
		items.add(new InstructorModerationItem(Type.FEEDBACK, 3, "John", "You're answer could use more detail."));
	}
	
	/**
	 * Retrieves all content items of the specified type from the in-memory store.
	 * 
	 * @param type The type of content to retrieve (QUESTION, ANSWER, or FEEDBACK)
	 * @return A list of moderation items of the specified type
	 */
	@Override
	public List<InstructorModerationItem> fetchAll(InstructorModerationItem.Type type) {
		return items.stream()
				.filter(i -> i.getType() == type)
				.collect(Collectors.toList());
	}
	
	/**
	 * Flags a content item as inappropriate or requiring attention.
	 * 
	 * @param item The content item to flag
	 */
	@Override
	public void flagItem(InstructorModerationItem item) {
		item.setFlagged(true);
	}
	
	/**
	 * Adds an instructor's note to a content item.
	 * 
	 * @param item The content item to add the note to
	 * @param note The instructor's note
	 */
	@Override
	public void addNote(InstructorModerationItem item, String note) {
		item.setInstructorsNote(note);
	}
}
