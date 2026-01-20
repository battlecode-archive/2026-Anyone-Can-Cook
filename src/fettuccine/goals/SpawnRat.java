package fettuccine.goals;

import battlecode.common.*;

import fettuccine.*;

public class SpawnRat {
    public static void evaluate(int weight) {
        if (!Globals.RC.isActionReady() || Globals.RC.getGlobalCheese() < Globals.RC.getCurrentRatCost()) {
            return;
        }

        MapLocation loc = Globals.RC.getLocation();

        MapLocation buildLoc = loc.translate(-2, -2);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) weight, Actions.ID.BUILD_RAT, buildLoc);
        }

        buildLoc = loc.translate(-2, -1);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) weight, Actions.ID.BUILD_RAT, buildLoc);
        }

        buildLoc = loc.translate(-2, 0);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) weight, Actions.ID.BUILD_RAT, buildLoc);
        }

        buildLoc = loc.translate(-2, 1);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) weight, Actions.ID.BUILD_RAT, buildLoc);
        }

        buildLoc = loc.translate(-2, 2);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) weight, Actions.ID.BUILD_RAT, buildLoc);
        }

        buildLoc = loc.translate(-1, -2);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) weight, Actions.ID.BUILD_RAT, buildLoc);
        }

        buildLoc = loc.translate(-1, 2);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) weight, Actions.ID.BUILD_RAT, buildLoc);
        }

        buildLoc = loc.translate(0, -2);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) weight, Actions.ID.BUILD_RAT, buildLoc);
        }

        buildLoc = loc.translate(0, 2);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) weight, Actions.ID.BUILD_RAT, buildLoc);
        }

        buildLoc = loc.translate(1, -2);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) weight, Actions.ID.BUILD_RAT, buildLoc);
        }

        buildLoc = loc.translate(1, 2);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) weight, Actions.ID.BUILD_RAT, buildLoc);
        }

        buildLoc = loc.translate(2, -2);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) weight, Actions.ID.BUILD_RAT, buildLoc);
        }

        buildLoc = loc.translate(2, -1);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) weight, Actions.ID.BUILD_RAT, buildLoc);
        }

        buildLoc = loc.translate(2, 0);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) weight, Actions.ID.BUILD_RAT, buildLoc);
        }

        buildLoc = loc.translate(2, 1);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) weight, Actions.ID.BUILD_RAT, buildLoc);
        }

        buildLoc = loc.translate(2, 2);
        if (Globals.RC.canBuildRat(buildLoc)) {
            Actions.pushAction((char) weight, Actions.ID.BUILD_RAT, buildLoc);
        }
    }
}
