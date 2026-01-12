package japaya_alpha.impl.subgoals;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

// Placeholder code for the baby rat
public final class PlayBabyRat extends ComplexGoal {

    public PlayBabyRat() {
        // setSubgoal(new FetchCheese());
        //
        if (Globals.RC.getRoundNum() < 5) {
            setSubgoal(new FetchCat());
        } else {
            setSubgoal(new RushKing());
        }
    }

    // We are only done if our type changes
    public boolean isDoneImpl() {
        return Globals.RC.getType() != UnitType.BABY_RAT;
    }

    // Simple end turn stub implementation
    protected void runImpl() throws GameActionException {
        // if (getSubgoal().isDone()) {
        // setSubgoal(new FetchCheese());
        // }
    }
}
