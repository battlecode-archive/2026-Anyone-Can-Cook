package erbazzone.control.goals;

import erbazzone.util.*;
import erbazzone.control.*;
import erbazzone.control.actions.Move;
import erbazzone.impl.Comms;
import erbazzone.impl.Globals;
import battlecode.common.*;

public class AvoidCat extends Goal {

    public static AvoidCat AVOIDCAT = new AvoidCat();

    // TODO: change if Teh Devs ever change cat vision radius
    // Note: currently, UnitType.CAT.visionConeRadiusSquared() returns 17
    public static final int CAT_VISION_RADIUS_PLUS_TWO_MOVES = 34;
    public static final int CAT_VISION_RADIUS_PLUS_ADJACENT = 20;
    public static final int CAT_VISION_RADIUS = 10;

    public static final int MAX_BYTECODE = 7000;

    @Override
    public NodeDistribution getSubNodes() throws GameActionException {
        // If we are within 34 distanceSquared of a cat, we could theoretically move
        // into its vision range next turn
        MapLocation myLoc = Globals.RC.getLocation();
        if (!Move.canMove() || Globals.enemyCats.getSpatialStorage().isEmpty()
                || convertBottomLeftCatLocToRealCatLoc(Globals.enemyCats.getSpatialStorage().getClosest(myLoc), myLoc)
                        .distanceSquaredTo(myLoc) > CAT_VISION_RADIUS_PLUS_TWO_MOVES
                || Clock.getBytecodesLeft() < MAX_BYTECODE) {
            return NodeDistribution.EMPTY;
        }
        Debugger.setDebugString("cat");

        // Doesn't handle the edge case where the closest cat is out of vision, but a
        // further cat is in vision (due to vision cone angles)
        MapLocation catLoc = convertBottomLeftCatLocToRealCatLoc(
                Globals.enemyCats.getSpatialStorage().getClosest(myLoc), myLoc);

        // Is cat within our vision?
        if (Globals.RC.canSenseRobotAtLocation(catLoc)) {
            // Pretty sure just sensing the cat is more efficient than iterating through the
            // nearbyRobots array
            try {
                RobotInfo catInfo = Globals.RC.senseRobotAtLocation(catLoc);

                // Can cat see us?
                if (Globals.canSee180(catInfo.getLocation(), catInfo.getDirection(), myLoc)) {
                    // Chances are, cat is locked onto us

                    // Squeak the cat's location
                    Comms.squeakCat(catInfo, 1, 1);

                    if (Globals.enemyRatKings.getSpatialStorage().isEmpty()) {
                        // Run away from nearest ally king
                        Debugger.appendDebugString(
                                "baitaway" + Globals.kingLocations.get().getClosest(myLoc).directionTo(myLoc));
                        return baitCat(Globals.kingLocations.get().getClosest(myLoc).directionTo(myLoc), catLoc);
                    } else {
                        // Run towards nearest enemy king
                        Debugger.appendDebugString("baittowards");
                        return baitCat(myLoc.directionTo(Globals.enemyRatKings.getSpatialStorage().getClosest(myLoc)),
                                catLoc);
                    }
                }
            } catch (Exception e) {
            }

            // Cat can't see us
            if (myLoc.distanceSquaredTo(catLoc) > CAT_VISION_RADIUS) {
                // We are outside the cat's vision radius
                Debugger.appendDebugString("avoid (can't see us)");
                return avoidCats();
            }

            // Cat can't see us, but we are within its vision radius
            // This means we are behind it
            Debugger.appendDebugString("sneak");
            return sneakAwayFromCats();
        }

        // Cat isn't within our vision
        if (myLoc.distanceSquaredTo(catLoc) > CAT_VISION_RADIUS) {
            Debugger.appendDebugString("avoid (can't see it)");
            return avoidCats();
        } else {
            if (Globals.enemyRatKings.getSpatialStorage().isEmpty()) {
                // Run away from nearest ally king
                try {
                    Debugger.appendDebugString(
                            "baitaway (can't see) " + Globals.kingLocations.get().getClosest(myLoc).directionTo(myLoc));
                    return baitCat(Globals.kingLocations.get().getClosest(myLoc).directionTo(myLoc), catLoc);
                } catch (Exception e) {
                }
            } else {
                // Run towards nearest enemy king
                Debugger.appendDebugString("baittowards (can't see) ");
                return baitCat(myLoc.directionTo(Globals.enemyRatKings.getSpatialStorage().getClosest(myLoc)), catLoc);
            }
        }
        return NodeDistribution.EMPTY;
    }

