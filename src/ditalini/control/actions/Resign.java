package ditalini.control.actions;

import battlecode.common.GameActionException;
import ditalini.control.*;
import ditalini.impl.*;

public final class Resign extends Action {

    public static final Resign RESIGN = new Resign();

    public boolean canRun() {
        return true;
    }

    public boolean runUnchecked() throws GameActionException {
        EndTurn.END_TURN.run();
        return true;
    }
}
