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
        // FIXME: We will bytecode overflow if we are movement ready, but bugnav tries
        // to move us to a place a robot is standing
        if (!Globals.RC.isMovementReady()) {
            Globals.endTurn.run();
        }
        Globals.BUG_NAV.moveTo(target);

        // If we can still move here, it means we got stuck. Try digging some dirt
        // TODO: Maybe incorporate this into bugnav instead?
        //
        // TODO: This takes action cooldown, consider this vs attacking? I suppose if
        // enemies around, we wouldn't be in pathfinding goal
        new RemoveDirt(Globals.RC.adjacentLocation(Globals.RC.getDirection())).run();
    }
}
