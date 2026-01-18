package carbonara.control.goals;

import battlecode.common.*;
import carbonara.control.*;
import carbonara.control.actions.*;
import carbonara.impl.Globals;

public final class RatKing extends Goal {

    public static final RatKing RAT_KING = new RatKing();

    public final PickUpCheese[] cheesePickerUppers = new PickUpCheese[9];
    public MapLocation cheesePickerUpperLoc;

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
