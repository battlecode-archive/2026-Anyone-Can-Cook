package ditalini.control.goals;

import ditalini.control.*;
import ditalini.impl.*;
import ditalini.util.Debugger;
import ditalini.util.SymmetryManager;
import battlecode.common.*;

//This goal literally only exists so it can update the SymmetryManager target before calling PathfindMove
public class ExploreRush extends Goal {

    public static final ExploreRush EXPLORE = new ExploreRush();

    public MapLocation target = null;

    private MapLocation myLoc = null;

    public MapLocation getTarget() {
        if (target == null || myLoc == null || myLoc != Globals.RC.getLocation()) {
            target = SymmetryManager.getBestExpectedTarget();
        }
        Debugger.info("RETURNING " + target);
        return target;
    }

    @Override
    public NodeDistribution getSubNodes() {
        // For now, make all of the rats rush the same location
        // We want all of our rats to attack together
        target = getTarget();

        if (target == null) {
            return NodeDistribution.EMPTY;
        }

        return new NodeDistribution(new PathfindMove(target), 1);
    }
}
