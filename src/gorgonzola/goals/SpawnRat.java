package gorgonzola.goals;

import battlecode.common.*;

import gorgonzola.*;

public class SpawnRat {

    public static boolean ranThisTurn = false;

    public static void evaluate(int weight) throws GameActionException {
        ranThisTurn = true;
        if (!Globals.RC.isActionReady() || Globals.RC.getGlobalCheese() < Globals.RC.getCurrentRatCost()) {
            return;
        }

        // If we can see an enemy, try to spawn towards that, otherwise spawn towards
        // map center
        MapLocation goalLoc = Globals.nearbyEnemies.get().getNearest();
        if (goalLoc == null) {
            goalLoc = Globals.cats.get().getClosest(Globals.RC.getLocation());
            if (goalLoc == null) {
                goalLoc = Globals.MAP_CENTER;
            }
        }

        MapLocation loc = Globals.RC.getLocation();

        MapLocation buildLoc = loc.translate(-2, -2);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) (weight - buildLoc.distanceSquaredTo(goalLoc)), Actions.ID.BUILD_RAT,
                    buildLoc);
        }

        buildLoc = loc.translate(-2, -1);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) (weight - buildLoc.distanceSquaredTo(goalLoc)), Actions.ID.BUILD_RAT,
                    buildLoc);
        }

        buildLoc = loc.translate(-2, 0);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) (weight - buildLoc.distanceSquaredTo(goalLoc)), Actions.ID.BUILD_RAT,
                    buildLoc);
        }

        buildLoc = loc.translate(-2, 1);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) (weight - buildLoc.distanceSquaredTo(goalLoc)), Actions.ID.BUILD_RAT,
                    buildLoc);
        }

        buildLoc = loc.translate(-2, 2);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) (weight - buildLoc.distanceSquaredTo(goalLoc)), Actions.ID.BUILD_RAT,
                    buildLoc);
        }

        buildLoc = loc.translate(-1, -2);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) (weight - buildLoc.distanceSquaredTo(goalLoc)), Actions.ID.BUILD_RAT,
                    buildLoc);
        }

        buildLoc = loc.translate(-1, 2);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) (weight - buildLoc.distanceSquaredTo(goalLoc)), Actions.ID.BUILD_RAT,
                    buildLoc);
        }

        buildLoc = loc.translate(0, -2);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) (weight - buildLoc.distanceSquaredTo(goalLoc)), Actions.ID.BUILD_RAT,
                    buildLoc);
        }

        buildLoc = loc.translate(0, 2);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) (weight - buildLoc.distanceSquaredTo(goalLoc)), Actions.ID.BUILD_RAT,
                    buildLoc);
        }

        buildLoc = loc.translate(1, -2);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) (weight - buildLoc.distanceSquaredTo(goalLoc)), Actions.ID.BUILD_RAT,
                    buildLoc);
        }

        buildLoc = loc.translate(1, 2);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) (weight - buildLoc.distanceSquaredTo(goalLoc)), Actions.ID.BUILD_RAT,
                    buildLoc);
        }

        buildLoc = loc.translate(2, -2);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) (weight - buildLoc.distanceSquaredTo(goalLoc)), Actions.ID.BUILD_RAT,
                    buildLoc);
        }

        buildLoc = loc.translate(2, -1);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) (weight - buildLoc.distanceSquaredTo(goalLoc)), Actions.ID.BUILD_RAT,
                    buildLoc);
        }

        buildLoc = loc.translate(2, 0);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) (weight - buildLoc.distanceSquaredTo(goalLoc)), Actions.ID.BUILD_RAT,
                    buildLoc);
        }

        buildLoc = loc.translate(2, 1);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) (weight - buildLoc.distanceSquaredTo(goalLoc)), Actions.ID.BUILD_RAT,
                    buildLoc);
        }

        buildLoc = loc.translate(2, 2);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) (weight - buildLoc.distanceSquaredTo(goalLoc)), Actions.ID.BUILD_RAT,
                    buildLoc);
        }
    }
}
