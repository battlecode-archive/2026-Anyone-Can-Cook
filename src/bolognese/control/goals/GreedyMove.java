package bolognese.control.goals;

import battlecode.common.*;

import bolognese.control.actions.*;
import bolognese.control.*;
import bolognese.impl.*;
import bolognese.util.*;

public class GreedyMove extends Goal {

    private static final LocToIntMap targetIndices = new LocToIntMap();

    public static GreedyMove get(MapLocation loc) {
        int index = targetIndices.get(loc);
        if (index == -1) {
            GreedyMove greedyMove = new GreedyMove(loc);
            index = targetIndices.put(loc, greedyMove.ID);
            return greedyMove;
        }
        return (GreedyMove) Node.Pool.get(index);
    }

    private final MapLocation target;

    public GreedyMove(MapLocation target) {
        this.target = target;
    }

    public Direction getMove() {
        return Globals.RC.getLocation().directionTo(target);
    }

    public NodeDistribution getSubNodes() {
        Direction goalDir = getMove();
        if (goalDir == Direction.CENTER) {
            return new NodeDistribution(Move.get(goalDir), 1);
        }

        Move l = Move.get(goalDir.rotateLeft());
        Move c = Move.get(goalDir);
        Move r = Move.get(goalDir.rotateRight());

        if (c.canRun()) {
            return new NodeDistribution(c, 1);
        }
        if (r.canRun()) {
            return new NodeDistribution(r, 1);
        }
        if (l.canRun()) {
            return new NodeDistribution(l, 1);
        }
        return NodeDistribution.EMPTY;
    }

    @Override
    protected String paramString() {
        return target.toString();
    }
}
