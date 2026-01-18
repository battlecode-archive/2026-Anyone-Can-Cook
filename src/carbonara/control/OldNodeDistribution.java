package carbonara.control;

import carbonara.control.actions.EndTurn;

public class OldNodeDistribution {

    public OldNodeDistribution() {
    }

    public OldNodeDistribution(int id, int weight) {
        putOrGet(id, weight);
    }

    public OldNodeDistribution(Node node, int weight) {
        putOrGet(node.ID, weight);
    }

    /**
     * Prefer not to use this one, it is needlessly more expensive
     */
    @Deprecated
    public OldNodeDistribution(Node[] nodes, int[] weights) {
        for (int i = nodes.length; --i >= 0;) {
            putOrGet(nodes[i].ID, weights[i]);
        }
    }

    public static final OldNodeDistribution EMPTY = new OldNodeDistribution();

    private final StringBuilder data = new StringBuilder();
    private int maxValue = 0;

    public final int putOrIncrement(int key, int value) {
        String keyStr = new StringBuilder().append((char) key).append(Character.MAX_VALUE).toString();
        int index = data.indexOf(keyStr);
        if (index == -1) {
            data.append(keyStr).append((char) value);
        } else {
            value = data.charAt(index + 2) + value;
            data.setCharAt(index + 2, (char) value);
        }
        maxValue = Math.max(value, maxValue);
        return value;
    }

    public final int putOrGet(int key, int defaultVal) {
        String keyStr = new StringBuilder().append((char) key).append(Character.MAX_VALUE).toString();
        int index = data.indexOf(keyStr);
        if (index == -1) {
            data.append(keyStr).append((char) defaultVal);
            maxValue = Math.max(defaultVal, maxValue);
            return defaultVal;
        }
        return data.charAt(index + 2);
    }

    public final void swapKeyAtIndex(int index, int newKey) {
        data.setCharAt(index * 3, (char) newKey);
    }

    public final int getInverse(int val, int defaultKey) {
        String valStr = new StringBuilder().append(Character.MAX_VALUE).append((char) val).toString();
        int index = data.indexOf(valStr);
        if (index == -1) {
            return defaultKey;
        }
        return data.charAt(index - 1);
    }

    public final WeightedNode atIndex(int index) {
        index *= 3;
        return new WeightedNode(Node.Pool.get(data.charAt(index)), data.charAt(index + 2));
    }

    public final int size() {
        return data.length() / 3;
    }

    public final void reset() {
        data.setLength(0);
        maxValue = 0;
    }

    public final int getBest() {
        return getInverse(maxValue, EndTurn.END_TURN.ID);
    }

    /**
     * Applies max-normalization to the weihts, setting the max value to newMax
     */
    public final OldNodeDistribution normalize(int newMax) {
        if (maxValue == 0) {
            return OldNodeDistribution.EMPTY;
        }
        for (int i = data.length() - 1; i > 0; i -= 3) {
            data.setCharAt(i, (char) ((long) data.charAt(i) * (long) newMax / maxValue));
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
