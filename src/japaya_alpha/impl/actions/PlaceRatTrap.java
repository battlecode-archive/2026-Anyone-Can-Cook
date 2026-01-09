package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class PlaceRatTrap extends Action {
    private final MapLocation trapLoc;

    public PlaceRatTrap(MapLocation loc) {
        trapLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canPlaceRatTrap(trapLoc);
    }

    protected boolean runImpl() throws GameActionException {
        Globals.RC.placeRatTrap(trapLoc);
        Globals.updateMapInfo(trapLoc);
        return true;
    }
}
