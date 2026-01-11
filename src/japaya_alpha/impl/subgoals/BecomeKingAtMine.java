package japaya_alpha.impl.subgoals;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;
import japaya_alpha.impl.actions.BecomeRatKing;

public final class BecomeKingAtMine extends ComplexGoal {

    public boolean isDoneImpl() {
        return Globals.RC.getType().equals(UnitType.RAT_KING);
    }

    protected void runImpl() throws GameActionException {
        MapLocation closestMine = Globals.getKingLocations().getClosest(Globals.RC.getLocation());

        // Go to the mine
        setSubgoalIfDifferentType(new Pathfind(closestMine));

        // Try to become a king
        if (!new BecomeRatKing().run()) {
            Globals.endTurn.run();
        }
    }

}
