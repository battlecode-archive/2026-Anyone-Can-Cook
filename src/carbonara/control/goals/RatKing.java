package bolognese.control.goals;

import battlecode.common.GameActionException;
import bolognese.control.*;
import bolognese.control.actions.BuildRat;
import bolognese.impl.Globals;

public final class RatKing extends Goal {

    public static final RatKing RAT_KING = new RatKing();

    public NodeDistribution getSubNodes() throws GameActionException {
        if (Globals.RC.senseNearbyRobots(-1, Globals.RC.getTeam().opponent()).length > 0) {
            return SpawnRat.SPAWN_RAT.getSubNodes();
        }

        if (BuildRat.getCurrentNumRats() >= 16) {
            return NodeDistribution.EMPTY;
        }
        return SpawnRat.SPAWN_RAT.getSubNodes();
    }
}
