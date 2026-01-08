package japaya_alpha.goals;

// This type of goal chooses a subgoal to execute.
// It also has its own conditions for when it is done
// apart from simply the subgoal being done, making
// it complex
// 
// Subclasses must implement runImpl() and isDoneImpl()
public abstract class ComplexGoal extends NonLeafGoal {

    // The chosen subgoal at the moment
    protected Goal subgoal;

    // Simply returns the chosen subgoal
    public final Goal getSubgoal() {
        return subgoal;
    }

    public final boolean isDone() {
        return subgoal != null && isDoneImpl();
    }

    protected abstract boolean isDoneImpl();

    // Allos subclasses to set the goal
    protected final void setSubgoalImpl(Goal goal) {
        subgoal = goal;
    }
}
