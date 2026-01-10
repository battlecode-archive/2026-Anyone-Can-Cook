package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class CarryRat extends Action {
    private final MapLocation ratLoc;

    public CarryRat(MapLocation loc) {
        ratLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canCarryRat(ratLoc);
    }

    protected boolean runImpl() throws GameActionException {
        Globals.RC.carryRat(ratLoc);
        Globals.updateRobotInfo(ratLoc); // Sets the loc to null
        return true;
    }
}
