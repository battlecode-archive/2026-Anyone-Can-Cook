package bolognese.control;

// TODO: Take this out, causing more trouble than it is worth

import battlecode.common.*;

// A class that represents clumped together actions
public class CompoundAction /* extends Runnable */ {
    // NOTE: This doesn't actually extend runnable because of some small
    // differences, but it's pretty close

    protected final Action[] actions;
    protected int index = 0;
    protected boolean hitFailure = false;

    public CompoundAction(Action... actions) {
        this.actions = actions;
    }

    // Runs all actions
    public final boolean run(boolean conditional) throws GameActionException {
        for (/* index */; index < actions.length; ++index) {
            if (!actions[index].run()) {
                hitFailure = true;
                if (conditional) {
                    break;
                }
            }
        }
        return !hitFailure;
    }

    // Runs all actions
    public final boolean runNoThrow(boolean conditional) throws GameActionException {
        for (/* index */; index < actions.length; ++index) {
            if (!actions[index].runNoThrow()) {
                hitFailure = true;
                if (conditional) {
                    break;
                }
            }
        }
        return !hitFailure;
    }

    // Runs all actions
    public final boolean runUnchecked(boolean conditional) throws GameActionException {
        for (/* index */; index < actions.length; ++index) {
            if (!actions[index].runUnchecked()) {
                hitFailure = true;
                if (conditional) {
                    break;
                }
            }
        }
        return !hitFailure;
    }

    // Resets the actions and starts over
    public final void reset() {
        hitFailure = false;
        index = 0;
    }

    // Checks whether all actions succeeded
    public final boolean allSuccessful() {
        return actions == null || (index >= actions.length && !hitFailure);
    }

    // Useful for checking which action failed
    public final int getIndex() {
        return index;
    }
}
