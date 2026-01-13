package bolognese.control.goals;

import battlecode.common.*;

import bolognese.control.*;
import bolognese.impl.*;

public final class Explore extends Goal {

    public static final Explore EXPLORE = new Explore();

    private static final int EXPLORE_TARGET_DONE_DISTANCE_SQ = 5;

    public MapLocation target = null;

    public NodeDistribution getSubNodes() {
        if (target == null
                || Globals.RC.getLocation().isWithinDistanceSquared(target, EXPLORE_TARGET_DONE_DISTANCE_SQ)) {
            target = getNextTarget();
        }

        return new NodeDistribution(GreedyMove.get(target), 1);

    }

    private MapLocation getNextTarget() {
        return new MapLocation(Globals.FASTMATH.nextIntBounded(Globals.RC.getMapWidth()),
                Globals.FASTMATH.nextIntBounded(Globals.RC.getMapHeight()));

    }
}
