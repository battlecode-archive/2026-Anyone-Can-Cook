package japaya_alpha.impl.subgoals;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class Explore extends BranchingGoal {

    Explore() {
        setSubgoal(new Pathfind(pickExploreTarget()));
    }

    private static MapLocation pickExploreTarget() {
        int x = Globals.RANDOM.nextInt(Globals.MAP_WIDTH);
        int y = Globals.RANDOM.nextInt(Globals.MAP_HEIGHT);
        return new MapLocation(x, y);
    }

    public void runImpl() {
        if (getSubgoal().isDone()) {
            setSubgoal(new Pathfind(pickExploreTarget()));
        }
    }
}
