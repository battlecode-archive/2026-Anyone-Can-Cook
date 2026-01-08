package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class PlaceDirt extends Action {
    private final MapLocation cheeseLoc;

    public PlaceDirt(MapLocation loc) {
        cheeseLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canPlaceDirt(cheeseLoc);
    }

    protected boolean runImpl() throws GameActionException {
        Globals.RC.placeDirt(cheeseLoc);
        return true;
    }
}
