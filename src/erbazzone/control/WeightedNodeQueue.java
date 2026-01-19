package erbazzone.control;

public class WeightedNodeQueue {

    private final StringBuilder data = new StringBuilder();
    private int index = 0;

    public final void push(int id, int weight) {
        data.append((char) id).append((char) weight);
    }

    public final WeightedNode pop() {
        if (index >= data.length()) {
            return null;
        }
        return new WeightedNode(Node.Pool.get(data.charAt(index++)), data.charAt(index++));
    }
}
