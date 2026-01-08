package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class PlaceRatTrap extends Action {
    private final MapLocation cheeseLoc;

    public PlaceRatTrap(MapLocation loc) {
        cheeseLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canPlaceRatTrap(cheeseLoc);
    }

    protected boolean runImpl() throws GameActionException {
        Globals.RC.placeRatTrap(cheeseLoc);
        return true;
    }
}
