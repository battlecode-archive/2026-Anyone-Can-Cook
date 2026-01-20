package fettuccine.goals;

import battlecode.common.GameActionException;
import fettuccine.Globals;

public class BabyRat {
    public static void evaluate(int weight) throws GameActionException {
        // If we are being carried, do nothing (maybe squeak)
        if (Globals.RC.isBeingCarried()) {
            // Being carried can result in some bugs in other actions
            return;
        }

        // If we know about an enemy baby rat, fight it
        if (Globals.nearbyEnemies.get().getNum() > 0) {
            FightBabyRat.evaluate(weight);
        } else {
            Rush.evaluate(weight);

            //This is just for the case that we are holding an enemy rat
            if (Attack.canAttack()) {
                Attack.evaluate(weight);
            }
        }
    }
}
