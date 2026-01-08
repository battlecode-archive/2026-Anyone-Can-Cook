package japaya_alpha.goals;

import battlecode.common.*;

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
        } catch (GameActionException e) {
            System.out.println("GameActionException");
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("Exception");
            e.printStackTrace();
        }
        return false;
    }
}
