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

    // Can specify 0 or more potential subgoals for the goal
    protected final Goal[] subgoals;
    protected Goal(Goal... subgoals) {
        this.subgoals = subgoals;
    }

    // Returns the currently chosen subgoal
    protected abstract Goal getSubgoalImpl();
    protected Goal getSubgoal() { if (isDone()) { return null; } return getSubgoalImpl(); }

    // Goals are responsible for checking the global GameState to see if they are done
    protected abstract boolean isDoneImpl();
    public boolean isDone() { return subgoals == null || isDoneImpl(); }

    // Runs the implementation and returns whether the goal is done
    protected abstract void runImpl() throws GameActionException;
    public final boolean run() throws GameActionException {
        if (isDone()) { return true; }
        runImpl();
        return isDone();
    }
}
