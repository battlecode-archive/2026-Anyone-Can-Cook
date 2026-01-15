package bolognese.control;

/**
 * Pairs a value with a weight
 */
final public class Weighted<T> {

    public T value;
    public double weight;

    public Weighted(T value, double weight) {
        this.value = value;
        this.weight = weight;
    }

    @Override
    public String toString() {
        return new StringBuilder().append(value).append("[").append(String.format("%.3f", weight)).append("]")
                .toString();
    }
}
