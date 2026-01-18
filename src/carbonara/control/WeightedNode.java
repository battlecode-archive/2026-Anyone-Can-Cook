package carbonara.control;

public final class WeightedNode {

    public Node node;
    public int weight;

    public WeightedNode(Node node, int weight) {
        this.node = node;
        this.weight = weight;
    }

    @Override
    public String toString() {
        return new StringBuilder().append(node).append("[").append(weight).append("]").toString();
    }
}
