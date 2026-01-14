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
    public Direction chosenMoveDirection = null;
    public MapLocation myLoc = null;

    public GreedyMove(MapLocation target) {
        this.target = target;
    }

    public Direction getBestDirection(){
        if (chosenMoveDirection==null || myLoc==null || myLoc!=Globals.RC.getLocation()){
            myLoc = Globals.RC.getLocation();
            chosenMoveDirection = myLoc.directionTo(target);
        }
        return chosenMoveDirection;
    }

    public NodeDistribution getSubNodes() {
        Direction goalDir = getBestDirection();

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
        return new NodeDistribution(Move.get(Direction.CENTER), 1);
    }
}
