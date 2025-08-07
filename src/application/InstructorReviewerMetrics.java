package application;

import java.util.Map;

/**
 * The InstructorReviewerMetrics class represents a collection of performance metrics
 * for a reviewer. These metrics are used to compute the reviewer's scorecard.
 */
public class InstructorReviewerMetrics {
    private final Map<String, Double> metrics;

    /**
     * Constructs a new InstructorReviewerMetrics object with the specified metrics.
     * 
     * @param metrics A map of metric names to their values
     */
    public InstructorReviewerMetrics(Map<String, Double> metrics) {
        this.metrics = metrics;
    }

    /**
     * Gets the value of a specific metric.
     * 
     * @param key The name of the metric to retrieve
     * @return The value of the metric, or 0.0 if the metric doesn't exist
     */
    public double getMetric(String key) {
        return metrics.getOrDefault(key, 0.0);
    }
}
