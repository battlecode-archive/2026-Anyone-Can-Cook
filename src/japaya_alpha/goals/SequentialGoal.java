package japaya_alpha.goals;

// This type of goal executes subgoals in order
public abstract class SequentialGoal extends Goal {

    // Can specify 0 or more potential subgoals for the goal
    private final Goal[] subgoals;

    // Tracks the current index in the subgoals
    private int index = 0;

    public SequentialGoal(Goal... subgoals) {
        this.subgoals = subgoals;
    }

    public final Goal getSubgoal() {
        if (isDone()) {
            return null;
        }
        return subgoals[index];
    }

    public final boolean isDone() {
        if (subgoals != null) {
            while (index < subgoals.length) {
                Goal subgoal = subgoals[index];
                if (subgoal == null || subgoal.isDone()) {
                    index++; // The current subgoal finished, so increment
                } else {
                    return false;
                }
            }
        }
        return true;
    }

    protected final void runImpl() {
        // Calls isDone() after this, so no update necessary
    }
}
