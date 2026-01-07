package japaya_alpha.impl;

import japaya_alpha.goals.*;

import japaya_alpha.impl.subgoals.*;
import japaya_alpha.impl.actions.*;

// Highest level goal simply just checks the type and runs the subgoal
public final class Play extends BranchingGoal {

    public Goal chooseGoal() {
        // This year, Rats can turn into Kings, so we handle that
        if (getSubgoal() == null || getSubgoal().isDone()) {
            return switch (Globals.RC.getType()) {
                case RAT_KING -> new PlayRatKing();
                case BABY_RAT -> new PlayBabyRat();
                default -> new Goalify<>(new Crash("Somehow, we are a cat"));
            };
        }
        return getSubgoal();
    }
}
