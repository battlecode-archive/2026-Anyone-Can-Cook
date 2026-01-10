package japaya_alpha.impl;

import battlecode.common.GameActionException;
import japaya_alpha.goals.*;

import japaya_alpha.impl.subgoals.*;
import japaya_alpha.impl.actions.*;

// Highest level goal simply just checks the type and runs the subgoal
public final class Play extends ComplexGoal {

    public Play() {
        setSubgoal(getTypeGoal());
    }

    protected boolean isDoneImpl() {
        return false;
    }

    private static Goal getTypeGoal() {
        return switch (Globals.RC.getType()) {
            case RAT_KING -> new PlayRatKing();
            case BABY_RAT -> new PlayBabyRat();
            default -> new Goalify<>(new Crash("Somehow, we are a cat"));
        };
    }

    public void runImpl() throws GameActionException {
        // This year, Rats can turn into Kings, so we handle that
        if (getSubgoal().isDone()) {
            setSubgoal(getTypeGoal());
        }
    }
}
