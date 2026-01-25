package gorgonzola.goals;

import battlecode.common.*;

import gorgonzola.*;
import gorgonzola.util.*;

public class BabyRat {
    public static MapLocation cheeseMineAssignment = null;
    public static MapLocation lastMineAssignment = null;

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
        if ( Globals.nearbyEnemies.get().getNearestDist(Direction.CENTER) <= 4) {
            Globals.RC.setIndicatorString("Fight fight fight");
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

        // If we hear a squeak from an enemy, move towards it
        if (Globals.RC.getHealth() > FightBabyRat.HURT_HP && Globals.nearbyEnemies.get().heardEnemy != null) {
            Globals.RC.setIndicatorString("Moving to help heard enemy " + Globals.nearbyEnemies.get().heardEnemy);
            BugNavGoal.evaluate(weight, Globals.nearbyEnemies.get().heardEnemy);
            return;
        }

        // Check if we should help our king
        MapLocation kingInDanger = ArrayComms.getClosestKingInDanger();
        if (kingInDanger != null) {
            if (Globals.RC.getID() % 5 == 0) {
                BugNavGoal.evaluate(weight, kingInDanger);
            }
        }

        CollectCheese.evaluate(weight / 5);

        if (cheeseMineAssignment != null) {
            // If we have enough cheese, head back to our rat king
            if (Globals.RC.getRawCheese() >= 20) {
                Globals.RC.setIndicatorString("Bringing cheese back to king " + closestAllyKing);
                BugNavGoal.evaluate(weight, closestAllyKing);
            } else {
                // Only squeak this every other round to avoid drowning out
                if (Globals.RC.getRoundNum() % 2 == 0) {
                    SqueakComms.squeakMineAssignment(cheeseMineAssignment);
                }
                if (FastMath.chebyshevDistance(Globals.RC.getLocation(), cheeseMineAssignment) > 5) {
                    // Move to cheese mine
                    Globals.RC.setIndicatorString("Moving to mine " + cheeseMineAssignment);
                    BugNavGoal.evaluate(weight, cheeseMineAssignment);
                } else {
                    Globals.RC.setIndicatorString("Collecting cheese " + cheeseMineAssignment);
                    // Look for cheese mine / collect cheese around it
                    CollectCheese.evaluate(weight / 5);
                }
            }
        } else {
            ExploreCheese.evaluate(weight);
        }

        // This is just for the case that we are holding an enemy rat
        if (Attack.canAttack()) {
            Attack.evaluate(weight);
        }
    }
}
