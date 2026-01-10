package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class BuildRat extends Action {
    private final MapLocation goalLoc;

    public BuildRat(MapLocation loc) {
        goalLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canBuildRat(goalLoc);
    }

    protected boolean runImpl() throws GameActionException {
        Globals.RC.buildRat(goalLoc);
        Globals.resetNearbyMapInfos();
        Globals.resetNearbyRobots();
        return true;
    }
}
