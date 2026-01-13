package bolognese.control.actions;

import battlecode.common.*;

import bolognese.control.*;
import bolognese.impl.*;

public final class RemoveCatTrap extends Action {
    private final MapLocation trapLoc;

    public RemoveCatTrap(MapLocation loc) {
        trapLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canRemoveCatTrap(trapLoc);
    }

    public boolean runUnchecked() throws GameActionException {
        Globals.RC.removeCatTrap(trapLoc);
        Globals.updateMapInfo(trapLoc);
        return true;
    }
}
