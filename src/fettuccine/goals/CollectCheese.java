package fettuccine.goals;

import battlecode.common.*;
import fettuccine.*;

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
        MapInfo[] mapInfos = Globals.nearbyMapInfos.get();
        for (int i = mapInfos.length; --i >= 0;) {
            MapInfo info = mapInfos[i];
            int cheese = info.getCheeseAmount();
            if (cheese > 0) {
                Direction dir = myLoc.directionTo(info.getMapLocation());
                if (Actions.canMove(dir)) {
                    Actions.pushAction((char) cheese, Actions.ID.MOVE, dir);
                }
            }
        }

        // Small influence back to the cheese mine if no other opinions
        if (!Globals.mines.get().isEmpty()) {
            BugNavGoal.evaluate(1, Globals.mines.get().getClosest(Globals.RC.getLocation()));
        }
    }
}
