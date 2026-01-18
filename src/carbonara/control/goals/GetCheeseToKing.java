package carbonara.control.goals;

import battlecode.common.*;

import carbonara.control.*;
import carbonara.control.actions.*;
import carbonara.impl.*;
import carbonara.util.*;

public final class GetCheeseToKing extends Goal {
    public static final GetCheeseToKing GET_CHEESE_TO_KING = new GetCheeseToKing();

    public NodeDistribution getSubNodes() throws GameActionException {
        FastSpatialStorage kingLocs = Globals.kingLocations.get();
        MapLocation closestKing = kingLocs.getClosest(Globals.RC.getLocation());

        // If we can make more kings, check if there is a closer mine and try making a
        // king there
        if (kingLocs.size < GameConstants.MAX_NUMBER_OF_RAT_KINGS) {
            MapLocation closestMine = Globals.cheeseMineLocations.getClosest(Globals.RC.getLocation());
            if (closestMine != null) {
                // If we are on the mine, try to become a king
                if (Globals.RC.getLocation().equals(closestMine) && BecomeRatKing.BECOME_RAT_KING.canRun()) {
                    return new NodeDistribution(BecomeRatKing.BECOME_RAT_KING, 1);
                }
                // Go to the closest mine if it is closer than the closest king
                if (Globals.RC.getLocation().isWithinDistanceSquared(closestMine,
                        Globals.RC.getLocation().distanceSquaredTo(closestKing))) {
                    return PathfindMove.get(closestMine).getSubNodes();
                }
            }
        }

        // Try to transfer cheese to the king
        TransferCheese.get(closestKing, Globals.RC.getRawCheese()).run();

        return PathfindMove.get(closestKing).getSubNodes();
    }
}
