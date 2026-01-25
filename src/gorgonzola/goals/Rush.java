package gorgonzola.goals;

import battlecode.common.*;
import gorgonzola.util.SymmetryManager;
import gorgonzola.*;
import gorgonzola.ArrayComms.POI;

public class Rush {
    private static int numCheeseMines = 0;

    public static void evaluate(int weight, MapLocation target) throws GameActionException {
        int newNumCheeseMines = Globals.mines.get().size;
        // Check for a good choke point or cheese mine on the opponent's side of the map
        if (newNumCheeseMines > numCheeseMines && foundEnemyCheeseMine() /* || we find a lot of walls */) {
            // Logic for sending a messenger rat home
            POI stoppingPOI = new POI(POI.ID.CHEESE_MINE, Globals.mines.get().getClosest(Globals.RC.getLocation()));
            if (Globals.pointsOfInterest.get().put(stoppingPOI)) {
                SqueakComms.squeakNewPOIMessage(stoppingPOI);

                BabyRat.rushStoppingPOI = stoppingPOI;
                return;
            }
        } else if (newNumCheeseMines > numCheeseMines && newNumCheeseMines > 1) {
            // Logic for sending a messenger rat home
            POI cheeseMine = new POI(POI.ID.CHEESE_MINE, Globals.mines.get().getClosest(Globals.RC.getLocation()));
            if (Globals.pointsOfInterest.get().put(cheeseMine)) {
                SqueakComms.squeakNewPOIMessage(cheeseMine);
            }
        }

        // If we moved, check if we need to update our target
        BugNavGoal.evaluate(weight, target);
    }

    private static boolean foundEnemyCheeseMine() throws GameActionException {
        MapLocation close = Globals.mines.get().getClosest(Globals.RC.getLocation());
        boolean mine1 = Globals.mines.get().loc1 != null
                && SymmetryManager.isSymmetric(close, Globals.mines.get().loc1);
        if (mine1)
            return true;
        boolean mine2 = Globals.mines.get().loc2 != null
                && SymmetryManager.isSymmetric(close, Globals.mines.get().loc2);
        if (mine2)
            return true;
        boolean mine3 = Globals.mines.get().loc3 != null
                && SymmetryManager.isSymmetric(close, Globals.mines.get().loc3);
        if (mine3)
            return true;
        boolean mine4 = Globals.mines.get().loc4 != null
                && SymmetryManager.isSymmetric(close, Globals.mines.get().loc4);
        if (mine4)
            return true;
        boolean mine5 = Globals.mines.get().loc5 != null
                && SymmetryManager.isSymmetric(close, Globals.mines.get().loc5);
        if (mine5)
            return true;
        boolean mine6 = Globals.mines.get().loc6 != null
                && SymmetryManager.isSymmetric(close, Globals.mines.get().loc6);
        if (mine6)
            return true;
        boolean mine7 = Globals.mines.get().loc7 != null
                && SymmetryManager.isSymmetric(close, Globals.mines.get().loc7);
        if (mine7)
            return true;
        boolean mine8 = Globals.mines.get().loc8 != null
                && SymmetryManager.isSymmetric(close, Globals.mines.get().loc8);
        if (mine8)
            return true;
        boolean mine9 = Globals.mines.get().loc9 != null
                && SymmetryManager.isSymmetric(close, Globals.mines.get().loc9);
        if (mine9)
            return true;
        boolean mine10 = Globals.mines.get().loc10 != null
                && SymmetryManager.isSymmetric(close, Globals.mines.get().loc10);
        if (mine10)
            return true;

        return false;
    }
}
