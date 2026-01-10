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

    public static int guessBuildCost() throws GameActionException {
        return GameConstants.BUILD_ROBOT_BASE_COST + GameConstants.BUILD_ROBOT_COST_INCREASE
                * (Comms.getNumRats() / GameConstants.NUM_ROBOTS_FOR_COST_INCREASE);
    }

    protected boolean runImpl() throws GameActionException {
        int startBalance = Globals.RC.getGlobalCheese();
        Globals.RC.buildRat(goalLoc);
        int cost = startBalance - Globals.RC.getGlobalCheese();
        Comms.setNumRats((cost - GameConstants.BUILD_ROBOT_BASE_COST) / GameConstants.BUILD_ROBOT_COST_INCREASE
                * GameConstants.NUM_ROBOTS_FOR_COST_INCREASE);
        Globals.resetNearbyMapInfos();
        return true;
    }
}
