package bolognese.control.actions;

import battlecode.common.*;

import bolognese.control.*;
import bolognese.impl.*;

public final class RemoveDirt extends Action {
    private final MapLocation dirtLoc;

    public RemoveDirt(MapLocation loc) {
        dirtLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canRemoveDirt(dirtLoc);
    }

    public boolean runUnchecked() throws GameActionException {
        Globals.RC.removeDirt(dirtLoc);
        Globals.updateMapInfo(dirtLoc);
        return true;
    }
}
