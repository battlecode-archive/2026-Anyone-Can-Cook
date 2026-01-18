package bolognese.control.goals;

import battlecode.common.*;

import bolognese.control.*;
import bolognese.impl.*;
import bolognese.util.Debugger;
import bolognese.control.actions.*;

/**
 * This goal controls robot spawning
 */
public final class SpawnRat extends Goal {

    public static final SpawnRat SPAWN_RAT = new SpawnRat();

    private static final Action[] actions = new Action[16];
    private static final int[] weights = new int[16];
    private static MapLocation lastLoc = null;

    /**
     * NOTE: ASSUMES WE CAN SPAWN A RAT IN ONE OF THE LOCATIONS
     *
     * TODO: Rewrite this, they changed king spawning
     */
    public NodeDistribution getSubNodes() {
        // If we cannot spawn a rat, give up early
        if (!Globals.RC.isActionReady() || Globals.RC.getGlobalCheese() < Globals.RC.getCurrentRatCost()) {
            return NodeDistribution.EMPTY;
        }

        if (BuildRat.getCurrentNumRats() >= 8) {
            return NodeDistribution.EMPTY;
        }

        if (!Globals.RC.getLocation().equals(lastLoc)) {
            lastLoc = Globals.RC.getLocation();
            actions[0] = BuildRat.get(lastLoc.translate(-2, 2));
            actions[1] = BuildRat.get(lastLoc.translate(-1, 2));
            actions[2] = BuildRat.get(lastLoc.translate(0, 2));
            actions[3] = BuildRat.get(lastLoc.translate(1, 2));
            actions[4] = BuildRat.get(lastLoc.translate(2, 2));

            actions[5] = BuildRat.get(lastLoc.translate(-2, 1));
            actions[6] = BuildRat.get(lastLoc.translate(2, 1));

            actions[7] = BuildRat.get(lastLoc.translate(-2, 0));
            actions[8] = BuildRat.get(lastLoc.translate(2, 0));

            actions[9] = BuildRat.get(lastLoc.translate(-2, -1));
            actions[10] = BuildRat.get(lastLoc.translate(2, -1));

            actions[11] = BuildRat.get(lastLoc.translate(-2, -2));
            actions[12] = BuildRat.get(lastLoc.translate(-1, -2));
            actions[13] = BuildRat.get(lastLoc.translate(0, -2));
            actions[14] = BuildRat.get(lastLoc.translate(1, -2));
            actions[15] = BuildRat.get(lastLoc.translate(2, -2));
        }

        weights[0] = actions[0].canRun() ? 1 : 0;
        weights[1] = actions[1].canRun() ? 1 : 0;
        weights[2] = actions[2].canRun() ? 1 : 0;
        weights[3] = actions[3].canRun() ? 1 : 0;
        weights[4] = actions[4].canRun() ? 1 : 0;
        weights[5] = actions[5].canRun() ? 1 : 0;
        weights[6] = actions[6].canRun() ? 1 : 0;
        weights[7] = actions[7].canRun() ? 1 : 0;
        weights[8] = actions[8].canRun() ? 1 : 0;
        weights[9] = actions[9].canRun() ? 1 : 0;
        weights[10] = actions[10].canRun() ? 1 : 0;
        weights[11] = actions[11].canRun() ? 1 : 0;
        weights[12] = actions[12].canRun() ? 1 : 0;
        weights[13] = actions[13].canRun() ? 1 : 0;
        weights[14] = actions[14].canRun() ? 1 : 0;
        weights[15] = actions[15].canRun() ? 1 : 0;

        return new NodeDistribution(actions, weights);
    }
}
