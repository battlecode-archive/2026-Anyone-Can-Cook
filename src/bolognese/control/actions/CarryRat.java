package bolognese.control.actions;

import battlecode.common.*;

import bolognese.control.*;
import bolognese.impl.*;

public final class CarryRat extends Action {
    private final MapLocation ratLoc;

    public CarryRat(MapLocation loc) {
        ratLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canCarryRat(ratLoc);
    }

    public boolean runUnchecked() throws GameActionException {
        Globals.RC.carryRat(ratLoc);
        Globals.updateRobotInfo(ratLoc); // Sets the loc to null
        return true;
    }
}
