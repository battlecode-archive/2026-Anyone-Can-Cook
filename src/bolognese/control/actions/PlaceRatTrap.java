package bolognese.control.actions;

import battlecode.common.*;

import bolognese.control.*;
import bolognese.impl.*;

public final class PlaceRatTrap extends Action {
    private final MapLocation trapLoc;

    public PlaceRatTrap(MapLocation loc) {
        trapLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canPlaceRatTrap(trapLoc);
    }

    public boolean runUnchecked() throws GameActionException {
        Globals.RC.placeRatTrap(trapLoc);
        Globals.updateMapInfo(trapLoc);
        return true;
    }
}
