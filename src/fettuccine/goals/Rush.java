package fettuccine.goals;

import battlecode.common.*;
import fettuccine.util.SymmetryManager;
import fettuccine.*;
import fettuccine.ArrayComms.POI;

public class Rush {
    private static int numCheeseMines = 0;

    public static void evaluate(int weight, MapLocation target) throws GameActionException {
        int newNumCheeseMines = Globals.mines.get().size;
        if (newNumCheeseMines > numCheeseMines && newNumCheeseMines > 1) {
            // Logic for sending a messenger rat home
            POI cheeseMine = new POI(POI.ID.CHEESE_MINE, Globals.mines.get().getClosest(Globals.RC.getLocation()));
            if (Globals.pointsOfInterest.get().put(cheeseMine)) {
                SqueakComms.squeakPOIMessage(cheeseMine);
            }
        }

        // Then check for a good choke point or cheese mine on the opponent's side of
        // the map
        if (newNumCheeseMines > numCheeseMines && foundEnemyCheeseMine() /* || we find a lot of walls */) {
            // Logic for sending a messenger rat home
            POI stoppingPOI = new POI(POI.ID.CHEESE_MINE, Globals.mines.get().getClosest(Globals.RC.getLocation()));
            if (Globals.pointsOfInterest.get().put(stoppingPOI)) {
                SqueakComms.squeakPOIMessage(stoppingPOI);

                BabyRat.rushStoppingPOI = stoppingPOI;
                return;
            }
        }

        // If we moved, check if we need to update our target
        BugNavGoal.evaluate(weight, target);
    }

    private static boolean foundEnemyCheeseMine() throws GameActionException {
        if (SymmetryManager.getSym() == 0) {
            return false;
        }
        MapLocation symmetricMine = SymmetryManager
                .getSymmetric(Globals.mines.get().getClosest(Globals.RC.getLocation()));
        // If symmetricMine is in our mines data as well, return true
        return Globals.mines.get().getLastUpdate(symmetricMine) != -1;
    }
}
