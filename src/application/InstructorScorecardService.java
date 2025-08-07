package application;

import java.util.*;

/**
 * The InstructorScorecardService class manages the computation of reviewer scorecards
 * based on configurable parameters and metrics. It allows instructors to:
 * - Define and modify scoring parameters
 * - Compute reviewer scores based on their performance metrics
 */
public class InstructorScorecardService {
    private final List<ScorecardParameter> params;

    /**
     * Constructs a new InstructorScorecardService with default scoring parameters.
     * The default parameters include:
     * - A parameter for "alice" with weight 1.0 and range 0.0-5.0
     * - A parameter for "bob" with weight 1.0 and range 0.0-5.0
     */
    public InstructorScorecardService() {
        this.params = new ArrayList<>();
        // initialize defaults
        params.add(new ScorecardParameter("alice", 1.0, 0.0, 5.0));
        params.add(new ScorecardParameter("bob", 1.0, 0.0, 5.0));
        // add more defaults as needed
    }

    /**
     * Returns the current list of scoring parameters.
     * Note: Modifications to the returned list will affect the service's parameters.
     * 
     * @return The list of current scoring parameters
     */
    public List<ScorecardParameter> loadParameters() {
        return params;
    }

    /**
     * Updates the scoring parameters with a new set of values.
     * This completely replaces the existing parameters.
     * 
     * @param updated The new list of scoring parameters
     */
    public void saveParameters(List<ScorecardParameter> updated) {
        params.clear();
        params.addAll(updated);
    }

    /**
     * Computes a reviewer's total score based on their metrics and the current parameters.
     * The score is calculated by multiplying each parameter's value with the corresponding
     * metric value and summing the results.
     * 
     * @param metrics The reviewer's performance metrics
     * @return The computed total score
     */
    public double computeScore(InstructorReviewerMetrics metrics) {
        return params.stream()
            .mapToDouble(p -> p.getValue() * metrics.getMetric(p.getKey()))
            .sum();
    }
}