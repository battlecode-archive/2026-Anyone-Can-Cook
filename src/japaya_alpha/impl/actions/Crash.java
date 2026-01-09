package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.impl.*;
import japaya_alpha.goals.*;

public final class Crash extends Action {

    private final String debugString;

    public Crash(String debug) {
        debugString = debug;
    }

    public boolean canRun() {
        return true;
    }

    public boolean runImpl() throws GameActionException {
        new Exception("CRASH - " + debugString).printStackTrace();
        Globals.RC.resign();
        return true;
    }
}
