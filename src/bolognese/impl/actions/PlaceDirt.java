package bolognese.impl.actions;

import battlecode.common.*;

import bolognese.goals.*;
import bolognese.impl.*;

public final class PlaceDirt extends Action {
    private final MapLocation dirtLoc;

    public PlaceDirt(MapLocation loc) {
        dirtLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canPlaceDirt(dirtLoc);
    }

    public boolean runUnchecked() throws GameActionException {
        Globals.RC.placeDirt(dirtLoc);
        Globals.updateMapInfo(dirtLoc);
        return true;
    }
}
