package fettuccine.goals;

import battlecode.common.*;

import fettuccine.*;
import fettuccine.ArrayComms.POI;

public class RatKing {

    public static POI focusPOI = null;

    private static boolean amInDanger = false;

    public static void evaluate(int weight) throws GameActionException {
        amInDanger = Globals.nearbyAllies.get().getNum() < Globals.nearbyEnemies.get().getNum()
                || Globals.RC.senseNearbyRobots(-1, Globals.RC.getTeam().opponent()).length > 5;
        // Run away from cats
        AvoidCat.evaluate(weight);

        // Collect cheese
        CollectCheese.evaluate(weight);

        // Attack anyone you can
        RatKingAttack.evaluate(weight / 2);

        setPOI();
        
        switch (poi.id) {
            case POI.ID.RUSH:
                // Spawn rats if we either have less than 16, or we see an enemy
                if (Globals.getCurrentNumRats() < 16 || amInDanger) {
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

    public static void setPOI() throws GameActionException{
        // First check if I am in danger:
        if(amInDanger){
            //broadcast poi to my location
            ArrayComms.writePOI(0, new POI(POI.ID.ALLY_KING, Globals.RC.getLocation()));
        }else if(cheeseMineUnderAttack()!=null){
            ArrayComms.writePOI(0, new POI(POI.ID.CHEESE_MINE, cheeseMineUnderAttack()));
        }else if(focusPOI !=null){
            ArrayComms.writePOI(0, focusPOI);
        }else{
            ArrayComms.writePOI(0, new POI(POI.ID.RUSH, Globals.RC.getLocation()));
        }
    }

    private static MapLocation cheeseMineUnderAttack(){
        //TODO: implement
        return null;
    }
}
