package alfredo.impl.subgoals;

import battlecode.common.*;

import alfredo.goals.*;
import alfredo.impl.*;
import alfredo.impl.actions.*;

public final class BringCheeseToKing extends ComplexGoal {

    MapLocation kingLoc;

    protected boolean isDoneImpl() {
        // TODO: Do we want a threshold where we decide its not worth going to king?
        // Some sort of distance back vs cheese amount vs distance to mine?
        return Globals.RC.getRawCheese() == 0;
    }

    protected void runImpl() throws GameActionException {
        // TODO: This may cause issues, greedily picking closest king with obstacles in
        // the way will make us oscillate
        MapLocation closest = Globals.getKingLocations().getClosest(Globals.RC.getLocation());

        // If the closest king is far enough away, just become a king instead
        //
        // TODO: Be smarter than this
        if (!Globals.RC.getLocation().isWithinDistanceSquared(closest, 45) && new BecomeRatKing().run()) {
            return;
        }

        // Pathfind to the closest king
        if (!closest.equals(kingLoc)) {
            kingLoc = closest;
            setSubgoal(new Pathfind(kingLoc));
        }

        // TODO: Pick up cheese on the way back to the king

        // Try to transfer cheese to king
        new TransferCheese(closest, Globals.RC.getRawCheese()).run();
    }
}
