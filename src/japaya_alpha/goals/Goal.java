package japaya_alpha.goals;

import battlecode.common.*;

// This is the base goal class that every goal inherits from
//
// Goals act as nodes in a tree, where they are repsonsible for
// choosing the subgoal to execute, representing a smaller goal to achieve
// on the way to completing themselves
//
// See GoalRunner for the running of these goals
public abstract class Goal extends Runnable {

    // Returns the currently chosen subgoal
    protected abstract Goal getSubgoalImpl();

    // Checks if the goal is done, and if not, returns the subgoal
    public final Goal getSubgoal() {
        if (isDone()) {
            return null;
        }
        return getSubgoalImpl();
    }

    // Checks whether the goal is done
    public abstract boolean isDone();

    // Runs the implementation and returns whether the goal is done
    protected abstract void runImpl() throws GameActionException;

    // Runs the goal, then returns whether it is done or not
    public final boolean run() throws GameActionException {
        System.out.println("Running (goal): " + this.getClass().toString());
        runImpl();
        return isDone();
    }
}
