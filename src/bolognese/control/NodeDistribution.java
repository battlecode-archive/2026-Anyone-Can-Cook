package bolognese.control;

import bolognese.util.Debugger;

public class NodeDistribution {

    public final Node[] nodes;
    public final int[] weights;

    public NodeDistribution(int size) {
        this.nodes = new Node[size];
        this.weights = new int[size];
    }

    public NodeDistribution(Node node, int weight) {
        this.nodes = new Node[] { node };
        this.weights = new int[] { weight };
    }

    public NodeDistribution(Node[] nodes, int[] weights) {
        this.nodes = nodes;
        this.weights = weights;
    }

    private NodeDistribution() {
        this.nodes = new Node[0];
        this.weights = new int[0];
    }

    public static final NodeDistribution EMPTY = new NodeDistribution();

    public final WeightedNode atIndex(int index) {
        return new WeightedNode(nodes[index].ID, weights[index]);
    }

    public final int size() {
        return nodes.length;
    }

    /**
     * Applies max-normalization to the weihts, setting the max value to newMax
     */
    public final NodeDistribution normalize(int newMax) {
        int maxValue = Integer.MIN_VALUE;
        for (int i = weights.length; --i >= 0;) {
            maxValue = Math.max(maxValue, weights[i]);
        }
        if (maxValue <= 0) {
            return NodeDistribution.EMPTY;
        }
        for (int i = weights.length; --i >= 0;) {
            weights[i] = (int) ((long) weights[i] * (long) newMax / maxValue);
        }
        return this;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("{ ");
        for (int i = size(); --i >= 0;) {
            sb.append(atIndex(i)).append(" ");
        }
        sb.append("}");
        return sb.toString();
    }
}
