package gorgonzola.goals;

import battlecode.common.*;
import gorgonzola.*;
import gorgonzola.data.CheeseMineInfo;
import gorgonzola.util.FastMath;

public class ExploreCheese {
    public static MapLocation exploreLoc = null;
    public static int exploreRoundStart = 0;

    public static void evaluate(int weight) throws GameActionException {
        // First, determine if we know a location of a cheese mine that isn't in the
        // global array:
        MapLocation mineNotInComms = getCheeseMineNotSaturated();
        if (mineNotInComms != null) {
            // If we do, move to the nearest king so we can squeak that information
            BabyRat.cheeseMineAssignment = mineNotInComms;
        } else {
            // If we don't, explore a random map location

            // Reset explore loc if we make it to the location, or we hit 60 rounds without
            // reaching the location (to prevent locking up)
            if (exploreLoc == null || Globals.RC.getRoundNum() - exploreRoundStart > 60
                    || Globals.RC.getLocation().distanceSquaredTo(exploreLoc) < 5) {
                exploreLoc = new MapLocation(FastMath.nextIntBounded(Globals.RC.getMapWidth()),
                        FastMath.nextIntBounded(Globals.RC.getMapHeight()));
                exploreRoundStart = Globals.RC.getRoundNum();
            }
            BugNavGoal.evaluate(weight, exploreLoc);
            Globals.RC.setIndicatorString("[EXPLORE CHEESE] Moving to random location " + exploreLoc);
        }

    }

    public static MapLocation getCheeseMineNotSaturated() throws GameActionException {
        CheeseMineInfo mines = Globals.mines.get();
        int round = Globals.RC.getRoundNum();
        if (mines.loc1 != null && ArrayComms.getCheeseMineLastUpdate(mines.loc1) + Globals.SATURATION_TIMER < round) {
            return mines.loc1;
        }
        if (mines.loc2 != null && ArrayComms.getCheeseMineLastUpdate(mines.loc2) + Globals.SATURATION_TIMER < round) {
            return mines.loc2;
        }
        if (mines.loc3 != null && ArrayComms.getCheeseMineLastUpdate(mines.loc3) + Globals.SATURATION_TIMER < round) {
            return mines.loc3;
        }
        if (mines.loc4 != null && ArrayComms.getCheeseMineLastUpdate(mines.loc4) + Globals.SATURATION_TIMER < round) {
            return mines.loc4;
        }
        if (mines.loc5 != null && ArrayComms.getCheeseMineLastUpdate(mines.loc5) + Globals.SATURATION_TIMER < round) {
            return mines.loc5;
        }
        if (mines.loc6 != null && ArrayComms.getCheeseMineLastUpdate(mines.loc6) + Globals.SATURATION_TIMER < round) {
            return mines.loc6;
        }
        if (mines.loc7 != null && ArrayComms.getCheeseMineLastUpdate(mines.loc7) + Globals.SATURATION_TIMER < round) {
            return mines.loc7;
        }
        if (mines.loc8 != null && ArrayComms.getCheeseMineLastUpdate(mines.loc8) + Globals.SATURATION_TIMER < round) {
            return mines.loc8;
        }
        if (mines.loc9 != null && ArrayComms.getCheeseMineLastUpdate(mines.loc9) + Globals.SATURATION_TIMER < round) {
            return mines.loc9;
        }
        if (mines.loc10 != null && ArrayComms.getCheeseMineLastUpdate(mines.loc10) + Globals.SATURATION_TIMER < round) {
            return mines.loc10;
        }
        return null;
    }
}
