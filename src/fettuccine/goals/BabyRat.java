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
    public static POI targetPOI = null;

    public static POI rushStoppingPOI = null;

    // Stores the POI and Role we had before we got switched to messenger
    public static POI preMessagePOI = null;
    public static RatRole preMessageRole = null;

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

        // If we know about an enemy baby rat, fight it
        if (Globals.nearbyEnemies.get().getNearestDist(Direction.CENTER) <= 4) {
            FightBabyRat.evaluate(weight);
            return;
        }

        // If we know about a cat, avoid it
        if (!Globals.cats.get().isEmpty()) {
            MapLocation closestCat = Globals.cats.get().getClosest(Globals.RC.getLocation());
            if (Globals.RC.getRoundNum() - Globals.cats.get().getLastUpdate(closestCat) < 10) {
                AvoidCat.evaluate(weight);
            }
        }

        // If we know about an enemy rat king, fight it
        if (!Globals.enemyRatKings.get().isEmpty()) {
            FightRatKing.evaluate(weight);
            return;
        }

        switch (role) {
            case RatRole.ARMY:
                POI poi = ArrayComms.readPOI(0);
                Globals.RC.setIndicatorString("ARMY POI: " + poi.loc);
                if (poi == null) {
                    // FIXME: remove resign
                    System.out.println("POI at index 0 is NULL. RESIGNING");
                    Globals.RC.resign();
                    return;
                }
                switch (poi.id) {
                    case POI.ID.EMPTY:
                        // Uh oh
                        // FIXME: remove resign
                        System.out.println("POI at index 0 is EMPTY. RESIGNING");
                        Globals.RC.resign();
                        break;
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
                } else if (FastMath.chebyshevDistance(Globals.RC.getLocation(), targetPOI.loc) > 5) {
                    // Move to cheese mine
                    BugNavGoal.evaluate(weight, targetPOI.loc);
                } else {
                    // Look for cheese mine / collect cheese around it
                    CollectCheese.evaluate(weight / 5);
                }
                break;

            case RatRole.EXPLORE_CHEESE:
                // Note: a rat is initialized to be an EXPLORE_CHEESE rat if it's init POI is
                // POI.ID.ALLY_KING
                Globals.RC.setIndicatorString("I AM A CHEESE RAT");
                ExploreCheese.evaluate(weight);
                break;

            case RatRole.EXPLORE_POI:

                break;

            case RatRole.MESSENGER:
                if (Globals.currentMessage == null) {
                    // TODO: figure out why currentMessage is null occasionally
                    if (preMessageRole != null) {
                        role = preMessageRole;
                        targetPOI = preMessagePOI;
                    } else {
                        role = RatRole.ARMY;
                    }
                    break;
                }
                Globals.RC.setIndicatorString("Messenger message: " + Globals.currentMessage.loc);
                BugNavGoal.evaluate(weight, closestAllyKing);

                if (Globals.RC.getLocation()
                        .distanceSquaredTo(closestAllyKing) <= GameConstants.SQUEAK_RADIUS_SQUARED) {
                    SqueakComms.squeakNewPOIMessage(Globals.currentMessage);
                    Globals.currentMessage = null;
                    role = preMessageRole;
                    targetPOI = preMessagePOI;
                }
                break;
        }

        // This is just for the case that we are holding an enemy rat
        if (Attack.canAttack()) {
            Attack.evaluate(weight);
        }
    }
}
