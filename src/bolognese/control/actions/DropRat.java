package bolognese.control.actions;

import battlecode.common.*;

import bolognese.control.*;
import bolognese.impl.*;

public final class DropRat extends Action {
    private final Direction dropDir;

    public DropRat(Direction dir) {
        dropDir = dir;
    }

    public boolean canRun() {
        return Globals.RC.canDropRat(dropDir);
    }

    public boolean runUnchecked() throws GameActionException {
        Globals.RC.dropRat(dropDir);
        // This is one of two times a different robot can move during our turn (throwing
        // is other).
        //
        // Carried robots are not included in nearby robots, so we need to add one more
        Globals.resetNearbyRobots();
        return true;
    }
}
