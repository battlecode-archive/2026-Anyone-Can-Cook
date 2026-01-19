package fettuccine.goals;

import fettuccine.util.SymmetryManager;
import battlecode.common.*;

import fettuccine.*;

public class Rush {

    private static MapLocation target = null;
    private static MapLocation lastLoc = null;

    public static void evaluate(int weight) throws GameActionException {
        // If we know about an enemy baby rat, fight it
        

        // If we know about an enemy rat king, fight it
        if (!Globals.enemyRatKings.get().isEmpty()) {
            Globals.RC.setIndicatorString("Fighting rat king");
            FightRatKing.evaluate(weight);
            return;
        }

        // If we moved, check if we need to update our target
        if (Globals.RC.getLocation() != lastLoc) {
            target = SymmetryManager.getBestExpectedTarget();
        }

        BugNavGoal.evaluate(weight, target);
    }
}
