package bolognese.goals;

/**
 * Paits a value with a weight
 */
final public record Weighted<T>(T value, double weight) {
}
