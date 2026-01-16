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
     * NOTE: ASSUMES WE CAN SPAWN A RAT IN ONE OF THE LOCATIONS
     *
     * TODO: Rewrite this, they changed king spawning
     */
    public NodeDistribution getSubNodes() {
        // If we cannot spawn a rat, give up early
        if (!Globals.RC.isActionReady() || Globals.RC.getGlobalCheese() < Globals.RC.getCurrentRatCost()) {
            return NodeDistribution.EMPTY;
        }
        NodeDistribution retDist = new NodeDistribution();

        MapLocation loc = Globals.RC.getLocation();

        BuildRat builder = BuildRat.get(loc.translate(-1, 3));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }
        builder = BuildRat.get(loc.translate(0, 3));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }
        builder = BuildRat.get(loc.translate(1, 3));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }

        builder = BuildRat.get(loc.translate(-2, 2));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }
        builder = BuildRat.get(loc.translate(-1, 2));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }
        builder = BuildRat.get(loc.translate(0, 2));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }
        builder = BuildRat.get(loc.translate(1, 2));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }
        builder = BuildRat.get(loc.translate(2, 2));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }

        builder = BuildRat.get(loc.translate(-3, 1));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }
        builder = BuildRat.get(loc.translate(-2, 1));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }
        builder = BuildRat.get(loc.translate(2, 1));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }
        builder = BuildRat.get(loc.translate(3, 1));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }

        builder = BuildRat.get(loc.translate(-3, 0));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }
        builder = BuildRat.get(loc.translate(-2, 0));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }
        builder = BuildRat.get(loc.translate(2, 0));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }
        builder = BuildRat.get(loc.translate(3, 0));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }

        builder = BuildRat.get(loc.translate(-3, -1));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }
        builder = BuildRat.get(loc.translate(-2, -1));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }
        builder = BuildRat.get(loc.translate(2, -1));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }
        builder = BuildRat.get(loc.translate(3, -1));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }

        builder = BuildRat.get(loc.translate(-2, -2));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }
        builder = BuildRat.get(loc.translate(-1, -2));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }
        builder = BuildRat.get(loc.translate(0, -2));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }
        builder = BuildRat.get(loc.translate(1, -2));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }
        builder = BuildRat.get(loc.translate(2, -2));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }

        builder = BuildRat.get(loc.translate(-1, -3));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }
        builder = BuildRat.get(loc.translate(0, -3));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }
        builder = BuildRat.get(loc.translate(1, -3));
        if (builder.canRun()) {
            retDist.putOrGet(builder.ID, 1);
        }

        return retDist;
    }
}
