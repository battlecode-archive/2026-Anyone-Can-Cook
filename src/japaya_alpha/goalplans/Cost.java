package japaya_alpha.goalplans;
/**
 * Bytecode-optimized Cost class.
 * Stores multiple cost metrics in a fixed-size array.
 * Metric indices are user-defined (e.g., 0: Cheese, 1: Time).
 */
public class Cost {
    /** The raw values for each cost metric. 
     * For now, assume that values[0] is cheese and values[1] is rounds
    */
    public final int[] values;

    /**
     * Initializes a cost object with zero values for a specified number of metrics.
     * 
     * @param numMetrics The number of different cost metrics to track.
     */
    public Cost(int numMetrics) {
        this.values = new int[numMetrics];
    }

    /**
     * Initializes a cost object with provided metric values.
     * 
     * @param vals Variadic array of cost values.
     */
    public Cost(int... vals) {
        this.values = vals;
    }

    /**
     * Adds the values of another Cost object to this one (in-place).
     * 
     * @param other The cost to add.
     */
    public void add(Cost other) {
        if (other == null)
            return;
        for (int i = 0; i < values.length && i < other.values.length; i++) {
            this.values[i] += other.values[i];
        }
    }

    /**
     * Performs a lexical comparison of costs.
     * Returns true if this cost is greater than the other in the first differing
     * metric.
     * TODO: Make this a more complex check
     * 
     * @param other The cost to compare against.
     * @return true if this > other lexically.
     */
    public boolean isGreaterThan(Cost other) {
        if (other == null)
            return true;
        for (int i = 0; i < values.length && i < other.values.length; i++) {
            if (this.values[i] > other.values[i])
                return true;
            if (this.values[i] < other.values[i])
                return false;
        }
        return false;
    }

    /**
     * Checks if this cost fits within a specified budget for all metrics.
     * 
     * @param budget The maximum allowed values for each metric.
     * @return true if all values in this cost <= budget values.
     */
    public boolean fitsIn(Cost budget) {
        if (budget == null)
            return true;
        for (int i = 0; i < values.length && i < budget.values.length; i++) {
            if (this.values[i] > budget.values[i])
                return false;
        }
        return true;
    }

    /**
     * Creates a Cost object with all metrics set to zero.
     * 
     * @param metrics Number of metrics.
     * @return A new Cost object.
     */
    public static Cost zero(int metrics) {
        return new Cost(metrics);
    }

    /**
     * Creates a deep copy of this Cost object.
     * 
     * @return A new Cost instance with identical values.
     */
    public Cost copy() {
        int[] next = new int[values.length];
        System.arraycopy(values, 0, next, 0, values.length);
        return new Cost(next);
    }
}
