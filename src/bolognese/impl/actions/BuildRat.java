package bolognese.impl.actions;

import battlecode.common.*;

import bolognese.goals.*;
import bolognese.impl.*;

public final class BuildRat extends Action {
    private final MapLocation goalLoc;

    public BuildRat(MapLocation loc) {
        goalLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canBuildRat(goalLoc);
    }

    public boolean runUnchecked() throws GameActionException {
        Globals.RC.buildRat(goalLoc);
        Globals.resetNearbyMapInfos();
        Globals.resetNearbyRobots();
        return true;
    }
}
