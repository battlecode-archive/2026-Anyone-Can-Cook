package japaya_alpha.goals;

import battlecode.common.*;

// This class represnts atomic operations
public abstract class Action extends Runnable {

    // Checks whether the action can be executed
    public abstract boolean canRun();

    protected abstract boolean runImpl() throws GameActionException;

    // Tries to execute the action and returns whether it was successful or not
    public final boolean run() throws GameActionException {
        System.out.println("Running (action): " + this.getClass().toString());
        return canRun() && runImpl();
    }

    public final boolean runUnchecked() throws GameActionException {
        return runImpl();
    }
}
