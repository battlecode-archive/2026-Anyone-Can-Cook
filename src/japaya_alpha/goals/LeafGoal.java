package japaya_alpha.goals;

// A leaf goal and has no subgoals
//
// Subclasses must implement isDoneImpl() and runImpl()
public abstract class LeafGoal extends Goal {

    public abstract boolean isDone();

    // Simply returns the chosen subgoal
    public final Goal getSubgoal() {
        return null;
    }
}
