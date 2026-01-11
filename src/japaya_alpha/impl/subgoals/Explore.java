package japaya_alpha.impl.subgoals;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class Explore extends ComplexGoal {

    Explore() {
        setSubgoal(new Pathfind(pickExploreTarget()));
    }

    protected boolean isDoneImpl() {
        return false;
    }

    private static MapLocation pickExploreTarget() {
        int x = Globals.FASTMATH.nextIntBounded(Globals.RC.getMapWidth());
        int y = Globals.FASTMATH.nextIntBounded(Globals.RC.getMapHeight());
        return new MapLocation(x, y);
    }

    public void runImpl() {
        if (getSubgoal().isDone()) {
            setSubgoal(new Pathfind(pickExploreTarget()));
        }
    }
}
