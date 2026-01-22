package fettuccine.goals;

import battlecode.common.*;
import fettuccine.util.SymmetryManager;
import fettuccine.*;
import fettuccine.ArrayComms.POI;

public class Rush {
    private static int numCheeseMines = 0;

    private static int numCheeseMines = 0;

    public static void evaluate(int weight, MapLocation target) throws GameActionException {
        int newNumCheeseMines = Globals.mines.get().size;
        if (newNumCheeseMines > numCheeseMines) {
            // Logic for sending a messenger rat home

        }

        // Then check for a good choke point or cheese mine on the opponent's side of
        // the map
        if (SymmetryManager.getSym() != 0 && (newNumCheeseMines > numCheeseMines/* || we find a lot of walls */)) {
            // Logic for sending a messenger rat home

            // TODO: get a more precise location other than rc.getLocation()
            BabyRat.rushStoppingPOI = new POI(POI.ID.CHEESE_MINE, Globals.RC.getLocation());
            return;
        }
        

        // If we moved, check if we need to update our target
        BugNavGoal.evaluate(weight, target);
    }
}
