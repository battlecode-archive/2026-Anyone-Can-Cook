package fettuccine;

public class SmartPath {

    // Stores our current knowledge of walls
    private static final long[] walls = new long[64];

    // Stores our current knowledge of dirt
    private static final long[] dirt = new long[64];

    // Stores our explored tiles
    private static final long[] explored = new long[64];

    // How many steps are we willing to take to avoid digging dirt?
    public static final int DIRT_PENALTY = 3;

    // Calculates the actual moves that should be taken to reach the target
    public static void evaluate(int weight, MapLocation target) {
        // TODO: Add caching instead of creating a new instance for every call
        new SmartPath(target).run(weight);
    }

    // The pathfinding target for this instance
    private final MapLocation target;

    private final long[][] buckets = new long[DIRT_PENALTY + 2][64];

    // Constructs a pathfinder for a given target
    private SmartPath(MapLocation target) {
        this.target = target;
    }

    // Runs the pathfinding with the provided max weight to assign to an action
    private run(int weight) {

    }

}
