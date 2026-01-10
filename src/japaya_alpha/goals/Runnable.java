package japaya_alpha.goals;

import battlecode.common.*;
import japaya_alpha.util.Debugger;

// Base class for runnable things
public abstract class Runnable {

    public String getClassName() {
        String fullClassName = getClass().toString();
        return fullClassName.substring(fullClassName.lastIndexOf('.') + 1);
    }

    // Returns whether the run was completed or not
    public abstract boolean run() throws GameActionException;

    // Captures exceptions for the above run
    public final boolean runNoThrow() {
        try {
            return run();
        } catch (Exception e) {
            Debugger.exception(e);
        }
        return false;
    }
}
