package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class PlaceCatTrap extends Action {
    private final MapLocation trapLoc;

    public PlaceCatTrap(MapLocation loc) {
        trapLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canPlaceCatTrap(trapLoc);
    }

    protected boolean runImpl() throws GameActionException {
        Globals.RC.placeCatTrap(trapLoc);
        Globals.updateMapInfo(trapLoc);
        return true;
    }
}
