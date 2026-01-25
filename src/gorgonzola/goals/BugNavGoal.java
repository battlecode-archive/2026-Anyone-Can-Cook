package gorgonzola.goals;

import battlecode.common.*;

import gorgonzola.*;

public class BugNavGoal {

    // TODO: This is a difference with previous versions. If we share static
    // instances, we get a lot of cache misses when different goals are trying to
    // get to different targets.

    private static MapLocation lastTarget = null;
    private static Direction lastDir = null;
    private static MapLocation lastLoc = null;

    public static void evaluate(int weight, MapLocation target) {
        if(!Globals.RC.isMovementReady())
            return;
        if (Globals.RC.getLocation() != lastLoc || target != lastTarget || lastDir == null
                || lastDir == Direction.CENTER) {
            lastLoc = Globals.RC.getLocation();
            lastTarget = target;
            if ((lastDir = Globals.BUG_NAV.directionTo(target)) == null) {
                return;
            }
        }

        if (Actions.canMove(lastDir)) {
            Actions.pushAction((char) weight, Actions.ID.MOVE, lastDir);
        }

        if (lastDir == Direction.CENTER) {
            return;
        }

        if (Actions.canMove(lastDir.rotateLeft())) {
            Actions.pushAction((char) (weight / 2), Actions.ID.MOVE, lastDir.rotateLeft());
        }

        if (Actions.canMove(lastDir.rotateRight())) {
            Actions.pushAction((char) (weight / 2), Actions.ID.MOVE, lastDir.rotateRight());
        }
    }

}
