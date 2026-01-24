package fettuccine.goals;

import battlecode.common.*;

import fettuccine.*;
import fettuccine.ArrayComms.POI;
import fettuccine.util.FastMath;

public class RatKing {

    public static POI focusPOI = new POI(POI.ID.RUSH, Globals.RC.getLocation());
    public static int[] runningCheeseTotal = { 2500, 2500, 2500, 2500, 2500, 2500, 2500, 2500, 2500, 2500, 2500, 2500,
            2500, 2500, 2500, 2500, 2500, 2500, 2500, 2500 };

    private static boolean amInDanger = false;

    public static void evaluate(int weight) throws GameActionException {

        // TODO: Take this out?
        if (focusPOI == null) {
            focusPOI = new POI(POI.ID.RUSH, Globals.RC.getLocation());
        }

        if (!SpawnRat.ranThisTurn) {
            MapLocation loc = ArrayComms.checkForExpiredMiners();
            if (loc != null) {
                System.out.println("Spawning baby for mine at " + loc);
                // Make sure we actually spawn the rat
                SpawnRat.evaluate(10000, new POI(POI.ID.CHEESE_MINE, loc));
                return;
            }
        }

        updateRunningCheeseTotal();
        amInDanger = Globals.nearbyAllies.get().getNum() < Globals.nearbyEnemies.get().getNum()
                || Globals.RC.senseNearbyRobots(-1, Globals.RC.getTeam().opponent()).length > 5;
        // Run away from cats
        AvoidCat.evaluate(weight);

        // Collect cheese
        CollectCheese.evaluate(weight);

        // Attack anyone you can
        RatKingAttack.evaluate(weight / 2);

        setPOI();

        switch (focusPOI.id) {
            case POI.ID.RUSH:
                // Spawn rats if we have the income, or we see an enemy
                if (shouldSpawnNewArmyRat() || amInDanger) {
                    if (Globals.RC.getRoundNum() == 9 || Globals.RC.getRoundNum() == 10 || FastMath.rand256() > 200) {
                        SpawnRat.evaluate(weight, new POI(POI.ID.ALLY_KING, new MapLocation(0, 0)));
                    } else {
                        SpawnRat.evaluate(weight, null);
                    }
                }

                // Try to pathfind towards cheese mines if we have been told about one
                // This avoids having our king run around, we wait until a baby rat comes
                // back and reports a cheese mine to us
                if (!Globals.mines.get().isEmpty() && Globals.nearbyEnemies.get().getNum() == 0) {
                    MapLocation closestMine = Globals.mines.get().getClosest(Globals.RC.getLocation());
                    BugNavGoal.evaluate(weight, closestMine);
                } else {
                    // If we don't know about a cheese mine, move to follow the rush
                    // But don't get closer than 30 becuase we don't want to get overwhelmed
                    if (!Globals.RC.getLocation().isWithinDistanceSquared(focusPOI.loc, 30)) {
                        BugNavGoal.evaluate(weight, focusPOI.loc);
                    }

                }

                // TODO: logic for updating the POI if we receive info
                break;
            default:
                // TODO: logic for topping up the army supply according to cheese income
                break;
        }
    }

    public static void updateRunningCheeseTotal() {
        runningCheeseTotal[Globals.RC.getRoundNum() % runningCheeseTotal.length] = Globals.RC.getGlobalCheese();
    }

    public static int getCheeseIncomeRate() {
        // Use the last 20 turns as a running average (evens out variability due to
        // cheese mine rng and other babyrat-factors)
        int currentIndex = Globals.RC.getRoundNum() % runningCheeseTotal.length;
        int twentyRoundsAgoIndex = currentIndex + 1;
        if (twentyRoundsAgoIndex >= runningCheeseTotal.length) {
            twentyRoundsAgoIndex = 0;
        }
        return (runningCheeseTotal[currentIndex] - runningCheeseTotal[twentyRoundsAgoIndex])
                / runningCheeseTotal.length;
    }

    public static boolean shouldSpawnNewArmyRat() {
        // Hard code to spawn 16 rats at the beginning of every game
        if (Globals.RC.getRoundNum() < 20 && Globals.getCurrentNumRats() < 16) {
            Globals.RC.setIndicatorString("Hard coded spawning");
            return true;
        }
        // Track our current income rate, rat cost, and rounds remaining
        int incomeRate = getCheeseIncomeRate();
        int currentRatCost = Globals.RC.getCurrentRatCost();
        int numRoundsRemaining = 2000 - Globals.RC.getRoundNum();

        // Calculate our sustainable rat spawn rate
        int sustainableRatSpawnRate = (Globals.RC.getGlobalCheese() / numRoundsRemaining + incomeRate) / currentRatCost;

        Globals.RC.setIndicatorString("Income rate: " + incomeRate + ", currentRatCost: " + currentRatCost
                + ", numRoundsRemaining: " + numRoundsRemaining + ", sustainableRatSpawnRate: "
                + sustainableRatSpawnRate + ", shouldSpawn? "
                + (sustainableRatSpawnRate > 0 && Globals.RC.getRoundNum() % sustainableRatSpawnRate == 0));
        return sustainableRatSpawnRate > 0 && Globals.RC.getRoundNum() % sustainableRatSpawnRate == 0;
    }

    public static void setPOI() throws GameActionException {
        // First check if I am in danger:
        if (amInDanger) {
            // broadcast poi to my location
            ArrayComms.writePOI(0, new POI(POI.ID.ALLY_KING, Globals.RC.getLocation()));
        } else if (cheeseMineUnderAttack() != null) {
            ArrayComms.writePOI(0, new POI(POI.ID.CHEESE_MINE, cheeseMineUnderAttack()));
        } else if (focusPOI != null) {
            ArrayComms.writePOI(0, focusPOI);
        } else {
            ArrayComms.writePOI(0, new POI(POI.ID.RUSH, Globals.RC.getLocation()));
        }
    }

    private static MapLocation cheeseMineUnderAttack() {
        // TODO: implement
        return null;
    }
}
