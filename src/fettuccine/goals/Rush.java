package fettuccine.goals;

import battlecode.common.*;

import fettuccine.*;

public class Rush {

    public static void evaluate(int weight, MapLocation target) throws GameActionException {
        // If we know about a cat, avoid it
        if (!Globals.cats.get().isEmpty()) {
            AvoidCat.evaluate(weight);
            // Fallthrough, we still want to get to a king
        }

        // If we know about an enemy rat king, fight it
        if (!Globals.enemyRatKings.get().isEmpty()) {
            FightRatKing.evaluate(weight);
            return;
        }

        // If we moved, check if we need to update our target
        BugNavGoal.evaluate(weight, target);
    }
}
