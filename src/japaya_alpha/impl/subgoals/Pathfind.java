package japaya_alpha.impl.subgoals;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;
import japaya_alpha.impl.actions.*;

public final class Pathfind extends LeafGoal {
    private final MapLocation target;

    public Pathfind(MapLocation loc) {
        target = loc;
    }

    public boolean isDone() {
        // TODO: Make this more robust, the target could be in the middle of a wall
        // clump
        return Globals.RC.getLocation().isAdjacentTo(target);
    }

    public void runImpl() throws GameActionException {
        new SetIndicatorDot(target, 255, 0, 0).runNoThrow();
        if (!Globals.RC.isMovementReady()) {
            Globals.endTurn.run();
        }
        Globals.BUG_NAV.moveTo(target);
    }
}
