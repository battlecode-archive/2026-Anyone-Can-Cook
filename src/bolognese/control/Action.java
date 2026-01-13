package bolognese.control;

import battlecode.common.GameActionException;
import bolognese.util.Debugger;

/**
 * This class represents atomic Actions that a robot can execute. Anything that
 * the robot does that has any impact on the game state should be an action.
 * Actions are responsible for updating the game state after execution.
 *
 * This consolidates the local state management, and allows us to trust that our
 * knowledge is always up to date and in sync with the envioronment.
 */
non-sealed public abstract class Action implements Node {

    /**
     * Checks whether the action can be executed given the current game state
     */
    public abstract boolean canRun();

    /**
     * Executes the action without safety checks of whether the action can be
     * performed, and updates the game state
     *
     * Returns whether the action was successfully completed.
     */
    public abstract boolean runUnchecked() throws GameActionException;

    /**
     * Checkes whether the actoin can be completed, and runs if so.
     *
     * Returns whether the action was completed or not.
     */
    final public boolean run() throws GameActionException {
        return canRun() && runUnchecked();
    }

    /**
     * Wraps the run method in an exception catcher.
     */
    final public boolean runNoThrow() {
        try {
            return run();
        } catch (Exception e) {
            Debugger.exception(e);
        }
        return false;
    }

    @Override
    final public String toString() {
        String fullClassName = getClass().toString();
        return "Action:" + fullClassName.substring(fullClassName.lastIndexOf('.') + 1);
    }
}
