package japaya_alpha.goals;

// A leaf goal and has no subgoals
//
// Subclasses must implement isDoneImpl() and runImpl()
public abstract class LeafGoal extends Goal {

    public final boolean isDone() {
        return isDoneImpl();
    }

    protected abstract boolean isDoneImpl();

    // Simply returns the chosen subgoal
    protected final Goal getSubgoalImpl() {
        return null;
    }
}
