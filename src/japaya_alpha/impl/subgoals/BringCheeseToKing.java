package japaya_alpha.impl.subgoals;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;
import japaya_alpha.impl.actions.TransferCheese;

public final class BringCheeseToKing extends ComplexGoal {

    MapLocation kingLoc;

    protected boolean isDoneImpl() {
        // TODO: Do we want a threshold where we decide its not worth going to king?
        // Some sort of distance back vs cheese amount vs distance to mine?
        return Globals.RC.getRawCheese() == 0;
    }

    protected void runImpl() throws GameActionException {
        // Pathfind to the closest king
        // TODO: This may cause issues, greedily picking closest king with obstacles in
        // the way will make us oscillate
        MapLocation closest = Globals.getKingLocations().getClosest(Globals.RC.getLocation());
        if (!closest.equals(kingLoc)) {
            kingLoc = closest;
            setSubgoal(new Pathfind(kingLoc));
        }

        // TODO: Pick up cheese on the way back to the king

        // Try to transfer cheese to king
        new TransferCheese(closest, Globals.RC.getRawCheese()).run();
    }
}
