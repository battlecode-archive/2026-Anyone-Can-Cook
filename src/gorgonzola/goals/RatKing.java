package gorgonzola.goals;

import battlecode.common.*;
import gorgonzola.util.SymmetryManager;
import gorgonzola.*;

public class RatKing {
    public static int[] runningCheeseTotal = { 2500, 2500, 2500, 2500, 2500, 2500, 2500, 2500, 2500, 2500, 2500, 2500,
            2500, 2500, 2500, 2500, 2500, 2500, 2500, 2500 };

    private static boolean amInDanger = false;

    public static boolean initialRatKing = false;

    public static int builtRats = 0;

    public static void evaluate(int weight) throws GameActionException {

        updateRunningCheeseTotal();

        amInDanger = Globals.nearbyAllies.get().getNum() < Globals.nearbyEnemies.get().getNum()
                || Globals.RC.senseNearbyRobots(-1, Globals.RC.getTeam().opponent()).length > 5;
        // Run away from cats
        if (!Globals.cats.get().isEmpty()) {
            MapLocation closestCat = Globals.cats.get().getClosest(Globals.RC.getLocation());
            if (Globals.RC.getRoundNum() - Globals.cats.get().getLastUpdate(closestCat) < 10) {
                AvoidCat.evaluate(weight);
            }
        }

        // Collect cheese
        CollectCheese.evaluate(weight);

        // Attack anyone you can
        RatKingAttack.evaluate(weight / 2);

        // Spawn rats if we have the income, or we see an enemy
        if (shouldSpawnNewArmyRat() || amInDanger) {
            SpawnRat.evaluate(weight);
        }

        // Run away from nearest enemy
        MapLocation nearestEnemy = Globals.nearbyEnemies.get().getNearest();
        if (nearestEnemy != null) {
            Direction dirAwayFromEnemy = nearestEnemy.directionTo(Globals.RC.getLocation());
            if (Actions.canMove(dirAwayFromEnemy)) {
                Actions.pushAction((char) weight, Actions.ID.MOVE, dirAwayFromEnemy);
                return;
            }
            if (Actions.canMove(dirAwayFromEnemy.rotateLeft())) {
                Actions.pushAction((char) weight, Actions.ID.MOVE, dirAwayFromEnemy.rotateLeft());
                return;
            }
            if (Actions.canMove(dirAwayFromEnemy.rotateRight())) {
                Actions.pushAction((char) weight, Actions.ID.MOVE, dirAwayFromEnemy.rotateRight());
                return;
            }
        }

        // Try to pathfind towards cheese mines if we have been told about one
        // This avoids having our king run around, we wait until a baby rat comes
        // back and reports a cheese mine to us
        if (Actions.canMove()) {
            if (!Globals.mines.get().isEmpty() && Globals.nearbyEnemies.get().getNum() == 0) {
                MapLocation closestMine = Globals.mines.get().getClosest(Globals.RC.getLocation());
                Actions.pushAction((char) weight, Actions.ID.BUGNAV_MOVE, closestMine);
            } else {
                // If we don't know about a cheese mine, move to follow the rush
                Actions.pushAction((char) weight, Actions.ID.BUGNAV_MOVE, SymmetryManager.getBestExpectedTarget());
            }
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

    public static boolean shouldSpawnNewArmyRat() throws GameActionException {
        // Hard code to spawn 16 rats at the beginning of every game
        if (initialRatKing && builtRats < 16) {
            Globals.RC.setIndicatorString("Hard coded spawning");
            return true;
        } else if (builtRats < 4) {
            Globals.RC.setIndicatorString("Hard coded just became king");
            return true;
        }

        int currentRats = Globals.getCurrentNumRats();

        // We never want to be stuck without rats
        if (currentRats < 12) {
            return true;
        }

        // Make sure we have 2 rats for every known mine
        if (currentRats < 2 * Globals.mines.get().size) {
            return true;
        }

        // If we can keep 2k cheese after spawning, do it
        if (Globals.RC.getAllCheese() - Globals.RC.getCurrentRatCost() > 2000) {
            return true;
        }

        // Track our current income rate, rat cost, and rounds remaining
        int incomeRate = getCheeseIncomeRate();
        int currentRatCost = Globals.RC.getCurrentRatCost();
        int numRoundsRemaining = 2000 - Globals.RC.getRoundNum();
        if (numRoundsRemaining == 0) {
            return Globals.RC.getGlobalCheese() >= currentRatCost;
        }

        // If we are not the latest king, don't spawn unless we need to
        if (!ArrayComms.amILastKing()) {
            return false;
        }

        // Calculate our sustainable rat spawn rate
        if ((Globals.RC.getGlobalCheese() / numRoundsRemaining + incomeRate) <= 0) {
            return false;
        }
        int sustainableRatSpawnRate = currentRatCost / (Globals.RC.getGlobalCheese() / numRoundsRemaining + incomeRate);

        Globals.RC.setIndicatorString("Income rate: " + incomeRate + ", currentRatCost: " + currentRatCost
                + ", numRoundsRemaining: " + numRoundsRemaining + ", sustainableRatSpawnRate:"
                + sustainableRatSpawnRate + ", shouldSpawn? "
                + (sustainableRatSpawnRate > 0 && Globals.RC.getRoundNum() %
                        sustainableRatSpawnRate == 0));
        return sustainableRatSpawnRate > 0 && Globals.RC.getRoundNum() % sustainableRatSpawnRate == 0;
    }
}
