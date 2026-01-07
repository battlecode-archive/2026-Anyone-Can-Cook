package japaya_alpha.goals;

import battlecode.common.*;

// This type of goal executes subgoals in order
public abstract class SequentialGoal extends Goal {

    SequentialGoal(Goal... subgoals) {
        super(subgoals);
    }

    // Tracks the current index in the subgoals
    protected int index = 0;

    protected final Goal getSubgoalImpl() {
        // Calls isDone() before this, so index is updated
        return subgoals[index];
    }

    protected final boolean isDoneImpl() {
        // We check subgoals == null before calling this
        while (index < subgoals.length) {
            Goal subgoal = subgoals[index];
            if (subgoal == null || subgoal.isDone()) {
                index++; // The current subgoal finished, so increment
            } else {
                return false;
            }
        }
        return true;
    }

    protected final void runImpl() {
        // Calls isDone() before this, so index is updated
    }
}
