package fettuccine.goals;

import battlecode.common.*;

import fettuccine.*;
import fettuccine.ArrayComms.POI;
import fettuccine.util.*;

public class BabyRat {

    public enum RatRole {
        ARMY,
        CHEESE,
        EXPLORE_CHEESE,
        EXPLORE_POI,
        MESSENGER
    }

    public static RatRole role = RatRole.ARMY;

    public static POI rushStoppingPOI = null;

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

        switch (role) {
            case RatRole.ARMY:
                POI poi = ArrayComms.readPOI(0);
                switch (poi.id) {
                    case POI.ID.RUSH:
                        // Rush logic
                        if (rushStoppingPOI == null) {
                            // Note: poi.loc evaluates to SymmetryManager.getBestExpectedTarget() in readPOI
                            Rush.evaluate(weight, poi.loc);
                            break;
                        }
                        // If we've found a rush-stopping poi, we don't rush
                        // Note that this might occur before info makes it back to the SharedArray, so
                        // putting this in the RUSH logic is necessary
                        BugNavGoal.evaluate(weight, rushStoppingPOI.loc);
                        break;
                    default:
                        // All other logic: move to poi
                        BugNavGoal.evaluate(weight, poi.loc);
                        // TODO: have logic for singling out robots to make EXPLORE_POI (only when we
                        // have robots to spare)
                        break;
                }
                break;

            case RatRole.CHEESE:
                // If we have enough cheese, head back to our rat king
                if (Globals.RC.getRawCheese() >= 20) {
                    BugNavGoal.evaluate(weight, closestAllyKing);
                }

                // Look for cheese mine / collect cheese around it
                if (!Globals.mines.get().isEmpty()) {
                    CollectCheese.evaluate(weight / 5);
                    return;
                }
                break;

            case RatRole.EXPLORE_CHEESE:

                break;

            case RatRole.EXPLORE_POI:

                break;

            case RatRole.MESSENGER:
                BugNavGoal.evaluate(weight, closestAllyKing);

                // TODO: squeak the message
                break;
        }
        Rush.evaluate(weight, target);

        // This is just for the case that we are holding an enemy rat
        if (Attack.canAttack()) {
            Attack.evaluate(weight);
        }
    }
}
