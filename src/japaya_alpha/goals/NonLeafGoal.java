package japaya_alpha.goals;

import japaya_alpha.util.Debugger;

// This type of goal chooses a subgoal to execute.
// It will only execute when it exits from its runImpl()
// method with a finished subgoal.
// 
// Subclasses must implement runImpl()
public abstract class NonLeafGoal extends Goal {
    // Returns whether the subgoal was set or not
    protected final boolean setSubgoalIfDifferentType(Goal goal) {
        if (goal == null || getSubgoal() == null || !getSubgoal().getClassName().equals(goal.getClassName())) {
            setSubgoal(goal);
            return true;
        }
        return false;
    }

    protected final void setSubgoal(Goal goal) {
        Goal current = getSubgoal();
        String newGoalString = (goal == null) ? "null" : goal.getClassName();
        if (current != null && !current.isDone() && current != goal) {
            Debugger.debug("Preempted goal " + current.getClassName() + " -> " + newGoalString);
        }
        setSubgoalImpl(goal);
    }

    protected abstract void setSubgoalImpl(Goal goal);
}
