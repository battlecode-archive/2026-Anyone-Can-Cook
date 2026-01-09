package japaya_alpha.impl.subgoals;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;
import japaya_alpha.impl.actions.*;
import japaya_alpha.util.FastSpatialStorage;

public final class CollectNearbyCheese extends LeafGoal {

    public boolean isDone() {
        return Globals.getNearbyCheese().isEmpty();
    }

    protected void runImpl() throws GameActionException {
        // Get the nearby cheese
        FastSpatialStorage nearbyCheese = Globals.getNearbyCheese();
        if (nearbyCheese.isEmpty()) {
            return;
        }

        // Try to pick up the closest cheese
        MapLocation closestCheese = nearbyCheese.getClosest(Globals.RC.getLocation());

        // If we are too far, move closer
        if (!Globals.RC.getLocation().isWithinDistanceSquared(closestCheese,
                GameConstants.CHEESE_PICK_UP_RADIUS_SQUARED)) {
            Globals.BUG_NAV.moveTo(closestCheese);
        }

        // Try to pick up the cheese
        if (!new PickUpCheese(closestCheese).run()) {
            // If we couldn't, end our turn
            Globals.endTurn.run();
        }
    }
}
