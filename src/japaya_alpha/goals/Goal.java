package japaya_alpha.goals;

import battlecode.common.*;
import japaya_alpha.impl.Globals;

// This is the base goal class that every goal inherits from
//
// Goals act as nodes in a tree, where they are repsonsible for
// choosing the subgoal to execute, representing a smaller goal to achieve
// on the way to completing themselves
//
// See GoalRunner for the running of these goals
public abstract class Goal extends Runnable {

    // returns the current subgoal
    public abstract Goal getSubgoal();

    // Checks whether the goal is done
    public abstract boolean isDone();

    // Runs the implementation and returns whether the goal is done
    protected abstract void runImpl() throws GameActionException;

    // Runs the goal, then returns whether it is done or not
    public final boolean run() throws GameActionException {
        Globals.debugStringBuilder.append(":").append(getClassName());
        Globals.RC.setIndicatorString(Globals.debugStringBuilder.toString());
        runImpl();
        if (isDone()) {
            System.out.println("Completed goal:" + Globals.debugStringBuilder);
            return true;
        }
        return false;
    }

    // For running goals in a disconnected subtree
    public final boolean runOutsideTree() throws GameActionException {
        runImpl();
        return isDone();
    }
}
