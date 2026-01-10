package japaya_alpha.goals;

import battlecode.common.*;

// This class represnts atomic operations
public abstract class Action extends Runnable {

    // Checks whether the action can be executed
    public abstract boolean canRun();

    protected abstract boolean runImpl() throws GameActionException;

    // Tries to execute the action and returns whether it was successful or not
    public boolean run() throws GameActionException {
        if (canRun() && runImpl()) {
            GoalRunner.recordAction();
            return true;
        }
        return false;
    }

    public final boolean runUnchecked() throws GameActionException {
        return runImpl();
    }
}