    /**
     * Method that returns the movement distribution to bait a Cat
     * Assumes we are already in its vision
     * We never want to move in a direction that is similar to d.opposite()
     * (The whole objective is to bait the cat away from d.opposite())
     * Additionally, we can leverage the fact that the cat is righthanded by
     * favoring moving to locations on its left
     * Finally, we want to avoid moving to locations adjacent to the cat (so we
     * don't get instakilled)
     */
    private NodeDistribution baitCat(Direction d, MapLocation catLoc) {
        Direction[] validDirections = { d, d.rotateRight(), d.rotateLeft(), d.rotateRight().rotateRight(),
                d.rotateLeft().rotateLeft() };
        int[] weights = { 2, 2, 2, 1, 1 };
        MapLocation myLoc = Globals.RC.getLocation();
        // MapLocation catLoc =
        // convertBottomLeftCatLocToRealCatLoc(catInfo.getLocation(), myLoc);
        Direction myLocToCatLoc = myLoc.directionTo(catLoc);

        try {
            Globals.RC.setIndicatorDot(catLoc, 255, 0, 0);
        } catch (Exception e) {
        }

        for (int i = validDirections.length; --i >= 0;) {
            if (!Move.get(validDirections[i]).canRun() || myLoc.add(validDirections[i]).isAdjacentTo(catLoc)) {
                // We do not want to move to a location that is adjacent to a cat ever
                // Cat's instakill when they step on baby rats
                weights[i] = 0;
                continue;
            }
            if (validDirections[i] == myLocToCatLoc.rotateRight()
                    || validDirections[i] == myLocToCatLoc.rotateRight().rotateRight()
                    || validDirections[i] == myLocToCatLoc.rotateRight().rotateRight().rotateRight()) {
                // Favor righthanded moves (cat is also righthanded)
                ++weights[i];
            }
        }

        PathfindMove[] nodes = { PathfindMove.get(myLoc.add(d)), PathfindMove.get(myLoc.add(d.rotateRight())),
                PathfindMove.get(myLoc.add(d.rotateLeft())),
                PathfindMove.get(myLoc.add(d.rotateRight().rotateRight())),
                PathfindMove.get(myLoc.add(d.rotateLeft().rotateLeft())) };

        Debugger.showClock("baitCat");
        return new NodeDistribution(nodes, weights);
    }

    /**
     * Simple method that returns a movement distribution that tries to keep us out
     * of cats' vision range
     * Assumes we are already out of the cat's vision range
     * It is likely we call this when the cat isn't in our vision
     * Takes into account the recency of the cat's location
     */
    private NodeDistribution avoidCats() throws GameActionException {
        Direction[] directions = Direction.values();
        final int MAX_WEIGHT = 20; // TODO: adjust this value to be the age of a cat location where we start
                                   // ignoring it
        int[] weights = { MAX_WEIGHT, MAX_WEIGHT, MAX_WEIGHT, MAX_WEIGHT, MAX_WEIGHT, MAX_WEIGHT, MAX_WEIGHT,
                MAX_WEIGHT };
        // Only 8 because we want to exclude Direction.CENTER

        PathfindMove[] nodes = new PathfindMove[weights.length];
        MapLocation myLoc = Globals.RC.getLocation();
        // Only take into account the nearest 2 cats (for bytecode purposes)
        MapLocation catLoc1 = convertBottomLeftCatLocToRealCatLoc(
                Globals.enemyCats.getSpatialStorage().getClosest(myLoc), myLoc);
        MapLocation catLoc2 = convertBottomLeftCatLocToRealCatLoc(
                Globals.enemyCats.getSpatialStorage().getNthNearest(myLoc, 2), myLoc);

        for (int i = weights.length; --i >= 0;) {
            nodes[i] = PathfindMove.get(myLoc.add(directions[i]));
            if (!Move.get(directions[i]).canRun()) {
                weights[i] = 0;
                continue;
            }
            // age = how many rounds since the cat was last seen
            int age = Globals.enemyCats.getLastUpdate(Globals.enemyCats.getID(catLoc1));
            try {
                Globals.RC.setIndicatorDot(catLoc1, 255, 0, 255);
            } catch (Exception e) {
            }
            int moveLocDistanceSquaredToCat = myLoc.add(directions[i]).distanceSquaredTo(catLoc1);
            if (moveLocDistanceSquaredToCat <= CAT_VISION_RADIUS) {
                // formula that divides weights[i] (originally set to MAX_WEIGHTS) by a value
                // that decreases as age increases
                // we want weights[i]=0 at age=0
                // and we want weights[i] = MAX_WEIGHTS at age=MAX_WEIGHTS
                weights[i] /= Math.max(MAX_WEIGHT + 1 - age, 1);
            } else if (moveLocDistanceSquaredToCat <= CAT_VISION_RADIUS_PLUS_ADJACENT) {
                // being cat vision radius-adjacent is bad, but not as bad as being within the
                // cat vision radius
                weights[i] /= Math.max(MAX_WEIGHT / 2 - age, 1);
            }

            if (catLoc2 == null)
                continue;
            // age = how many rounds since the cat was last seen
            age = Globals.enemyCats.getLastUpdate(Globals.enemyCats.getID(catLoc2));
            try {
                Globals.RC.setIndicatorDot(catLoc2, 255, 0, 255);
            } catch (Exception e) {
            }
            moveLocDistanceSquaredToCat = myLoc.add(directions[i]).distanceSquaredTo(catLoc2);
            if (moveLocDistanceSquaredToCat <= CAT_VISION_RADIUS) {
                // formula that divides weights[i] (originally set to MAX_WEIGHTS) by a value
                // that decreases as age increases
                // we want weights[i]=0 at age=0
                // and we want weights[i] = MAX_WEIGHTS at age=MAX_WEIGHTS
                weights[i] /= Math.max(MAX_WEIGHT + 1 - age, 1);
            } else if (moveLocDistanceSquaredToCat <= CAT_VISION_RADIUS_PLUS_ADJACENT) {
                // being cat vision radius-adjacent is bad, but not as bad as being within the
                // cat vision radius
                weights[i] /= Math.max(MAX_WEIGHT / 2 - age, 1);
            }
        }
        Debugger.showClock("avoidCat");
        return new NodeDistribution(nodes, weights);
    }

