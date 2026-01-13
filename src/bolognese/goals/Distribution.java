package bolognese.goals;

/**
 * Represents a distribution of objects. The weights of the distribution must
 * add to 1.
 */
public final class Distribution<T> {

    /**
     * The internal data for the Distribution type
     */
    private final Weighted<T>[] entries;

    /**
     * A convenience "constructor" that allows us to construct a Distribution from a
     * variadic list of entries
     */
    @SafeVarargs
    public static <T> Distribution<T> of(Weighted<T>... entries) {
        return new Distribution<T>(entries);
    }

    /**
     * Internalizes a reference of entries to use for the distribution
     *
     * NOTE: This does not make an internal copy. We are trusting the caller to not
     * do anything with this. It should be treated as a "move" constructor
     */
    public Distribution(Weighted<T>[] entries) {
        this.entries = entries;
    }

    /**
     * Returns the number of entries in the Distribution
     */
    public int size() {
        return this.entries.length;
    }

    /**
     * Gets a specific entry from the distribution
     */
    public Weighted<T> entry(int i) {
        return this.entries[i];
    }

    /**
     * Returns the internal representation of the distribution
     *
     * NOTE: This is a refernece, the caller should not be modifying it
     */
    public Weighted<T>[] getEntries() {
        return this.entries;
    }

    /**
     * Normalizes the weights in the array
     */
    public Distribution<T> normalize() {
        double totalWeight = 0;
        for (int i = entries.length; --i >= 0;) {
            totalWeight += entries[i].weight;
        }
        for (int i = entries.length; --i >= 0;) {
            entries[i].weight /= totalWeight;
        }
        return this;
    }
}
