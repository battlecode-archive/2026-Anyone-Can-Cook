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

    //@Justin idk how to make this visible to its parent node (PathfindMove)
    //lmk if this is the correct way of doing it
    public Direction chosenMoveDirection = Direction.CENTER;

    public GreedyMove(MapLocation target) {
        this.target = target;
    }

    public NodeDistribution getSubNodes() {
        Direction goalDir = Globals.RC.getLocation().directionTo(target);

        Move l = Move.get(goalDir.rotateLeft());
        Move c = Move.get(goalDir);
        Move r = Move.get(goalDir.rotateRight());

        if (c.canRun()) {
            NodeDistribution n = new NodeDistribution(c);
            n.weights[0] = 1.0;
            chosenMoveDirection = goalDir;
            return n;
        }
        if (r.canRun()) {
            NodeDistribution n = new NodeDistribution(r);
            chosenMoveDirection = goalDir.rotateRight();
            n.weights[0] = 1.0;
            return n;
        }
        if (l.canRun()) {
            NodeDistribution n = new NodeDistribution(l);
            n.weights[0] = 1.0;
            chosenMoveDirection = goalDir.rotateLeft();
            return n;
        }
        NodeDistribution n = new NodeDistribution(Move.get(Direction.CENTER));
        n.weights[0] = 1.0;
        return n;
    }
}
