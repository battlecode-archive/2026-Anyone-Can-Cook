package fettuccine.goals;

import battlecode.common.*;

import fettuccine.*;
import fettuccine.util.*;

public class BabyRat {

    private static MapLocation target = null;
    private static MapLocation lastLoc = null;

    public static void evaluate(int weight) throws GameActionException {
        // If we are being carried, do nothing (maybe squeak)
        if (Globals.RC.isBeingCarried()) {
            // Being carried can result in some bugs in other actions
            return;
        }

        MapLocation closestAllyKing = Globals.allyRatKings.get().getClosest(Globals.RC.getLocation());
        int rawCheese = Globals.RC.getRawCheese();

        // If we can transfer cheese to our king, do it
        if (rawCheese > 0 && Globals.RC.canTransferCheese(closestAllyKing, rawCheese)) {
            Actions.transferCheese(closestAllyKing, rawCheese);
        }

        // If we have enough cheese, head back to our rat king
        if (Globals.RC.getRawCheese() > 30) {
            BugNavGoal.evaluate(weight, closestAllyKing);
            System.out.println(">>>>> FULL OF CHEESE, GOING BACK TO KING AT " + closestAllyKing);
        }

        // If we know about an enemy baby rat, fight it
        if (Globals.nearbyEnemies.get().getNum() > 0) {
            FightBabyRat.evaluate(weight);
            return;
        }

        // Look for cheese mine / collect cheese around it
        if (!Globals.mines.get().isEmpty()) {
            CollectCheese.evaluate(weight / 5);
            return;
        }

        // Look for a rush target
        if (Globals.RC.getLocation() != lastLoc) {
            target = SymmetryManager.getBestExpectedTarget();
        }
        Rush.evaluate(weight, target);

        // This is just for the case that we are holding an enemy rat
        if (Attack.canAttack()) {
            Attack.evaluate(weight);
        }
    }
}
