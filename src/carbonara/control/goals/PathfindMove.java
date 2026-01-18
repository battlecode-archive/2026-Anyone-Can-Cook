package carbonara.control.goals;

import battlecode.common.*;

import carbonara.control.actions.*;
import carbonara.control.*;
import carbonara.impl.*;
import carbonara.util.*;

/**
 * PathfindMove is a wrapper class for whatever pathfinding algo we want to use
 * That way, all our goals can just call PathfindMove, and we only have to
 * change 1 file to change the pathfinding of our bot
 * Additionally, it will come backed in with alternative move directions
 */
public class PathfindMove extends Goal {

    private static final LocToIntMap targetIndices = new LocToIntMap();

    public static PathfindMove get(MapLocation loc) {
        int index = targetIndices.get(loc);
        if (index == -1) {
            PathfindMove pathfindMove = new PathfindMove(loc);
            index = targetIndices.put(loc, pathfindMove.ID);
            return pathfindMove;
        }
        return (PathfindMove) Node.Pool.get(index);
    }

    private final MapLocation target;

    public PathfindMove(MapLocation target) {
        this.target = target;
    }

    @Override
    public NodeDistribution getSubNodes() {
        return BugnavMove.get(target).getSubNodes();

        /*
        // TO IMPLEMENT A DIFFERENT PATHFINDING ALGORITHM:
        // replace the type of pathfindingMove with one of your making
        // requirements:
        // - it must have a Direction getMove() function
        BugnavMove pathfindingMove = BugnavMove.get(target);

        Direction pathfindingDirection = pathfindingMove.getMove();
        if (pathfindingDirection == null) {
            // If pathfinding direction returns null, we return a NoOp
            return NodeDistribution.EMPTY;
        }

        Direction diagonalRight = pathfindingDirection.rotateRight();
        Direction diagonalLeft = pathfindingDirection.rotateLeft();
        boolean canMoveDiagonallyRight = Move.get(diagonalRight).canRun();
        boolean canMoveDiagonallyLeft = Move.get(diagonalLeft).canRun();

        if (pathfindingDirection == Direction.CENTER || (!canMoveDiagonallyRight && !canMoveDiagonallyLeft)) {
            return new NodeDistribution(pathfindingMove, 1);
        }
        if (canMoveDiagonallyRight && !canMoveDiagonallyLeft) {
            return new NodeDistribution(new Node[] { pathfindingMove, Move.get(diagonalRight) },
                    new int[] { 2, 1 });
        }
        if (!canMoveDiagonallyRight && canMoveDiagonallyLeft) {
            return new NodeDistribution(new Node[] { pathfindingMove, Move.get(diagonalLeft) },
                    new int[] { 2, 1 });
        }
        return new NodeDistribution(new Node[] { pathfindingMove, Move.get(diagonalRight), Move.get(diagonalLeft) },
                new int[] { 2, 1, 1 });
        */
    }

    @Override
    protected String paramString() {
        return target.toString();
    }
}
