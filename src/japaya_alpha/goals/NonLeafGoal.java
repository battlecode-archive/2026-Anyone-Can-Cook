package japaya_alpha.goals;

import japaya_alpha.impl.*;

// This type of goal chooses a subgoal to execute.
// It will only execute when it exits from its runImpl()
// method with a finished subgoal.
// 
// Subclasses must implement runImpl()
public abstract class NonLeafGoal extends Goal {
    protected final void setSubgoal(Goal goal) {
        Goal current = getSubgoal();
        if (current != null && !current.isDone() && current != goal) {
            System.out
                    .println(new StringBuilder("Preempted goal").append(Globals.debugStringBuilder.toString())
                            .append(":(").append(current.getGoalName()).append(" -> ").append(goal.getGoalName())
                            .append(")"));
        }
        setSubgoalImpl(goal);
    }

    protected abstract void setSubgoalImpl(Goal goal);
}
