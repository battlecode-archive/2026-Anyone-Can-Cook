package fettuccine.goals;

import battlecode.common.*;
import fettuccine.*;

public class CollectCheese {
    public static void evaluate(int weight) throws GameActionException {
        // Always collect any cheese in range
        MapLocation myLoc = Globals.RC.getLocation();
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

        // Calculate bugnav to each cheese
        MapInfo[] mapInfos = Globals.nearbyMapInfos.get();
        for (int i = mapInfos.length; --i >= 0;) {
            MapInfo info = mapInfos[i];
            int cheese = info.getCheeseAmount();
            if (cheese > 0) {
                System.out.println("Can sense " + cheese + " cheese at " + info.getMapLocation());
                BugNavGoal.evaluate(cheese, info.getMapLocation());
            }
        }

        // Small influence back to the cheese mine if no other opinions
        if (!Globals.mines.get().isEmpty()) {
            BugNavGoal.evaluate(1, Globals.mines.get().getClosest(Globals.RC.getLocation()));
        }
    }
}
