package japaya_alpha.impl.subgoals;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class NearCheeseMine extends LeafGoal {

    private final MapLocation cheeseMineLoc;

    NearCheeseMine(MapLocation loc) {
        cheeseMineLoc = loc;
    }

    // TODO: This is used in GetCheese as well, move to central location?
    public boolean isDone() {
        return !Globals.RC.getLocation().isWithinDistanceSquared(cheeseMineLoc,
                GameConstants.SQ_CHEESE_SPAWN_RADIUS * GameConstants.SQ_CHEESE_SPAWN_RADIUS);
    }

    protected void runImpl() throws GameActionException {
        Globals.endTurn.run();
    }
}
