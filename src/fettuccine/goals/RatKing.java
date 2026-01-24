package fettuccine.goals;

import battlecode.common.*;

import fettuccine.*;
import fettuccine.ArrayComms.POI;

public class RatKing {

    public static POI focusPOI = null;
    public static int[] runningCheeseTotal = { 2500, 2500, 2500, 2500, 2500, 2500, 2500, 2500, 2500, 2500, 2500, 2500,
            2500, 2500, 2500, 2500, 2500, 2500, 2500, 2500 };

    public static void evaluate(int weight) throws GameActionException {
        updateRunningCheeseTotal();
        // Run away from cats
        AvoidCat.evaluate(weight);

        // Collect cheese
        CollectCheese.evaluate(weight);

        // Attack anyone you can
        RatKingAttack.evaluate(weight / 2);

        POI poi = ArrayComms.readPOI(0);
        if (poi == null) {
            ArrayComms.writePOI(0, new POI(POI.ID.RUSH, Globals.RC.getLocation()));
            return;
        }
        switch (poi.id) {
            case POI.ID.RUSH:
                // Spawn rats if we either have less than 16, or we see an enemy
                if (shouldSpawnNewArmyRat()
                        || Globals.nearbyAllies.get().getNum() < Globals.nearbyEnemies.get().getNum()
                        || Globals.RC.senseNearbyRobots(-1, Globals.RC.getTeam().opponent()).length > 5) {
                    // Below: testing code for cheese rats on DefaultLarge
                    // SpawnRat.evaluate(weight, new POI(POI.ID.CHEESE_MINE, new
                    // MapLocation(24,34)));
                    SpawnRat.evaluate(weight, null);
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
                    if (!Globals.RC.getLocation().isWithinDistanceSquared(poi.loc, 30)) {
                        BugNavGoal.evaluate(weight, poi.loc);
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

    public static boolean shouldSpawnNewArmyRat(){
        //Hard code to spawn 16 rats at the beginning of every game
        if(Globals.RC.getRoundNum()<20 && Globals.getCurrentNumRats() < 16){
            Globals.RC.setIndicatorString("Hard coded spawning");
            return true;
        }
        // Track our current income rate, rat cost, and rounds remaining
        int incomeRate = getCheeseIncomeRate();
        int currentRatCost = Globals.RC.getCurrentRatCost();
        int numRoundsRemaining = 2000-Globals.RC.getRoundNum();

        // Calculate our sustainable rat spawn rate
        int sustainableRatSpawnRate = (Globals.RC.getGlobalCheese()/numRoundsRemaining + incomeRate) / currentRatCost;

        Globals.RC.setIndicatorString("Income rate: "+incomeRate+", currentRatCost: "+currentRatCost+", numRoundsRemaining: "+numRoundsRemaining+", sustainableRatSpawnRate: "+sustainableRatSpawnRate+", shouldSpawn? "+(sustainableRatSpawnRate>0 && Globals.RC.getRoundNum() % sustainableRatSpawnRate == 0));
        return sustainableRatSpawnRate>0 && Globals.RC.getRoundNum() % sustainableRatSpawnRate == 0;
        
    }
}
