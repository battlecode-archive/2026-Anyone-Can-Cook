package japaya_alpha.goalplans;

import battlecode.common.*;
/**
 * Represents a macro that the agent can execute.
 * Note that a 'macro' isn't an atomic action. Rather it just represents the leaf nodes of the goal tree
 * Uses a delimited tag string for efficient parallel compatibility checks.
 */
public abstract class Macro {
    protected final Cost cost;
    protected final Cost risk;
    public final String tags; // Delimited tags: ,tag1,tag2,

    /**
     * Initializes a new macro.
     * 
     * @param cost     The cost of executing this macro.
     * @param risk     The risk (expected failure cost) of this macro.
     * @param tagArray Tags representing resources or constraints held by this
     *                 macro.
     */
    public Macro(String... tagArray) {
        //We'll assume that we only want to take into account time and cheese costs
        this.cost = new Cost(2);
        this.risk = new Cost(2);

        StringBuilder sb = new StringBuilder(",");
        for (String tag : tagArray) {
            sb.append(tag).append(",");
        }
        this.tags = sb.toString();
    }

    /**
     * The actual implementation for running a macro
     */
    public abstract void runImpl() throws GameActionException;

    /**
     * Uses the game state to update the cost of a macro
     */
    public abstract void updateCost();

    /**
     * Uses the game state to update the risk of a macro
     */
    public abstract void updateRisk();

    /** @return The cost metrics for this macro. */
    public Cost getCost() {
        return cost;
    }

    /** @return The risk metrics for this macro. */
    public Cost getRisk() {
        return risk;
    }

    /**
     * Checks if this macro can be executed in parallel with another.
     * Uses indexOf to check for overlapping tags in the delimited string.
     */
    public boolean isCompatibleWith(Macro other) {
        if (this.tags.equals(",") || other.tags.equals(","))
            return true;

        // Manual search to avoid creating substring objects/arrays if possible
        // But since we can't iterate without java.util easily, we use contains on
        // individual tags
        // However, a smarter way with the provided '1 bytecode' ops:
        String otherTags = other.tags;
        int last = 0;
        int next;
        while ((next = tags.indexOf(",", last + 1)) != -1) {
            String tag = tags.substring(last, next + 1); // e.g. ",tag1,"
            if (tag.length() > 1 && otherTags.contains(tag)) {
                return false;
            }
            last = next;
        }
        return true;
    }

    @Override
    public String toString() {
        return "Macro{" +
                "cost=" + cost.values[0] + cost.values[1] +
                ", risk=" + risk.values[0] + risk.values[1] +
                ", tags=" + tags +
                '}';
    }
}
