package fettuccine.goals;

import battlecode.common.*;

import fettuccine.*;
import fettuccine.ArrayComms.POI;

public class RatKing {

    public static void spawnAssignPOI(POI poi) throws GameActionException {
        // Check if we can spawn
        if (!Globals.RC.isActionReady()) {
            return;
        }

        // Check if this is already in the POI comms array
        POI[] arrayPOIs = ArrayComms.readPOIs();
        boolean found = false;
        int empty = arrayPOIs.length;
        for (int i = arrayPOIs.length; --i >= 0;) {
            POI arrPoi = arrayPOIs[i];
            if (arrPoi == null) {
                empty = i;
                continue;
            }
            if (arrPoi.id == poi.id && arrPoi.loc == poi.loc) {
                found = true;
                break;
            }
        }

        // If it is already there, or we are at the max length, move on
        if (found || empty == arrayPOIs.length) {
            return;
        }

        // If not, add it, and spawn a rat assigned to it
        ArrayComms.writePOI(empty, poi);
        ArrayComms.updatePOIRound(empty);
        SpawnRat.evaluate(Character.MAX_VALUE - 1);
        Actions.executeChoice(); // This should just be executed immediately
        SqueakComms.squeakAssignPOI(poi);
    }

    private static final int POI_REASSIGN_ROUNDS = 10;

    public static void evaluate(int weight) throws GameActionException {
        // Check for POI assignments
        POI[] arrPois = ArrayComms.readPOIs();
        for (int i = arrPois.length; --i >= 0;) {
            POI arrPoi = arrPois[i];
            if (arrPoi != null && ArrayComms.readPOILastRound(i) + POI_REASSIGN_ROUNDS < Globals.RC.getRoundNum()) {
                ArrayComms.updatePOIRound(i);
                SpawnRat.evaluate(Character.MAX_VALUE - 1);
                Actions.executeChoice();
                SqueakComms.squeakAssignPOI(arrPoi);
                break;
            }
        }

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
                if (Globals.getCurrentNumRats() < 16
                        || Globals.nearbyAllies.get().getNum() < Globals.nearbyEnemies.get().getNum()
                        || Globals.RC.senseNearbyRobots(-1, Globals.RC.getTeam().opponent()).length > 5) {
                    SpawnRat.evaluate(weight);
                }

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
}
