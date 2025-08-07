package application;

import java.util.*;

/**
 * The ReviewerFeedbackManager class manages feedback provided by students to reviewers.
 * It maintains a mapping of reviewer usernames to their received feedback and provides
 * methods for adding and retrieving feedback.
 */
public class ReviewerFeedbackManager {
    private static final Map<String, List<String>> feedbackMap = new HashMap<>();

    /**
     * Records feedback from a student to a reviewer.
     * The feedback is stored with the format "student: feedback".
     * 
     * @param student The username of the student providing feedback
     * @param reviewer The username of the reviewer receiving feedback
     * @param feedback The feedback text provided by the student
     */
    public static void leaveFeedback(String student, String reviewer, String feedback) {
        String key = reviewer;
        feedbackMap.putIfAbsent(key, new ArrayList<>());
        feedbackMap.get(key).add(student + ": " + feedback);
    }

    /**
     * Retrieves all feedback provided by a specific student to a specific reviewer.
     * 
     * @param student The username of the student
     * @param reviewer The username of the reviewer
     * @return A list of feedback strings, or a list containing "No feedback provided" if none exists
     */
    public static List<String> getFeedbacksFromStudentToReviewer(String student, String reviewer) {
        String key = reviewer;
        return feedbackMap.getOrDefault(key, Collections.singletonList("No feedback provided."));
    }

    /**
     * Retrieves all feedback received by a specific reviewer from all students.
     * 
     * @param reviewer The username of the reviewer
     * @return A list of all feedback strings, or a list containing "No feedback yet" if none exists
     */
    public static List<String> getAllFeedbackForReviewer(String reviewer) {
        return feedbackMap.getOrDefault(reviewer, Collections.singletonList("No feedback yet."));
    }
}
