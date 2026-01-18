package bolognese.control.actions;

import battlecode.common.*;

import bolognese.control.*;
import bolognese.impl.*;
import bolognese.util.*;

public final class BuildRat extends Action {

    private static final LocToIntMap buildRatIndices = new LocToIntMap();

    public static BuildRat get(MapLocation loc) {
        int id = buildRatIndices.get(loc);
        if (id == -1) {
            BuildRat buildRat = new BuildRat(loc);
            id = buildRatIndices.put(loc, buildRat.ID);
            return buildRat;
        }
        BuildRat builder = (BuildRat) Node.Pool.get(id);
        return builder;
    }

    public static int getCurrentNumRats() {
        return (Globals.RC.getCurrentRatCost() - GameConstants.BUILD_ROBOT_BASE_COST)
                * GameConstants.NUM_ROBOTS_FOR_COST_INCREASE
                / GameConstants.BUILD_ROBOT_COST_INCREASE;
    }

    private final MapLocation goalLoc;

    public BuildRat(MapLocation loc) {
        goalLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canBuildRat(goalLoc);
    }

    public boolean runUnchecked() throws GameActionException {
        Globals.RC.buildRat(goalLoc);
        Comms.notifySpawned(Globals.RC.senseRobotAtLocation(goalLoc).getID());
        Globals.Senses.nearbyMapInfos.reset();
        Globals.Senses.nearbyRobotinfos.reset();
        return true;
    }

    @Override
    protected String paramString() {
        return goalLoc.toString();
    }
}
