package japaya_alpha.impl.subgoals;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class Explore extends BranchingGoal {
    public Goal chooseGoal() {
        if (getSubgoal() == null || getSubgoal().isDone()) {
            int x = Globals.RANDOM.nextInt(Globals.MAP_WIDTH);
            int y = Globals.RANDOM.nextInt(Globals.MAP_HEIGHT);
            setSubgoal(new Pathfind(new MapLocation(x, y)));
        }
        return getSubgoal();
    }
}
