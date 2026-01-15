package bolognese.control.goals;

import battlecode.common.*;

import bolognese.control.*;
import bolognese.impl.*;

/**
 * TODO: Implement ExploreLastSeen and ExploreUnseen
 * ExploreLastSeen scores directions that take it towards the 'bubble' that the
 * last seen target could be located with higher weights
 * ExploreUnseen scores directions that take it to unseen tiles with higher
 * weights
 * ExploreRandom is still useful, especially if we are looking for a cat/rat
 * king that we haven't seen yet, but we've seen most of the map
 */

public final class ExploreRandom extends Goal {

    public static final ExploreRandom EXPLORE = new ExploreRandom();

    private static final int EXPLORE_TARGET_DONE_DISTANCE_SQ = 5;

    public MapLocation target = null;

    private NodeDistribution nodeDist = new NodeDistribution(
            new Node[] { CollectVisibleCheese.COLLECT_VISIBLE_CHEESE, null }, new double[] { 5, 1 });

    public NodeDistribution getSubNodes() {
        if (target == null
                || Globals.RC.getLocation().isWithinDistanceSquared(target, EXPLORE_TARGET_DONE_DISTANCE_SQ)) {
            target = getNextTarget();
            nodeDist.values[1] = PathfindMove.get(target);
        }

        return nodeDist;

    }

    private MapLocation getNextTarget() {
        return new MapLocation(Globals.FASTMATH.nextIntBounded(Globals.RC.getMapWidth()),
                Globals.FASTMATH.nextIntBounded(Globals.RC.getMapHeight()));

    }
}
