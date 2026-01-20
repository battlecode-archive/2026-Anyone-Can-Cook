package fettuccine.goals;

import battlecode.common.*;

import fettuccine.*;

public class RatKing {
    public static void evaluate(int weight) throws GameActionException {
        // Spawn rats if we either have less than 16, or we see an enemy
        if (Globals.getCurrentNumRats() < 16
                || Globals.nearbyAllies.get().getNum() < Globals.nearbyEnemies.get().getNum()) {
            SpawnRat.evaluate(weight);
        }

        // Run away from cats
        AvoidCat.evaluate(weight);

        // Collect cheese
        CollectCheese.evaluate(weight);

        // Try to pathfind towards cheese mines if we have been told about one
        //
        // This avoids having our king run around, we wait until a baby rat comes
        // back and reports a cheese mine to us
        if (!Globals.mines.get().isEmpty() && Globals.nearbyEnemies.get().getNum() == 0) {
            BugNavGoal.evaluate(weight, Globals.mines.get().getClosest(Globals.RC.getLocation()));
        }
    }
}
