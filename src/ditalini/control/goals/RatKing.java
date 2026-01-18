package ditalini.control.goals;

import battlecode.common.GameActionException;
import ditalini.control.*;
import ditalini.control.actions.BuildRat;
import ditalini.impl.Globals;

public final class RatKing extends Goal {

    public static final RatKing RAT_KING = new RatKing();

    public NodeDistribution getSubNodes() throws GameActionException {
        if (Globals.RC.senseNearbyRobots(-1, Globals.RC.getTeam().opponent()).length > 0) {
            return SpawnRat.SPAWN_RAT.getSubNodes();
        }

        if (BuildRat.getCurrentNumRats() >= 16) {
            return CollectVisibleCheese.COLLECT_VISIBLE_CHEESE.getSubNodes();
        }

        return SpawnRat.SPAWN_RAT.getSubNodes();
    }
}
