package gorgonzola.goals;

import battlecode.common.*;

import gorgonzola.*;
import gorgonzola.util.Vision;

public class AvoidCat {

    // TODO: change if Teh Devs ever change cat vision radius
    // Note: currently, UnitType.CAT.visionConeRadiusSquared() returns 17
    public static final int CAT_VISION_RADIUS_PLUS_TWO_MOVES = 34;
    public static final int CAT_VISION_RADIUS_PLUS_ADJACENT = 20;
    public static final int CAT_VISION_RADIUS = 10;

    public static void evaluate(int weight) throws GameActionException {
        // If we are within 34 distanceSquared of a cat, we could theoretically move
        // into its vision range next turn
        MapLocation myLoc = Globals.RC.getLocation();
        if (Globals.cats.get().isEmpty()) {
            return;
        }

        MapLocation closestCat = Globals.cats.get().getClosest(Globals.RC.getLocation());

        if (convertBottomLeftCatLocToRealCatLoc(closestCat, myLoc)
                .distanceSquaredTo(myLoc) > CAT_VISION_RADIUS_PLUS_TWO_MOVES) {
            return;
        }

        // Doesn't handle the edge case where the closest cat is out of vision, but a
        // further cat is in vision (due to vision cone angles)
        MapLocation catLoc = convertBottomLeftCatLocToRealCatLoc(closestCat, myLoc);

        if (Globals.RC.getType() == UnitType.RAT_KING) {
            Globals.RC.setIndicatorString("AHHH! Cat sees us!");
            // Place dirt/trap
            MapLocation buildLoc1 = myLoc.add(myLoc.directionTo(catLoc)).add(myLoc.directionTo(catLoc));
            MapLocation buildLoc2 = myLoc.add(myLoc.directionTo(catLoc))
                    .add(myLoc.directionTo(catLoc).rotateRight());
            MapLocation buildLoc3 = myLoc.add(myLoc.directionTo(catLoc))
                    .add(myLoc.directionTo(catLoc).rotateLeft());
            if (Globals.RC.canPlaceCatTrap(buildLoc1)) {
                Actions.pushAction((char) weight, Actions.ID.PLACE_CAT_TRAP, buildLoc1);
            }
            if (Globals.RC.canPlaceCatTrap(buildLoc2)) {
                Actions.pushAction((char) (weight - 1), Actions.ID.PLACE_CAT_TRAP, buildLoc2);
            }
            if (Globals.RC.canPlaceCatTrap(buildLoc3)) {
                Actions.pushAction((char) (weight - 1), Actions.ID.PLACE_CAT_TRAP, buildLoc3);
            }
            if (catLoc.distanceSquaredTo(myLoc) < 5) {
                if (Globals.RC.canPlaceDirt(buildLoc1)) {
                    Actions.pushAction((char) (weight - 2), Actions.ID.PLACE_DIRT, buildLoc1);
                }
                if (Globals.RC.canPlaceDirt(buildLoc2)) {
                    Actions.pushAction((char) (weight - 3), Actions.ID.PLACE_DIRT, buildLoc2);
                }
                if (Globals.RC.canPlaceDirt(buildLoc3)) {
                    Actions.pushAction((char) (weight - 3), Actions.ID.PLACE_DIRT, buildLoc3);
                }
            }

            // Rat kings always want to run away
            // sneakAwayFromCats should do that
            if (Actions.canMove()) {
                sneakAwayFromCats(weight);
                return;
            }
        }
        if (!Actions.canMove()) {
            return;
        }
        // Is cat within our vision?
        if (Globals.RC.canSenseRobotAtLocation(catLoc)) {
            // Pretty sure just sensing the cat is more efficient than iterating through the
            // nearbyRobots array
            RobotInfo catInfo = Globals.RC.senseRobotAtLocation(catLoc);

            // Can cat see us?
            if (Vision.canSee180(catInfo.getLocation(), catInfo.getDirection(), myLoc)) {
                // Chances are, cat is locked onto us
                // Squeak the cat's location
                SqueakComms.squeakCat(catInfo.getID(), catInfo.getLocation());
                // Try building a cat trap
                MapLocation buildLoc1 = myLoc.add(myLoc.directionTo(catLoc));
                MapLocation buildLoc2 = myLoc.add(myLoc.directionTo(catLoc).rotateRight());
                MapLocation buildLoc3 = myLoc.add(myLoc.directionTo(catLoc).rotateLeft());
                if (Globals.RC.canPlaceCatTrap(buildLoc1)) {
                    Actions.pushAction((char) weight, Actions.ID.PLACE_CAT_TRAP, buildLoc1);
                    weight /= 2;
                }
                if (Globals.RC.canPlaceCatTrap(buildLoc2)) {
                    Actions.pushAction((char) (weight), Actions.ID.PLACE_CAT_TRAP, buildLoc2);
                    weight /= 2;
                }
                if (Globals.RC.canPlaceCatTrap(buildLoc3)) {
                    Actions.pushAction((char) (weight), Actions.ID.PLACE_CAT_TRAP, buildLoc3);
                    weight /= 2;
                }
                if (Globals.enemyRatKings.get().isEmpty()) {
                    // Run away from nearest ally king
                    baitCat(weight, Globals.allyRatKings.get().getClosest(myLoc).directionTo(myLoc), catLoc);
                    return;
                } else {
                    // Run towards nearest enemy king
                    baitCat(weight, myLoc.directionTo(Globals.enemyRatKings.get().getClosest(myLoc)),
                            catLoc);
                    return;
                }

            }

            // Cat can't see us
            if (myLoc.distanceSquaredTo(catLoc) > CAT_VISION_RADIUS) {
                // We are outside the cat's vision radius
                //avoidCats(weight);
                return;
            }

            // Cat can't see us, but we are within its vision radius
            // This means we are behind it
            //sneakAwayFromCats(weight);
            return;
        }

        // Cat isn't within our vision
        if (myLoc.distanceSquaredTo(catLoc) > CAT_VISION_RADIUS) {
            //avoidCats(weight);
            return;
        } else {
            if (Globals.enemyRatKings.get().isEmpty()) {
                // Run away from nearest ally king
                //baitCat(weight, Globals.allyRatKings.get().getClosest(myLoc).directionTo(myLoc), catLoc);
                return;
            } else {
                // Run towards nearest enemy king
                //baitCat(weight, myLoc.directionTo(Globals.enemyRatKings.get().getClosest(myLoc)), catLoc);
                return;
            }
        }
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
    private static void baitCat(int weight, Direction d, MapLocation catLoc) {
        Direction[] validDirections = { d, d.rotateRight(), d.rotateLeft(), d.rotateRight().rotateRight(),
                d.rotateLeft().rotateLeft() };
        int[] weights = { 2, 2, 2, 1, 1 };
        int maxWeight = 2;
        MapLocation myLoc = Globals.RC.getLocation();
        // MapLocation catLoc =
        // convertBottomLeftCatLocToRealCatLoc(catInfo.getLocation(), myLoc);
        Direction myLocToCatLoc = myLoc.directionTo(catLoc);

        for (int i = validDirections.length; --i >= 0;) {
            if (!Actions.canMove(validDirections[i]) || myLoc.add(validDirections[i]).isAdjacentTo(catLoc)) {
                // We do not want to move to a location that is adjacent to a cat ever
                // Cat's instakill when they step on baby rats
                weights[i] = 0;
                continue;
            }
            if (validDirections[i] == myLocToCatLoc.rotateRight()
                    || validDirections[i] == myLocToCatLoc.rotateRight().rotateRight()
                    || validDirections[i] == myLocToCatLoc.rotateRight().rotateRight().rotateRight()) {
                // Favor righthanded moves (cat is also righthanded)
                maxWeight = Math.max(++weights[i], maxWeight);
            }
        }

        if (weights[0] != 0) {
            Actions.pushAction((char) (weights[0] * weight / maxWeight), Actions.ID.MOVE, validDirections[0]);
        }
        if (weights[1] != 0) {
            Actions.pushAction((char) (weights[1] * weight / maxWeight), Actions.ID.MOVE, validDirections[1]);
        }
        if (weights[2] != 0) {
            Actions.pushAction((char) (weights[2] * weight / maxWeight), Actions.ID.MOVE, validDirections[2]);
        }
        if (weights[3] != 0) {
            Actions.pushAction((char) (weights[3] * weight / maxWeight), Actions.ID.MOVE, validDirections[3]);
        }
        if (weights[4] != 0) {
            Actions.pushAction((char) (weights[4] * weight / maxWeight), Actions.ID.MOVE, validDirections[4]);
        }
    }

    /**
     * Simple method that returns a movement distribution that tries to keep us out
     * of cats' vision range
     * Assumes we are already out of the cat's vision range
     * It is likely we call this when the cat isn't in our vision
     * Takes into account the recency of the cat's location
     */
    private static void avoidCats(int weight) throws GameActionException {
        Direction[] directions = Direction.values();
        int[] weights = { weight, weight, weight, weight, weight, weight, weight,
                weight };
        // Only 8 because we want to exclude Direction.CENTER

        MapLocation myLoc = Globals.RC.getLocation();
        // Only take into account the nearest 2 cats (for bytecode purposes)
        MapLocation catLoc1 = convertBottomLeftCatLocToRealCatLoc(
                Globals.cats.get().getClosest(myLoc), myLoc);
        MapLocation catLoc2 = convertBottomLeftCatLocToRealCatLoc(
                Globals.cats.get().getClosestExcluding(myLoc, catLoc1), myLoc);

        for (int i = weights.length; --i >= 0;) {
            if (!Actions.canMove(directions[i])) {
                weights[i] = 0;
                continue;
            }
            // age = how many rounds since the cat was last seen
            int age = Globals.cats.get().getLastUpdate(catLoc1);
            int moveLocDistanceSquaredToCat = myLoc.add(directions[i]).distanceSquaredTo(catLoc1);
            if (moveLocDistanceSquaredToCat <= CAT_VISION_RADIUS) {
                // formula that divides weights[i] (originally set to MAX_WEIGHTS) by a value
                // that decreases as age increases
                // we want weights[i]=0 at age=0
                // and we want weights[i] = MAX_WEIGHTS at age=MAX_WEIGHTS
                weights[i] /= Math.max(weight + 1 - age, 1);
            } else if (moveLocDistanceSquaredToCat <= CAT_VISION_RADIUS_PLUS_ADJACENT) {
                // being cat vision radius-adjacent is bad, but not as bad as being within the
                // cat vision radius
                weights[i] /= Math.max(weight / 2 - age, 1);
            }

            if (catLoc2 == null)
                continue;
            // age = how many rounds since the cat was last seen
            age = Globals.cats.get().getLastUpdate(catLoc2);
            moveLocDistanceSquaredToCat = myLoc.add(directions[i]).distanceSquaredTo(catLoc2);
            if (moveLocDistanceSquaredToCat <= CAT_VISION_RADIUS) {
                // formula that divides weights[i] (originally set to MAX_WEIGHTS) by a value
                // that decreases as age increases
                // we want weights[i]=0 at age=0
                // and we want weights[i] = MAX_WEIGHTS at age=MAX_WEIGHTS
                weights[i] /= Math.max(weight + 1 - age, 1);
            } else if (moveLocDistanceSquaredToCat <= CAT_VISION_RADIUS_PLUS_ADJACENT) {
                // being cat vision radius-adjacent is bad, but not as bad as being within the
                // cat vision radius
                weights[i] /= Math.max(weight / 2 - age, 1);
            }
        }

        if (weights[0] != 0) {
            Actions.pushAction((char) weights[0], Actions.ID.MOVE, directions[0]);
        }
        if (weights[1] != 0) {
            Actions.pushAction((char) weights[1], Actions.ID.MOVE, directions[1]);
        }
        if (weights[2] != 0) {
            Actions.pushAction((char) weights[2], Actions.ID.MOVE, directions[2]);
        }
        if (weights[3] != 0) {
            Actions.pushAction((char) weights[3], Actions.ID.MOVE, directions[3]);
        }
        if (weights[4] != 0) {
            Actions.pushAction((char) weights[4], Actions.ID.MOVE, directions[4]);
        }
        if (weights[5] != 0) {
            Actions.pushAction((char) weights[5], Actions.ID.MOVE, directions[5]);
        }
        if (weights[6] != 0) {
            Actions.pushAction((char) weights[6], Actions.ID.MOVE, directions[6]);
        }
        if (weights[7] != 0) {
            Actions.pushAction((char) weights[7], Actions.ID.MOVE, directions[7]);
        }
    }

    /**
     * Simple method that returns a movement distribution that tries to move us out
     * of cats' vision range
     * Assumes we are in the cat's vision range, but out of its vision cone/angle
     * It is possible we call this when the cat isn't in our vision
     * Takes into account the recency of the cat's location
     */
    private static void sneakAwayFromCats(int weight) throws GameActionException {
        Direction[] directions = Direction.values();
        int[] weights = { weight, weight, weight, weight, weight, weight, weight,
                weight };
        // Only 8 because we want to exclude Direction.CENTER

        MapLocation myLoc = Globals.RC.getLocation();
        // Only take into account the nearest 2 cats (for bytecode purposes)
        MapLocation catLoc1 = convertBottomLeftCatLocToRealCatLoc(
                Globals.cats.get().getClosest(myLoc), myLoc);
        MapLocation catLoc2 = convertBottomLeftCatLocToRealCatLoc(
                Globals.cats.get().getClosestExcluding(myLoc, catLoc1), myLoc);

        for (int i = weights.length; --i >= 0;) {
            if (!Actions.canMove(directions[i])) {
                weights[i] = 0;
                continue;
            }
            // age = how many rounds since the cat was last seen
            int age = Globals.cats.get().getLastUpdate(catLoc1);
            int myLocDistanceSquaredToCat = myLoc.distanceSquaredTo(catLoc1);
            int moveLocDistanceSquaredToCat = myLoc.add(directions[i]).distanceSquaredTo(catLoc1);
            if (myLocDistanceSquaredToCat >= moveLocDistanceSquaredToCat) {
                // formula that divides weights[i] (originally set to MAX_WEIGHTS) by a value
                // that decreases as age increases
                // we want weights[i]=0 at age=0
                // and we want weights[i] = MAX_WEIGHTS at age=MAX_WEIGHTS
                weights[i] /= Math.max(weight + 1 - age, 1);
            }

            if (catLoc2 == null)
                continue;
            // age = how many rounds since the cat was last seen
            age = Globals.cats.get().getLastUpdate(catLoc2);
            myLocDistanceSquaredToCat = myLoc.distanceSquaredTo(catLoc2);
            moveLocDistanceSquaredToCat = myLoc.add(directions[i]).distanceSquaredTo(catLoc2);
            if (myLocDistanceSquaredToCat >= moveLocDistanceSquaredToCat) {
                // formula that divides weights[i] (originally set to MAX_WEIGHTS) by a value
                // that decreases as age increases
                // we want weights[i]=0 at age=0
                // and we want weights[i] = MAX_WEIGHTS at age=MAX_WEIGHTS
                weights[i] /= Math.max(weight + 1 - age, 1);
            }
        }

        if (weights[0] != 0) {
            Actions.pushAction((char) weights[0], Actions.ID.MOVE, directions[0]);
        }
        if (weights[1] != 0) {
            Actions.pushAction((char) weights[1], Actions.ID.MOVE, directions[1]);
        }
        if (weights[2] != 0) {
            Actions.pushAction((char) weights[2], Actions.ID.MOVE, directions[2]);
        }
        if (weights[3] != 0) {
            Actions.pushAction((char) weights[3], Actions.ID.MOVE, directions[3]);
        }
        if (weights[4] != 0) {
            Actions.pushAction((char) weights[4], Actions.ID.MOVE, directions[4]);
        }
        if (weights[5] != 0) {
            Actions.pushAction((char) weights[5], Actions.ID.MOVE, directions[5]);
        }
        if (weights[6] != 0) {
            Actions.pushAction((char) weights[6], Actions.ID.MOVE, directions[6]);
        }
        if (weights[7] != 0) {
            Actions.pushAction((char) weights[7], Actions.ID.MOVE, directions[7]);
        }
    }

    private static MapLocation convertBottomLeftCatLocToRealCatLoc(MapLocation catLoc, MapLocation myLoc) {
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
