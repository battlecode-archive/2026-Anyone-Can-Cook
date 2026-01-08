package japaya_alpha.goals;

// This type of goal chooses a subgoal to execute.
// It will only execute when it exits from its runImpl()
// method with a finished subgoal.
// 
// Subclasses must implement runImpl()
public abstract class BranchingGoal extends ComplexGoal {

    // Checks whether the current subgoal is null or done
    protected final boolean isDoneImpl() {
        return subgoal == null || subgoal.isDone();
    }
}
