package fettuccine.goals;

import battlecode.common.*;

import fettuccine.*;
import fettuccine.ArrayComms.POI;

public class RatKing {

    public static int spawnId = -1;
    public static int spawnRound = -1;

    public static void evaluate(int weight) throws GameActionException {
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

        // Spawn rats if we either have less than 16, or we see an enemy
        if (Globals.getCurrentNumRats() < 16
                || Globals.nearbyAllies.get().getNum() < Globals.nearbyEnemies.get().getNum()
                || Globals.RC.senseNearbyRobots(-1, Globals.RC.getTeam().opponent()).length > 5) {
            SpawnRat.evaluate(weight);
        }else if(needCheeseRat()){
            SpawnRat.evaluate(weight);
        }

        if(spawnId!=-1 && spawnRound==Globals.RC.getRoundNum()){
            //TODO: Assign a rat with spawnId to the cheese mine

            spawnId=-1;
            spawnRound=-1;
        }

        switch (poi.id) {
            case POI.ID.RUSH:

                // Try to pathfind towards cheese mines if we have been told about one
                // This avoids having our king run around, we wait until a baby rat comes
                // back and reports a cheese mine to us
                if (!Globals.mines.get().isEmpty() && Globals.nearbyEnemies.get().getNum() == 0) {
                    BugNavGoal.evaluate(weight, Globals.mines.get().getClosest(Globals.RC.getLocation()));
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

    private static boolean needCheeseRat() throws GameActionException {
        //TODO: fill with logic to check current data to determine if we need more cheese rats
        return false;
    }
}
