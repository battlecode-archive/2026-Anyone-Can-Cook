package japaya_alpha.goals;

import battlecode.common.*;

// This class represnts atomic operations
public abstract class Action extends Runnable {

    // Checks whether the action can be executed
    public abstract boolean canRun();

    protected abstract void runImpl() throws GameActionException;

    // Tries to execute the action and returns whether it was successful or not
    public final boolean run() throws GameActionException {
        if (canRun()) {
            runImpl();
            return true;
        }
        return false;
    }

    public final boolean runUnchecked() throws GameActionException {
        runImpl();
        return true;
    }
}
