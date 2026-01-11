package japaya_alpha.util;

import battlecode.common.*;

import japaya_alpha.impl.*;
import japaya_alpha.impl.actions.*;

/**
 * Bugnav copied from XSquare's 2023 code.
 */
public final class BugNav {

    public BugNav() {
        states = new int[Globals.RC.getMapWidth()][Globals.RC.getMapHeight()];
    }

    int bugPathIndex = 0;

    Boolean rotateRight = null; // if I should rotate right or left
    // Boolean rotateRightAux = null;
    MapLocation lastObstacleFound = null; // latest obstacle I've found in my way

    MapLocation lastCurrent = null;
    int minDistToTarget = Integer.MAX_VALUE; // minimum distance I've been to the enemy while going around an obstacle
    MapLocation minLocationToTarget = null;
    MapLocation prevTarget = null; // previous target
    Direction[] dirs = Direction.values();
    // HashSet<Integer> states = new HashSet<>();

    int[][] states;

    MapLocation myLoc;
    // boolean[] canMoveArray;
    int round;

    int turnsMovingToObstacle = 0;
    final int MAX_TURNS_MOVING_TO_OBSTACLE = 2;
    final int MIN_DIST_RESET = 3;

    void update() {
        if (!Globals.RC.isMovementReady())
            return;
        myLoc = Globals.RC.getLocation();
        round = Globals.RC.getRoundNum();
    }

