package bolognese.control.goals;

import battlecode.common.*;

import bolognese.control.*;
import bolognese.impl.*;
import bolognese.control.actions.*;

/**
 * This goal controls robot spawning
 */
public final class SpawnRat extends Goal {

    public static final SpawnRat SPAWN_RAT = new SpawnRat();

    /**
     * The number of locations around a king that it can spawn baby rats in
     */
    private static final int SPAWNABLE_LOCATIONS = 28;

    /**
     * The internal representation of weights and actions used to create the
     * distribution
     */
    private double[] weights = new double[SPAWNABLE_LOCATIONS];
    private BuildRat[] actions = new BuildRat[SPAWNABLE_LOCATIONS];

    /**
     * The location we were at when we set the possible spawn locations
     */
    private MapLocation lastLoc = null;

    /**
     * NOTE: ASSUMES WE CAN SPAWN A RAT IN ONE OF THE 8 LOCATIONS
     */
    public NodeDistribution getSubNodes() {
        // If we cannot spawn a rat, give up early
        if (!Globals.RC.isActionReady() || Globals.RC.getGlobalCheese() < Globals.RC.getCurrentRatCost()) {
            return NodeDistribution.EMPTY;
        }
        // If we moved since our last check, we need to update the positions
        if (!Globals.RC.getLocation().equals(lastLoc)) {
            lastLoc = Globals.RC.getLocation();
            actions[0] = BuildRat.get(lastLoc.translate(-1, 3));
            actions[1] = BuildRat.get(lastLoc.translate(0, 3));
            actions[2] = BuildRat.get(lastLoc.translate(1, 3));

            actions[3] = BuildRat.get(lastLoc.translate(-2, 2));
            actions[4] = BuildRat.get(lastLoc.translate(-1, 2));
            actions[5] = BuildRat.get(lastLoc.translate(0, 2));
            actions[6] = BuildRat.get(lastLoc.translate(1, 2));
            actions[7] = BuildRat.get(lastLoc.translate(2, 2));

            actions[8] = BuildRat.get(lastLoc.translate(-3, 1));
            actions[9] = BuildRat.get(lastLoc.translate(-2, 1));
            actions[10] = BuildRat.get(lastLoc.translate(2, 1));
            actions[11] = BuildRat.get(lastLoc.translate(3, 1));

            actions[12] = BuildRat.get(lastLoc.translate(-3, 0));
            actions[13] = BuildRat.get(lastLoc.translate(-2, 0));
            actions[14] = BuildRat.get(lastLoc.translate(2, 0));
            actions[15] = BuildRat.get(lastLoc.translate(3, 0));

            actions[16] = BuildRat.get(lastLoc.translate(-3, -1));
            actions[17] = BuildRat.get(lastLoc.translate(-2, -1));
            actions[18] = BuildRat.get(lastLoc.translate(2, -1));
            actions[19] = BuildRat.get(lastLoc.translate(3, -1));

            actions[20] = BuildRat.get(lastLoc.translate(-2, -2));
            actions[21] = BuildRat.get(lastLoc.translate(-1, -2));
            actions[22] = BuildRat.get(lastLoc.translate(0, -2));
            actions[23] = BuildRat.get(lastLoc.translate(1, -2));
            actions[24] = BuildRat.get(lastLoc.translate(2, -2));

            actions[25] = BuildRat.get(lastLoc.translate(-1, -3));
            actions[26] = BuildRat.get(lastLoc.translate(0, -3));
            actions[27] = BuildRat.get(lastLoc.translate(1, -3));
        }

        for (int i = SPAWNABLE_LOCATIONS; --i >= 0;) {
            weights[i] = actions[i].canRun() ? 1 : 0;
        }

        return new NodeDistribution(actions, weights);
    }
}
