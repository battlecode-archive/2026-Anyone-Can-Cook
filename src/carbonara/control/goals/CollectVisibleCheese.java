package carbonara.control.goals;

import battlecode.common.*;

import carbonara.control.*;
import carbonara.control.actions.*;
import carbonara.impl.*;
import carbonara.util.*;

public final class CollectVisibleCheese extends Goal {

    public static final CollectVisibleCheese COLLECT_VISIBLE_CHEESE = new CollectVisibleCheese();

    private static final int COLLECTABLE_LOCATIONS = 9;
    private static final int MOVE_CHOICES = 9;

    private Action[] actions = new Action[COLLECTABLE_LOCATIONS + MOVE_CHOICES];

    public CollectVisibleCheese() {
        actions[9] = Move.MOVE_N;
        actions[10] = Move.MOVE_NE;
        actions[11] = Move.MOVE_E;
        actions[12] = Move.MOVE_SE;
        actions[13] = Move.MOVE_S;
        actions[14] = Move.MOVE_SW;
        actions[15] = Move.MOVE_W;
        actions[16] = Move.MOVE_NW;
    }

    private MapLocation lastLoc = null;

    public NodeDistribution getSubNodes() throws GameActionException {
        FastSpatialStorage nearbyCheese = Globals.nearbyCheese.get();
        if (nearbyCheese.isEmpty()) {
            return NodeDistribution.EMPTY;
        }

        if (!Globals.RC.getLocation().equals(lastLoc)) {
            lastLoc = Globals.RC.getLocation();
            actions[0] = PickUpCheese.get(lastLoc.translate(0, 1)); // N
            actions[1] = PickUpCheese.get(lastLoc.translate(1, 1)); // NE
            actions[2] = PickUpCheese.get(lastLoc.translate(1, 0)); // E
            actions[3] = PickUpCheese.get(lastLoc.translate(1, -1)); // SE
            actions[4] = PickUpCheese.get(lastLoc.translate(0, -1)); // S
            actions[5] = PickUpCheese.get(lastLoc.translate(-1, -1)); // SW
            actions[6] = PickUpCheese.get(lastLoc.translate(-1, 0)); // W
            actions[7] = PickUpCheese.get(lastLoc.translate(-1, 1)); // NW
            actions[8] = PickUpCheese.get(lastLoc.translate(0, 0)); // C
        }

        int[] weights = new int[COLLECTABLE_LOCATIONS + MOVE_CHOICES];
        MapLocation[] cheeseLocs = nearbyCheese.getIterable();

        for (int i = nearbyCheese.size; --i >= 0;) {
            MapLocation loc = cheeseLocs[i];
            int dirOrdinal = lastLoc.directionTo(loc).ordinal();
            int lDirOrdinal = (dirOrdinal - 1) % 8;
            int rDirOrdinal = (dirOrdinal + 1) % 8;
            int distanceSq = lastLoc.distanceSquaredTo(loc);
            switch (distanceSq) {
                // If within range, swt the pick up weight
                case 0:
                case 1:
                case 2:
                    weights[dirOrdinal] = 1;
                    break;
                // Otherwise, move to the location with weights scaled by distance
                default:
                    int distWeight = Character.MAX_VALUE / distanceSq;
                    weights[dirOrdinal + COLLECTABLE_LOCATIONS] = actions[dirOrdinal + COLLECTABLE_LOCATIONS].canRun()
                            ? distWeight
                            : 0;
                    weights[lDirOrdinal + COLLECTABLE_LOCATIONS] = actions[lDirOrdinal + COLLECTABLE_LOCATIONS].canRun()
                            ? distWeight / 2
                            : 0;
                    weights[rDirOrdinal + COLLECTABLE_LOCATIONS] = actions[rDirOrdinal + COLLECTABLE_LOCATIONS].canRun()
                            ? distWeight / 2
                            : 0;
            }
        }

        return new NodeDistribution(actions, weights);
    }
}
