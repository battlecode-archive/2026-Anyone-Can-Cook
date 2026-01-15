package bolognese.control;

public final class WeightedNode {

    public int ID;
    public int weight;

    public WeightedNode(int ID, int weight) {
        this.ID = ID;
        this.weight = weight;
    }

    @Override
    public String toString() {
        return new StringBuilder().append(Node.Pool.get(ID)).append("[").append(weight).append("]").toString();
    }
}
