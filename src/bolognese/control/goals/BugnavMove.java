package bolognese.control.goals;

import battlecode.common.*;

import bolognese.control.actions.*;
import bolognese.control.*;
import bolognese.impl.*;
import bolognese.util.*;

public class BugnavMove extends Goal {
    private static final LocToIntMap targetIndices = new LocToIntMap();

    public static BugnavMove get(MapLocation loc) {
        int index = targetIndices.get(loc);
        if (index == -1) {
            BugnavMove bugnavMove = new BugnavMove(loc);
            index = targetIndices.put(loc, bugnavMove.ID);
            return bugnavMove;
        }
        return (BugnavMove) Node.Pool.get(index);
    }

    private final MapLocation target;

    // @Justin idk how to make this visible to its parent node (PathfindMove)
    // lmk if this is the correct way of doing it
    public Direction chosenMoveDirection = null;
    public MapLocation myLoc = null;

    public BugnavMove(MapLocation target) {
        this.target = target;
    }

    public Direction getMove() {
        if (chosenMoveDirection == null || myLoc == null || myLoc != Globals.RC.getLocation()) {
            myLoc = Globals.RC.getLocation();
            chosenMoveDirection = Globals.BUGNAV.directionTo(target);
        }
        return chosenMoveDirection;
    }

    public NodeDistribution getSubNodes() {
        Direction goalDir = getMove();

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

    // Bugnav implementation

}
