package fettuccine.goals;

import battlecode.common.GameActionException;
import fettuccine.Globals;

public class BabyRat {
    public static void evaluate(int weight) throws GameActionException {
        // If we know about an enemy baby rat, fight it
        if (Globals.nearbyEnemies.get().getNum() > 0) {
            FightBabyRat.evaluate(weight);
        } else {
            Rush.evaluate(weight);
        }
    }
}
