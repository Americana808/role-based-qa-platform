package application;

/**
 * The ScorecardParameter class represents a parameter used in computing reviewer scorecards.
 * Each parameter has a key, a value, and a valid range (minimum and maximum values).
 */
public class ScorecardParameter {
    private final String key;
    private double value;
    private final double min, max;

    /**
     * Constructs a new ScorecardParameter with the specified details.
     * 
     * @param key The unique identifier for the parameter
     * @param value The initial value of the parameter
     * @param min The minimum allowed value
     * @param max The maximum allowed value
     */
    public ScorecardParameter(String key, double value, double min, double max) {
        this.key = key;
        this.value = value;
        this.min = min;
        this.max = max;
    }

    /**
     * Gets the unique identifier of the parameter.
     * 
     * @return The parameter key
     */
    public String getKey() { return key; }

    /**
     * Gets the current value of the parameter.
     * 
     * @return The parameter value
     */
    public double getValue() { return value; }

    /**
     * Sets the value of the parameter.
     * The value must be within the valid range [min, max].
     * 
     * @param v The new value to set
     * @throws IllegalArgumentException if the value is outside the valid range
     */
    public void setValue(double v) {
        if (v < min || v > max) {
            throw new IllegalArgumentException(
                String.format("%s out of range [%.2f,%.2f]", key, min, max)
            );
        }
        this.value = v;
    }

    /**
     * Gets the minimum allowed value for the parameter.
     * 
     * @return The minimum value
     */
    public double getMin() { return min; }

    /**
     * Gets the maximum allowed value for the parameter.
     * 
     * @return The maximum value
     */
    public double getMax() { return max; }
}