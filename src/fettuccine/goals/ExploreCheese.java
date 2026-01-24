package fettuccine.goals;

import battlecode.common.*;
import fettuccine.*;
import fettuccine.data.CheeseMineInfo;
import fettuccine.util.FastMath;

public class ExploreCheese {
    public static MapLocation exploreLoc = null;
    public static int exploreRoundStart = 0;

    public static void evaluate(int weight) throws GameActionException {
        // First, determine if we know a location of a cheese mine that isn't in the
        // global array:
        MapLocation mineNotInComms = getCheeseMineNotInGlobalArray();
        if (mineNotInComms != null) {
            // If we do, move to the nearest king so we can squeak that information
            MapLocation closestAllyKing = Globals.allyRatKings.get().getClosest(Globals.RC.getLocation());
            if (Globals.RC.getLocation()
                    .distanceSquaredTo(closestAllyKing) <= GameConstants.SQUEAK_RADIUS_SQUARED) {
                SqueakComms.squeakMineAbsolute(mineNotInComms);
                Globals.RC.setIndicatorString("[EXPLORE CHEESE] Close to king. Squeaking "+mineNotInComms);
            }else{
                BugNavGoal.evaluate(weight, closestAllyKing);
                Globals.RC.setIndicatorString("[EXPLORE CHEESE] Moving to king so we can squeak "+mineNotInComms);
            }
        } else {
            // If we don't, explore a random map location

            // Reset explore loc if we make it to the location, or we hit 60 rounds without reaching the location (to prevent locking up)
            if(exploreLoc==null || Globals.RC.getRoundNum()-exploreRoundStart>60 || Globals.RC.getLocation().distanceSquaredTo(exploreLoc) < 5){
                exploreLoc = new MapLocation(FastMath.nextIntBounded(Globals.RC.getMapWidth()), FastMath.nextIntBounded(Globals.RC.getMapHeight()));
                exploreRoundStart = Globals.RC.getRoundNum();
            }
            BugNavGoal.evaluate(weight, exploreLoc);
            Globals.RC.setIndicatorString("[EXPLORE CHEESE] Moving to random location "+exploreLoc);
        }

    }

    public static MapLocation getCheeseMineNotInGlobalArray() throws GameActionException{
        CheeseMineInfo mines = Globals.mines.get();
        if (!mines.inComms1 && mines.loc1 != null) {
            return mines.loc1;
        }
        if (!mines.inComms2 && mines.loc2 != null) {
            return mines.loc2;
        }
        if (!mines.inComms3 && mines.loc3 != null) {
            return mines.loc3;
        }
        if (!mines.inComms4 && mines.loc4 != null) {
            return mines.loc4;
        }
        if (!mines.inComms4 && mines.loc4 != null) {
            return mines.loc4;
        }
        if (!mines.inComms5 && mines.loc5 != null) {
            return mines.loc5;
        }
        if (!mines.inComms6 && mines.loc6 != null) {
            return mines.loc6;
        }
        if (!mines.inComms7 && mines.loc7 != null) {
            return mines.loc7;
        }
        if (!mines.inComms8 && mines.loc8 != null) {
            return mines.loc8;
        }
        if (!mines.inComms9 && mines.loc9 != null) {
            return mines.loc9;
        }
        if (!mines.inComms10 && mines.loc10 != null) {
            return mines.loc10;
        }
        return null;
    }
}