    /**
     * Simple method that returns a movement distribution that tries to move us out
     * of cats' vision range
     * Assumes we are in the cat's vision range, but out of its vision cone/angle
     * It is possible we call this when the cat isn't in our vision
     * Takes into account the recency of the cat's location
     */
    private NodeDistribution sneakAwayFromCats() throws GameActionException {
        Direction[] directions = Direction.values();
        final int MAX_WEIGHT = 20; // TODO: adjust this value to be the age of a cat location where we start
                                   // ignoring it
        int[] weights = { MAX_WEIGHT, MAX_WEIGHT, MAX_WEIGHT, MAX_WEIGHT, MAX_WEIGHT, MAX_WEIGHT, MAX_WEIGHT,
                MAX_WEIGHT };
        // Only 8 because we want to exclude Direction.CENTER

        PathfindMove[] nodes = new PathfindMove[weights.length];
        MapLocation myLoc = Globals.RC.getLocation();
        // Only take into account the nearest 2 cats (for bytecode purposes)
        MapLocation catLoc1 = convertBottomLeftCatLocToRealCatLoc(
                Globals.enemyCats.getSpatialStorage().getClosest(myLoc), myLoc);
        MapLocation catLoc2 = convertBottomLeftCatLocToRealCatLoc(
                Globals.enemyCats.getSpatialStorage().getNthNearest(myLoc, 2), myLoc);

        for (int i = weights.length; --i >= 0;) {
            nodes[i] = PathfindMove.get(myLoc.add(directions[i]));
            if (!Move.get(directions[i]).canRun()) {
                weights[i] = 0;
                continue;
            }
            // age = how many rounds since the cat was last seen
            int age = Globals.enemyCats.getLastUpdate(Globals.enemyCats.getID(catLoc1));
            try {
                Globals.RC.setIndicatorDot(catLoc1, 0, 0, 255);
            } catch (Exception e) {
            }
            int myLocDistanceSquaredToCat = myLoc.distanceSquaredTo(catLoc1);
            int moveLocDistanceSquaredToCat = myLoc.add(directions[i]).distanceSquaredTo(catLoc1);
            if (myLocDistanceSquaredToCat >= moveLocDistanceSquaredToCat) {
                // formula that divides weights[i] (originally set to MAX_WEIGHTS) by a value
                // that decreases as age increases
                // we want weights[i]=0 at age=0
                // and we want weights[i] = MAX_WEIGHTS at age=MAX_WEIGHTS
                weights[i] /= Math.max(MAX_WEIGHT + 1 - age, 1);
            }

            if (catLoc2 == null)
                continue;
            // age = how many rounds since the cat was last seen
            age = Globals.enemyCats.getLastUpdate(Globals.enemyCats.getID(catLoc2));
            try {
                Globals.RC.setIndicatorDot(catLoc2, 0, 0, 255);
            } catch (Exception e) {
            }
            myLocDistanceSquaredToCat = myLoc.distanceSquaredTo(catLoc2);
            moveLocDistanceSquaredToCat = myLoc.add(directions[i]).distanceSquaredTo(catLoc2);
            if (myLocDistanceSquaredToCat >= moveLocDistanceSquaredToCat) {
                // formula that divides weights[i] (originally set to MAX_WEIGHTS) by a value
                // that decreases as age increases
                // we want weights[i]=0 at age=0
                // and we want weights[i] = MAX_WEIGHTS at age=MAX_WEIGHTS
                weights[i] /= Math.max(MAX_WEIGHT + 1 - age, 1);
            }
        }
        // Debugger.showClock("sneakAway");
        return new NodeDistribution(nodes, weights);
    }

    private MapLocation convertBottomLeftCatLocToRealCatLoc(MapLocation catLoc, MapLocation myLoc) {
        // Returns the cat component that is closest to us
        // Input param catLoc is the bottom left corner of the cat
        if (catLoc == null)
            return null;
        int dx = myLoc.x - catLoc.x;
        int dy = myLoc.y - catLoc.y;

        if (dx > 0) {
            catLoc = catLoc.add(Direction.EAST);
        }
        if (dy > 0) {
            catLoc = catLoc.add(Direction.NORTH);
        }
        return catLoc;
    }

}
