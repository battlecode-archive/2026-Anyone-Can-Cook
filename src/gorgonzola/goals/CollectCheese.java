package gorgonzola.goals;

import battlecode.common.*;
import gorgonzola.*;

public class CollectCheese {

    private static MapLocation lastLoc = null;
    private static int lastRound = -1;

    public static void evaluate(int weight) throws GameActionException {
        // If we already picked up the cheese, no need to re-calculate
        MapLocation myLoc = Globals.RC.getLocation();
        int round = Globals.RC.getRoundNum();
        if (!myLoc.equals(lastLoc) || round != lastRound) {
            lastLoc = myLoc;
            lastRound = round;

            if (Globals.RC.canPickUpCheese(myLoc)) {
                Actions.pickUpCheese(myLoc);
            }
            MapLocation pickUpLoc = myLoc.add(Direction.NORTH);
            if (Globals.RC.canPickUpCheese(pickUpLoc)) {
                Actions.pickUpCheese(pickUpLoc);
            }
            pickUpLoc = myLoc.add(Direction.NORTHEAST);
            if (Globals.RC.canPickUpCheese(pickUpLoc)) {
                Actions.pickUpCheese(pickUpLoc);
            }
            pickUpLoc = myLoc.add(Direction.EAST);
            if (Globals.RC.canPickUpCheese(pickUpLoc)) {
                Actions.pickUpCheese(pickUpLoc);
            }
            pickUpLoc = myLoc.add(Direction.SOUTHEAST);
            if (Globals.RC.canPickUpCheese(pickUpLoc)) {
                Actions.pickUpCheese(pickUpLoc);
            }
            pickUpLoc = myLoc.add(Direction.SOUTH);
            if (Globals.RC.canPickUpCheese(pickUpLoc)) {
                Actions.pickUpCheese(pickUpLoc);
            }
            pickUpLoc = myLoc.add(Direction.SOUTHWEST);
            if (Globals.RC.canPickUpCheese(pickUpLoc)) {
                Actions.pickUpCheese(pickUpLoc);
            }
            pickUpLoc = myLoc.add(Direction.WEST);
            if (Globals.RC.canPickUpCheese(pickUpLoc)) {
                Actions.pickUpCheese(pickUpLoc);
            }
            pickUpLoc = myLoc.add(Direction.NORTHWEST);
            if (Globals.RC.canPickUpCheese(pickUpLoc)) {
                Actions.pickUpCheese(pickUpLoc);
            }
        }

        if (!Actions.canMove()) {
            return;
        }

        // Calculate bugnav to each cheese
        boolean cheeseFound = false;
        MapInfo[] mapInfos = Globals.nearbyMapInfos.get();
        for (int i = mapInfos.length; --i >= 0;) {
            MapInfo info = mapInfos[i];
            int cheese = info.getCheeseAmount();
            if (cheese > 0) {
                Direction dir = myLoc.directionTo(info.getMapLocation());
                if (Actions.canMove(dir)) {
                    Actions.pushAction((char) cheese, Actions.ID.MOVE, dir);
                    cheeseFound = true;
                }
            }
        }

        if (!cheeseFound && Actions.canMove()) {
            // circle the mine clockwise
            MapLocation mineLoc = BabyRat.cheeseMineAssignment;
            if (mineLoc == null)
                return;
            if (Globals.RC.getLocation().distanceSquaredTo(mineLoc) > 2) {
                // If we are far away from the mine, make our way to it
                Actions.pushAction((char) weight, Actions.ID.BUGNAV_MOVE, mineLoc);
            } else {
                // Otherwise, identify which adjacent tile we are on (or roughly on) and bugnav
                // to the next one
                int ordinal = Globals.RC.getLocation().directionTo(mineLoc).ordinal() + 1;
                if (ordinal >= Direction.values().length) {
                    ordinal = 1;
                    // Note: ordinal=0 is CENTER
                }
                MapLocation nextLoc = mineLoc.add(Direction.values()[ordinal]);
                Actions.pushAction((char) weight, Actions.ID.BUGNAV_MOVE, nextLoc);
            }
        }
    }
}