    public void moveTo(MapLocation target) {

        // No target? ==> bye!
        if (!Globals.RC.isMovementReady())
            return;
        if (target == null)
            target = Globals.RC.getLocation();
        // if (Constants.DEBUG == 1)
        // Globals.RC.setIndicatorLine(Globals.RC.getLocation(), target, 255, 0, 255);

        update();
        // if (target == null) return;

        // different target? ==> previous data does not help!
        if (prevTarget == null) {
            resetPathfinding();
            rotateRight = null;
            // rotateRightAux = null;
        }

        else {
            int distTargets = target.distanceSquaredTo(prevTarget);
            if (distTargets > 0) {
                if (distTargets >= MIN_DIST_RESET) {
                    rotateRight = null;
                    // rotateRightAux = null;
                    resetPathfinding();
                } else {
                    softReset(target);
                }
            }
        }

        // Update data
        prevTarget = target;

        checkState();
        myLoc = Globals.RC.getLocation();

        int d = myLoc.distanceSquaredTo(target);
        if (d == 0) {
            return;
        }

        // If I'm at a minimum distance to the target, I'm free!
        if (d < minDistToTarget) {
            resetPathfinding();
            minDistToTarget = d;
            minLocationToTarget = myLoc;
        }

        // If there's an obstacle I try to go around it [until I'm free] instead of
        // going to the target directly
        Direction dir = myLoc.directionTo(target);
        if (lastObstacleFound == null) {
            if (tryGreedyMove()) {
                resetPathfinding();
                return;
            }
        } else {
            dir = myLoc.directionTo(lastObstacleFound);
            // Globals.RC.setIndicatorDot(lastObstacleFound, 0, 255, 0);
            // if (lastCurrent != null) Globals.RC.setIndicatorDot(lastCurrent, 255, 0, 0);
        }

        try {

            TurnAndMove move = new TurnAndMove(dir);
            if (Globals.RC.canMove(dir) && move.run(false)) {
                if (lastObstacleFound != null) {
                    ++turnsMovingToObstacle;
                    lastObstacleFound = Globals.RC.getLocation().add(dir);
                    if (turnsMovingToObstacle >= MAX_TURNS_MOVING_TO_OBSTACLE) {
                        resetPathfinding();
                    } else if (!Globals.RC.onTheMap(lastObstacleFound)) {
                        resetPathfinding();
                    }
                }
                return;
            } else
                turnsMovingToObstacle = 0;

            checkRotate(dir);

            // I rotate clockwise or counterclockwise (depends on 'rotateRight'). If I try
            // to go out of the map I change the orientation
            // Note that we have to try at most 16 times since we can switch orientation in
            // the middle of the loop. (It can be done more efficiently)
            int i = 16;
            while (i-- > 0) {
                if (Globals.RC.canMove(dir) && new TurnAndMove(dir).run(false)) {
                    return;
                }
                MapLocation newLoc = myLoc.add(dir);
                if (!Globals.RC.onTheMap(newLoc))
                    rotateRight = !rotateRight;
                // If I could not go in that direction and it was not outside of the map, then
                // this is the latest obstacle found
                else
                    lastObstacleFound = newLoc;
                if (rotateRight)
                    dir = dir.rotateRight();
                else
                    dir = dir.rotateLeft();
            }

            if (Globals.RC.canMove(dir) && new TurnAndMove(dir).run(false)) {
                return;
            }
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    boolean tryGreedyMove() {
        try {
            // if (rotateRightAux != null) return false;
            MapLocation myLoc = Globals.RC.getLocation();
            Direction dir = myLoc.directionTo(prevTarget);
            if (Globals.RC.canMove(dir) && new TurnAndMove(dir).run(false)) {
                return true;
            }
            int dist = myLoc.distanceSquaredTo(prevTarget);
            int dist1 = Integer.MAX_VALUE, dist2 = Integer.MAX_VALUE;
            Direction dir1 = dir.rotateRight();
            TurnAndMove move1 = new TurnAndMove(dir1);
            MapLocation newLoc = myLoc.add(dir1);
            if (Globals.RC.canMove(dir) && move1.canRun())
                dist1 = newLoc.distanceSquaredTo(prevTarget);
            Direction dir2 = dir.rotateLeft();
            TurnAndMove move2 = new TurnAndMove(dir2);
            newLoc = myLoc.add(dir2);
            if (Globals.RC.canMove(dir) && move2.canRun())
                dist2 = newLoc.distanceSquaredTo(prevTarget);
            if (dist1 < dist && dist1 < dist2) {
                // rotateRightAux = true;
                move1.runUnchecked(false);
                return true;
            }
            if (dist2 < dist && dist2 < dist1) {
                ;// rotateRightAux = false;
                move2.runUnchecked(false);
                return true;
            }
        } catch (Throwable t) {
            t.printStackTrace();
        }
        return false;
    }

    // TODO: check remaining cases
    // TODO: move obstacle if can move to obstacle lol
    void checkRotate(Direction dir) throws GameActionException {
        if (rotateRight != null)
            return;
        Direction dirLeft = dir;
        Direction dirRight = dir;
        int i = 8;
        while (--i >= 0) {
            if (!Globals.RC.canMove(dirLeft))
                dirLeft = dirLeft.rotateLeft();
            else
                break;
        }
        i = 8;
        while (--i >= 0) {
            if (!Globals.RC.canMove(dirRight))
                dirRight = dirRight.rotateRight();
            else
                break;
        }
        int distLeft = myLoc.add(dirLeft).distanceSquaredTo(prevTarget),
                distRight = myLoc.add(dirRight).distanceSquaredTo(prevTarget);
        if (distRight < distLeft)
            rotateRight = true;
        else
            rotateRight = false;
    }

    // clear some of the previous data
    void resetPathfinding() {
        lastObstacleFound = null;
        minDistToTarget = Integer.MAX_VALUE;
        ++bugPathIndex;
        turnsMovingToObstacle = 0;
    }

    void softReset(MapLocation target) {
        /*
         * if (Globals.RC.getType() == RobotType.AMPLIFIER){
         * resetPathfinding();
         * return;
         * }
         */
        if (minLocationToTarget != null)
            minDistToTarget = minLocationToTarget.distanceSquaredTo(target);
        else
            resetPathfinding();
    }

    void checkState() {
        int x, y;
        if (lastObstacleFound == null) {
            x = 61;
            y = 61;
        } else {
            x = lastObstacleFound.x;
            y = lastObstacleFound.y;
        }
        int state = (bugPathIndex << 14) | (x << 8) | (y << 2);
        if (rotateRight != null) {
            if (rotateRight)
                state |= 1;
            else
                state |= 2;
        }
        if (states[myLoc.x][myLoc.y] == state) {
            resetPathfinding();
        }

        states[myLoc.x][myLoc.y] = state;
    }

}
