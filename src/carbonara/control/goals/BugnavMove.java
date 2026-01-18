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

    private Direction cacheDir = null;
    private MapLocation cacheLoc = null;

    public BugnavMove(MapLocation target) {
        this.target = target;
    }

    public Direction getMove() {
        if (cacheDir == null || cacheDir == Direction.CENTER || Globals.RC.getLocation() != cacheLoc) {
            cacheLoc = Globals.RC.getLocation();
            cacheDir = Globals.BUGNAV.directionTo(target);
        }
        return cacheDir;
    }

    public NodeDistribution getSubNodes() {
        Direction goalDir = getMove();
        if (goalDir == null) {
            return NodeDistribution.EMPTY;
        }

        Move c = Move.get(goalDir);
        Move l = Move.get(goalDir.rotateLeft());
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
