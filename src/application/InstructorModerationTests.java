package application;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * Test class for Instructor Moderation functionality.
 * This class tests both the data model (InstructorModerationItem) and the storage
 * implementation (InstructorInMemoryModerationStore).
 */
public class InstructorModerationTests {
	private InstructorInMemoryModerationStore store;

    /**
     * Sets up the test environment before each test.
     * Initializes a new in-memory moderation store with sample data.
     */
    @BeforeEach
    void setUp() {
        store = new InstructorInMemoryModerationStore();
    }

    /**
     * Tests the initial state and getter methods of InstructorModerationItem.
     * Verifies that:
     * - Type, ID, author, and text are correctly set
     * - New items start unflagged
     * - New items start with an empty instructor note
     */
    @Test
    void item_initialState_andGetters() {
        InstructorModerationItem item = new InstructorModerationItem(
            InstructorModerationItem.Type.ANSWER,
            42,
            "alice",
            "Sample answer text"
        );

        assertEquals(InstructorModerationItem.Type.ANSWER, item.getType());
        assertEquals(42, item.getid());
        assertEquals("alice", item.getAuthor());
        assertEquals("Sample answer text", item.getText());
        assertFalse(item.isFlagged(), "New items should start unflagged");
        assertEquals("", item.getInstructorNote(), "New items should start with empty note");
    }

    /**
     * Tests the setter methods of InstructorModerationItem.
     * Verifies that:
     * - Setting flagged status works correctly
     * - Setting instructor notes works correctly
     */
    @Test
    void item_setFlaggedAndNote_updatesState() {
        InstructorModerationItem item = new InstructorModerationItem(
            InstructorModerationItem.Type.FEEDBACK,
            7,
            "bob",
            "Needs more detail"
        );

        item.setFlagged(true);
        assertTrue(item.isFlagged(), "setFlagged(true) should mark the item flagged");

        item.setInstructorsNote("Coach this further");
        assertEquals("Coach this further", item.getInstructorNote(),
                     "After setInstructorsNote, getInstructorNote should return it");
    }

    /**
     * Tests that the store correctly filters questions.
     * Verifies that:
     * - Questions are seeded in the store
     * - All returned items are of type QUESTION
     */
    @Test
    void store_fetchAll_questionsOnly() {
        List<InstructorModerationItem> qs = store.fetchAll(InstructorModerationItem.Type.QUESTION);
        assertFalse(qs.isEmpty(), "Questions should be seeded");
        qs.forEach(q -> assertEquals(InstructorModerationItem.Type.QUESTION, q.getType()));
    }

    /**
     * Tests that the store contains both answers and feedback.
     * Verifies that:
     * - Answers are seeded in the store
     * - Feedback is seeded in the store
     */
    @Test
    void store_fetchAll_containsAnswersAndFeedback() {
        List<InstructorModerationItem> answers = store.fetchAll(InstructorModerationItem.Type.ANSWER);
        List<InstructorModerationItem> feedback = store.fetchAll(InstructorModerationItem.Type.FEEDBACK);

        assertFalse(answers.isEmpty(), "Answers should be seeded");
        assertFalse(feedback.isEmpty(), "Feedback should be seeded");
    }

    /**
     * Tests that the store correctly flags items.
     * Verifies that:
     * - Items start unflagged
     * - After flagging, items are marked as flagged
     */
    @Test
    void store_flagItem_marksItemFlagged() {
        InstructorModerationItem item = store.fetchAll(InstructorModerationItem.Type.QUESTION).get(0);
        assertFalse(item.isFlagged(), "Precondition: item not flagged");
        store.flagItem(item);
        assertTrue(item.isFlagged(), "After flagItem, item should be flagged");
    }

    /**
     * Tests that the store correctly adds instructor notes.
     * Verifies that:
     * - Items start with no note
     * - After adding a note, the note is correctly stored
     */
    @Test
    void store_addNote_attachesNote() {
        InstructorModerationItem item = store.fetchAll(InstructorModerationItem.Type.QUESTION).get(0);
        assertEquals("", item.getInstructorNote(), "Precondition: no note");
        store.addNote(item, "Check completeness");
        assertEquals("Check completeness", item.getInstructorNote(),
                     "After addNote, getInstructorNote returns the note");
    }
}
