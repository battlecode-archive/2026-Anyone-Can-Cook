package bolognese.control;

import bolognese.util.Debugger;

/**
 * Represents a distribution of objects. The weights of the distribution must
 * add to 1.
 */
public final class NodeDistribution {

    public static final NodeDistribution EMPTY = new NodeDistribution();

    /**
     * The internal data for the Distribution type
     */
    public final double[] weights;
    public final Node[] values;

    @SafeVarargs
    public NodeDistribution(Node... values) {
        this.values = values;
        this.weights = new double[values.length];
    }

    public NodeDistribution(Node[] values, double[] weights) {
        Debugger.ASSERT(values.length == weights.length, "Distribution value and weight array lengths must be equal");
        this.values = values;
        this.weights = weights;
    }

    public NodeDistribution(Node value, double weight) {
        this.values = new Node[] { value };
        this.weights = new double[] { weight };
    }

    /**
     * Returns the number of entries in the Distribution
     */
    public int size() {
        return this.values.length;
    }

    /**
     * Gets a specific entry from the distribution as a Weighted<T>
     */
    public Weighted<Node> entry(int i) {
        return new Weighted<>(this.values[i], this.weights[i]);
    }

    /**
     * Returns the weights of the distribution
     */
    public double[] getWeights() {
        return this.weights;
    }

    /**
     * Returns the values of the distribution
     */
    public Node[] getValues() {
        return this.values;
    }

    /**
     * Normalizes the weights in the array using min-max normalization (with a
     * special case to return all 1 when the range is 0)
     */
    public NodeDistribution normalize() {
        double maxWeight = Double.MIN_VALUE;
        for (int i = weights.length; --i >= 0;) {
            maxWeight = Math.max(weights[i], maxWeight);
        }
        if (maxWeight == 0) {
            return null;
        }
        for (int i = weights.length; --i >= 0;) {
            weights[i] /= maxWeight;
        }
        return this;
    }
}
