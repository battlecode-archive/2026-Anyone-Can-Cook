package alfredo.impl.actions;

import battlecode.common.*;

import alfredo.goals.*;
import alfredo.impl.*;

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
