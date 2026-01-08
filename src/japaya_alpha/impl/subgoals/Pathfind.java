package japaya_alpha.impl.subgoals;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;
import japaya_alpha.impl.actions.*;
import japaya_alpha.util.*;

public final class Pathfind extends LeafGoal {
    private final MapLocation target;
    private final BugNav nav = new BugNav();

    public Pathfind(MapLocation loc) {
        target = loc;
        new SetIndicatorDot(loc, 255, 0, 0).runNoThrow();
    }

    public boolean isDone() {
        // TODO: Make this more robust, the target could be in the middle of a wall
        // clump
        return Globals.RC.getLocation().isAdjacentTo(target);
    }

    public void runImpl() throws GameActionException {
        if (!Globals.RC.isMovementReady()) {
            Globals.endTurn.run();
            new SetIndicatorDot(target, 255, 0, 0).runNoThrow();
        }
        nav.moveTo(target);
    }
}
