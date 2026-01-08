package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class PlaceCatTrap extends Action {
    private final MapLocation cheeseLoc;

    public PlaceCatTrap(MapLocation loc) {
        cheeseLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canPlaceCatTrap(cheeseLoc);
    }

    protected boolean runImpl() throws GameActionException {
        Globals.RC.placeCatTrap(cheeseLoc);
        return true;
    }
}
