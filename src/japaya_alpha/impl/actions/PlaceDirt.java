package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class PlaceDirt extends Action {
    private final MapLocation dirtLoc;

    public PlaceDirt(MapLocation loc) {
        dirtLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canPlaceDirt(dirtLoc);
    }

    protected boolean runImpl() throws GameActionException {
        Globals.RC.placeDirt(dirtLoc);
        Globals.updateMapInfo(dirtLoc);
        return true;
    }
}
