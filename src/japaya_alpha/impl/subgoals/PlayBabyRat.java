package japaya_alpha.impl.subgoals;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

// Placeholder code for the baby rat
public final class PlayBabyRat extends ComplexGoal {

    // We are only done if our type changes
    public boolean isDoneImpl() {
        return Globals.RC.getType() != UnitType.BABY_RAT;
    }

    // Simple end turn stub implementation
    protected void runImpl() {
        Goal subgoal = getSubgoal();
        if (subgoal == null || subgoal.isDone()) {
            setSubgoal(new Explore());
        }
    }
}
