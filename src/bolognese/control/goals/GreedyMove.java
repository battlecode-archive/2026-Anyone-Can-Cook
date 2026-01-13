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
            index = targetIndices.put(loc, Node.Pool.put(new GreedyMove(loc)));
        }
        return (GreedyMove) Node.Pool.get(index);
    }

    private final MapLocation target;

    private final NodeDistribution moves = new NodeDistribution(new Move[3]);

    public GreedyMove(MapLocation target) {
        this.target = target;
    }

    public NodeDistribution getSubNodes() {
        Direction goalDir = Globals.RC.getLocation().directionTo(target);

        Move l = Move.get(goalDir.rotateLeft());
        Move c = Move.get(goalDir);
        Move r = Move.get(goalDir.rotateRight());

        moves.values[0] = l;
        moves.values[1] = c;
        moves.values[2] = r;

        moves.weights[0] = l.canRun() ? 1 : 0;
        moves.weights[1] = c.canRun() ? 1 : 0;
        moves.weights[2] = r.canRun() ? 1 : 0;

        return moves;
    }
}
