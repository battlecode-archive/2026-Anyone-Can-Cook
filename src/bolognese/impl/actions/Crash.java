package bolognese.impl.actions;

import battlecode.common.GameActionException;

import bolognese.util.*;
import bolognese.goals.*;
import bolognese.impl.*;

public final class Crash extends Action {

    private final String debugString;

    public Crash(String debug) {
        debugString = debug;
    }

    public boolean canRun() {
        return true;
    }

    public boolean runUnchecked() throws GameActionException {
        Debugger.exception(new Exception("CRASH - " + debugString));
        Globals.disintegrate.run();
        return true;
    }
}
