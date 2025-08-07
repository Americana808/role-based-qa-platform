package application;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import databasePart1.DatabaseHelper;

import java.util.List;

/**
 * A test suite for the ForumPage class that verifies core forum functionality.
 * This test class implements automated tests for question submission, modification,
 * deletion, answer acceptance, and search functionality.
 *
 * <p>The test suite follows JUnit 5 conventions and provides comprehensive
 * verification of the forum's core features. Each test method is designed to
 * be independent and follows the Arrange-Act-Assert pattern.</p>
 *
 * <p>Example usage:
 * <pre>
 * HW3Test testSuite = new HW3Test();
 * testSuite.setUp();
 * testSuite.testSubmitQuestion();
 * </pre>
 * </p>
 *
 * @author Your Name
 * @version 1.0
 */
public class HW3Test {
    private ForumPage forumPage;
    private User testUser;
    private DatabaseHelper databaseHelper;

    /**
     * Sets up the test environment before each test method.
     * This method initializes the database helper, creates a test user,
     * and instantiates a new ForumPage instance for testing.
     *
     * <p>This setup ensures that each test method starts with a clean,
     * isolated environment, preventing test interference.</p>
     */
    @BeforeEach
    public void setUp() {
        databaseHelper = new DatabaseHelper();
        testUser = new User("TestUser", "password", "student");
        forumPage = new ForumPage(testUser, databaseHelper);
    }

    /**
     * Tests the question submission functionality of the forum.
     * This test verifies that:
     * <ul>
     *   <li>Questions can be successfully added to the forum</li>
     *   <li>Added questions appear in the question list</li>
     *   <li>Question properties (text and author) are correctly stored</li>
     * </ul>
     *
     * <p>The test follows these steps:
     * <ol>
     *   <li>Creates a new question with test data</li>
     *   <li>Adds the question to the forum</li>
     *   <li>Verifies the question's presence and properties</li>
     * </ol>
     * </p>
     */
    @Test
    public void testSubmitQuestion() {
        // Create a test question
        String questionText = "Test Question";
        Question newQuestion = new Question(questionText, testUser.getUserName());
        
        // Add the question to the forum
        forumPage.getQuestionList().addQuestion(newQuestion);
        
        // Verify the question was added successfully
        assertTrue(forumPage.getQuestionList().getQuestions().contains(newQuestion));
        assertEquals(questionText, newQuestion.getText());
        assertEquals(testUser.getUserName(), newQuestion.getAuthor());
    }

    /**
     * Tests the question update functionality of the forum.
     * This test verifies that:
     * <ul>
     *   <li>Existing questions can be modified</li>
     *   <li>Question text is correctly updated</li>
     *   <li>Original text is replaced with new text</li>
     * </ul>
     *
     * <p>The test follows these steps:
     * <ol>
     *   <li>Creates and adds a question with original text</li>
     *   <li>Updates the question text</li>
     *   <li>Verifies the text was updated correctly</li>
     * </ol>
     * </p>
     */
    @Test
    public void testUpdateQuestion() {
        // Create and add a test question
        String originalText = "Original Question";
        Question question = new Question(originalText, testUser.getUserName());
        forumPage.getQuestionList().addQuestion(question);
        
        // Update the question
        String updatedText = "Updated Question";
        question.setText(updatedText);
        
        // Verify the question was updated successfully
        assertEquals(updatedText, question.getText());
        assertNotEquals(originalText, question.getText());
    }

    /**
     * Tests the question deletion functionality of the forum.
     * This test verifies that:
     * <ul>
     *   <li>Questions can be successfully removed from the forum</li>
     *   <li>Deleted questions are no longer present in the question list</li>
     *   <li>The deletion operation is complete and accurate</li>
     * </ul>
     *
     * <p>The test follows these steps:
     * <ol>
     *   <li>Creates and adds a test question</li>
     *   <li>Verifies the question exists before deletion</li>
     *   <li>Deletes the question</li>
     *   <li>Verifies the question is no longer present</li>
     * </ol>
     * </p>
     */
    @Test
    public void testDeleteQuestion() {
        // Create and add a test question
        Question question = new Question("Test Question", testUser.getUserName());
        forumPage.getQuestionList().addQuestion(question);
        
        // Verify question exists before deletion
        assertTrue(forumPage.getQuestionList().getQuestions().contains(question));
        
        // Delete the question
        forumPage.getQuestionList().deleteQuestion(question);
        
        // Verify question was deleted successfully
        assertFalse(forumPage.getQuestionList().getQuestions().contains(question));
    }

    /**
     * Tests the answer acceptance functionality of the forum.
     * This test verifies that:
     * <ul>
     *   <li>Answers can be marked as accepted</li>
     *   <li>Only one answer per question can be accepted at a time</li>
     *   <li>Accepting a new answer automatically unaccepts previously accepted answers</li>
     * </ul>
     *
     * <p>The test follows these steps:
     * <ol>
     *   <li>Creates a question with multiple answers</li>
     *   <li>Accepts the first answer and verifies its state</li>
     *   <li>Accepts the second answer and verifies both answers' states</li>
     * </ol>
     * </p>
     */
    @Test
    public void testAcceptAnswer() {
        // Create a test question
        Question question = new Question("Test Question", testUser.getUserName());
        forumPage.getQuestionList().addQuestion(question);
        
        // Create multiple answers for the question
        Answer answer1 = new Answer(1, question.getId(), "First Answer", "User1");
        Answer answer2 = new Answer(2, question.getId(), "Second Answer", "User2");
        forumPage.getAnswerList().addAnswer(answer1);
        forumPage.getAnswerList().addAnswer(answer2);
        
        // Accept first answer
        answer1.setAccepted(true);
        assertTrue(answer1.isAccepted());
        assertFalse(answer2.isAccepted());
        
        // Accept second answer (should unaccept first answer)
        answer2.setAccepted(true);
        assertTrue(answer2.isAccepted());
        assertFalse(answer1.isAccepted());
    }

    /**
     * Tests the search functionality of the forum.
     * This test verifies that:
     * <ul>
     *   <li>The search function correctly filters questions based on keywords</li>
     *   <li>Only relevant questions appear in search results</li>
     *   <li>Search results are accurate and complete</li>
     * </ul>
     *
     * <p>The test follows these steps:
     * <ol>
     *   <li>Creates multiple questions with different content</li>
     *   <li>Performs a search with a specific keyword</li>
     *   <li>Verifies that only matching questions appear in results</li>
     * </ol>
     * </p>
     */
    @Test
    public void testSearchFunctionality() {
        // Add multiple questions with different content
        Question question1 = new Question("Java Programming Help", testUser.getUserName());
        Question question2 = new Question("Database Design Tips", testUser.getUserName());
        Question question3 = new Question("Web Development Guide", testUser.getUserName());
        
        forumPage.getQuestionList().addQuestion(question1);
        forumPage.getQuestionList().addQuestion(question2);
        forumPage.getQuestionList().addQuestion(question3);
        
        // Test search with different keywords
        String searchTerm = "Java";
        List<Question> searchResults = forumPage.getQuestionList().getQuestionsByTag(searchTerm);
        
        // Verify search results
        assertTrue(searchResults.contains(question1));
        assertFalse(searchResults.contains(question2));
        assertFalse(searchResults.contains(question3));
    }
}
