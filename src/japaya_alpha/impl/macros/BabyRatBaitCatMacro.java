package japaya_alpha.impl.macros;

import battlecode.common.*;
import japaya_alpha.goalplans.Cost;
import japaya_alpha.goalplans.Macro;
import japaya_alpha.impl.Globals;
import japaya_alpha.util.Debugger;
import japaya_alpha.util.FastMath;
import japaya_alpha.util.SymmetryManager;

public class BabyRatBaitCatMacro extends Macro {

    // When backtracktimer hits 2, we move back to the point where we last saw the
    // cat to confirm that it's still following
    private int backTrackTimer = 0;
    private int catId = -1;

    // If we have multiple cats on our trail, we bail (for now)
    private boolean multipleCats = false;

    // We need a way of tracking if the cat is no longer following us
    private boolean lostCat = false;

    private MapLocation destination;
    private boolean destinationIsExplore = false;

    public BabyRatBaitCatMacro() {
        // TODO: remove the "action" tag if we're ever going to use this macro in
        // decision-making
        super("movement", "action");
        // baiting technically doesn't require action
        // but I'll hard code in some super basic attacking logic while I'm at it.
    }

    @Override
    public void runImpl() throws GameActionException {
        MapLocation myLoc = Globals.RC.getLocation();
        if (Globals.getEnemyRatKings().isEmpty()) {
            // set destination to explore location
            SymmetryManager.getBestExpectedTarget();
            if(SymmetryManager.bestTarget!=null){
                destination = SymmetryManager.bestTarget;
            }else if (!destinationIsExplore || Globals.RC.canSenseLocation(destination)) {
                destination = getNewExploreLoc();
            }
            destinationIsExplore = true;
        } else {
            destination = Globals.getEnemyRatKings().getClosest(myLoc);
            destinationIsExplore = false;
        }

        try {
            Globals.RC.setIndicatorDot(destination, 0, 255, 0);
        } catch (GameActionException e) {
            System.out.println("Destination off the map: " + destination);
        }

        MapLocation catLoc = null;
        RobotInfo catInfo = null;
        // First, check if we can see the cat
        RobotInfo[] nearbyRobots = Globals.getNearbyRobots();
        for (int i = nearbyRobots.length; --i >= 0;) {
            if (nearbyRobots[i].getType() == UnitType.CAT) {
                if (catId == -1) {
                    catId = nearbyRobots[i].getID();
                }
                if (nearbyRobots[i].getID() != catId) {
                    multipleCats = true;
                } else {
                    catLoc = nearbyRobots[i].getLocation();
                    catInfo = nearbyRobots[i];
                }
            }
        }

        // If backTrackTimer is 1 or 2, we aren't worried if the cat isn't in our vision
        // If backTrackTime is 0 though, we expect to see the cat. If we don't, we lost
        // the cat
        if (catLoc == null && backTrackTimer == 0) {
            lostCat = true;
            return;
        }

        // get catLoc from globals if it is null
        if (catLoc == null) {
            // TODO add in the globals call here
            catLoc = Globals.getCats().getClosest(myLoc);
        }

        // at this point in the code, catLoc is the bottom left corner
        // adjust the catLoc to be its corner that is closest to us
        catLoc = getNearestCatComponent(catLoc, myLoc);

        try {
            Globals.RC.setIndicatorDot(catLoc, 255, 0, 0);
        } catch (GameActionException e) {
            System.out.println("CatLoc off the map: " + destination);
        }

        Debugger.appendDebugString("backTrackTimer: " + backTrackTimer);
        switch (backTrackTimer) {
            case -1:
                // This is the diagonalization case
                // we always want to move away from the cat
                moveAwayFromCat(catLoc);

                backTrackTimer = 1;
                break;
            case 0:
                // Note that for case 0, we are guaranteed to see the cat (because we have a
                // check earlier that assumes we've lost the cat if we're on backTrackTimer 0
                // and we don't see a cat)
                // First, check that the cat is actually looking at us
                if (!Globals.canSeeMe(catInfo)) {
                    // Squeak to get its attention
                    Globals.RC.squeak(0); // TODO: replace with empty squeak method
                }
                // Check how deep we are into the cat's vision

                // If we are at least 2 tiles deep into the cat's vision, move away
                if (myLoc.distanceSquaredTo(catLoc) <= 5) {
                    moveAwayFromCat(catLoc);
                    backTrackTimer = 1;
                    break;
                }
                // If we are on the edge of the cat's vision, diagonalize
                if (myLoc.distanceSquaredTo(catLoc) < UnitType.CAT.getVisionRadiusSquared()) {
                    diagonalizeFromCat(catLoc);
                    backTrackTimer = -1;
                    break;
                }
                // We are outside of the cat's vision, move in
                // Move towards cat
                Globals.BUG_NAV.moveTo(catLoc);
                backTrackTimer = 0;
                break;

            case 1:
                // Move away from cat
                moveAwayFromCat(catLoc);
                backTrackTimer = 2;
                break;

            case 2:
                // Move towards cat
                Globals.BUG_NAV.moveTo(catLoc);
                backTrackTimer = 0;
                break;

        }
    }

    // Input param catLoc is the cat's bottom left corner
    // Returns the corner of the cat that is closest to myLoc
    private MapLocation getNearestCatComponent(MapLocation catLoc, MapLocation myLoc) {
        MapLocation catTopLeft = catLoc.add(Direction.NORTH);
        MapLocation catTopRight = catLoc.add(Direction.NORTHEAST);
        MapLocation catBottomRight = catLoc.add(Direction.EAST);
        int minDistance = myLoc.distanceSquaredTo(catLoc);
        if (myLoc.distanceSquaredTo(catTopLeft) < minDistance) {
            catLoc = catTopLeft;
            minDistance = myLoc.distanceSquaredTo(catTopLeft);
        }
        if (myLoc.distanceSquaredTo(catTopRight) < minDistance) {
            catLoc = catTopRight;
            minDistance = myLoc.distanceSquaredTo(catTopRight);
        }
        if (myLoc.distanceSquaredTo(catBottomRight) < minDistance) {
            catLoc = catBottomRight;
            minDistance = myLoc.distanceSquaredTo(catBottomRight);
        }
        return catLoc;
    }

    private MapLocation getNewExploreLoc() {
        int x = Globals.FASTMATH.nextIntBounded(Globals.RC.getMapWidth());
        int y = Globals.FASTMATH.nextIntBounded(Globals.RC.getMapHeight());
        return new MapLocation(x, y);
    }

    private void moveAwayFromCat(MapLocation catLoc) throws GameActionException {
        /**
         * Our #1 priority is to always make a movement no matter what
         * Our #2 priority is to always increase our distance from the cat
         * Our #3 priority is actually reaching our goal destination
         * 
         * This strange priority list means that we will likely pathfind very badly
         * However, this is fine, since we don't care that much about actually reaching
         * a destination
         * We are happy just keeping the cats occupied
         */
        if (!Globals.RC.isTurningReady()) {
            Debugger.error("Cat-baiting rat couldn't turn");
            if (Globals.RC.canMoveForward()) {
                Globals.RC.canMoveForward();
            }
        }

        MapLocation myLoc = Globals.RC.getLocation();
        Direction[] directions = Direction.values();
        int[] scores = { 0, 0, 0, 0, 0, 0, 0, 0 };
        for (int i = 8; --i >= 0;) {
            if (directions[i] == Direction.CENTER || !Globals.RC.canMove(directions[i])) {
                // Not moving is bad
                scores[i] = -999999;
                continue;
            }

            if (Globals.FASTMATH.chebyshevDistance(myLoc.add(directions[i]), catLoc) > Globals.FASTMATH
                    .chebyshevDistance(myLoc,
                            catLoc)) {
                // Moving away from cat is good
                scores[i] = 999999;
            }

            // Give locations that are closer to our destination a higher score
            scores[i] += (Globals.FASTMATH.chebyshevDistance(new MapLocation(0, 0),
                    new MapLocation(Globals.RC.getMapHeight(), Globals.RC.getMapWidth()))
                    - Globals.FASTMATH.chebyshevDistance(myLoc.add(directions[i]), destination));
        }

        Debugger.appendDebugString("Best moveaway direction: [" + scores[0] + ", " + scores[1] + ", " + scores[2] + ", "
                + scores[3] + ", " + scores[4] + ", " + scores[5] + ", " + scores[6] + ", " + scores[7] + "]");

        // TODO: break ties to play into cats being right-handed
        int bestScore = scores[0];
        Direction bestDirection = directions[0];
        if (scores[1] > bestScore) {
            bestDirection = directions[1];
            bestScore = scores[1];
        }
        if (scores[2] > bestScore) {
            bestDirection = directions[2];
            bestScore = scores[2];
        }
        if (scores[3] > bestScore) {
            bestDirection = directions[3];
            bestScore = scores[3];
        }
        if (scores[4] > bestScore) {
            bestDirection = directions[4];
            bestScore = scores[4];
        }
        if (scores[5] > bestScore) {
            bestDirection = directions[5];
            bestScore = scores[5];
        }
        if (scores[6] > bestScore) {
            bestDirection = directions[6];
            bestScore = scores[6];
        }
        if (scores[7] > bestScore) {
            bestDirection = directions[7];
            bestScore = scores[7];
        }

        if (Globals.RC.canMove(bestDirection)) {
            Globals.RC.turn(bestDirection);
            Globals.RC.move(bestDirection);
        }
    }

    private void diagonalizeFromCat(MapLocation catLoc) throws GameActionException {
        /**
         * Our #1 priority is to always make a movement no matter what
         * Our #2 priority is to always keep our distance from the cat THE SAME AS LAST
         * TURN
         * Our #3 priority is actually reaching our goal destination
         * 
         * This strange priority list means that we will likely pathfind very badly
         * However, this is fine, since we don't care that much about actually reaching
         * a destination
         * We are happy just keeping the cats occupied
         */
        if (!Globals.RC.isTurningReady()) {
            Debugger.error("Cat-baiting rat couldn't turn");
            if (Globals.RC.canMoveForward()) {
                Globals.RC.canMoveForward();
            }
        }

        MapLocation myLoc = Globals.RC.getLocation();
        Direction[] directions = Direction.values();
        int[] scores = { 0, 0, 0, 0, 0, 0, 0, 0 };
        for (int i = 8; --i >= 0;) {
            if (directions[i] == Direction.CENTER || !Globals.RC.canMove(directions[i])) {
                // Not moving is bad
                scores[i] = -999999;
                continue;
            }

            int distanceSquaredToCat = myLoc.add(directions[i]).distanceSquaredTo(catLoc);
            if (distanceSquaredToCat < UnitType.CAT.getVisionRadiusSquared() && distanceSquaredToCat > 5) {
                // Keeping the same distance from cat is good
                scores[i] = 999999;
            }

            // Give locations that are closer to our destination a higher score
            scores[i] += (Globals.FASTMATH.chebyshevDistance(new MapLocation(0, 0),
                    new MapLocation(Globals.RC.getMapHeight(), Globals.RC.getMapWidth()))
                    - Globals.FASTMATH.chebyshevDistance(myLoc.add(directions[i]), destination));
        }

        // TODO: break ties to play into cats being right-handed
        int bestScore = scores[0];
        Direction bestDirection = directions[0];
        if (scores[1] > bestScore) {
            bestDirection = directions[1];
            bestScore = scores[1];
        }
        if (scores[2] > bestScore) {
            bestDirection = directions[2];
            bestScore = scores[2];
        }
        if (scores[3] > bestScore) {
            bestDirection = directions[3];
            bestScore = scores[3];
        }
        if (scores[4] > bestScore) {
            bestDirection = directions[4];
            bestScore = scores[4];
        }
        if (scores[5] > bestScore) {
            bestDirection = directions[5];
            bestScore = scores[5];
        }
        if (scores[6] > bestScore) {
            bestDirection = directions[6];
            bestScore = scores[6];
        }
        if (scores[7] > bestScore) {
            bestDirection = directions[7];
            bestScore = scores[7];
        }

        Debugger.appendDebugString("Best diagonalize direction: [" + scores[0] + ", " + scores[1] + ", " + scores[2]
                + ", " + scores[3] + ", " + scores[4] + ", " + scores[5] + ", " + scores[6] + ", " + scores[7] + "]");

        if (Globals.RC.canMove(bestDirection)) {
            Globals.RC.turn(bestDirection);
            Globals.RC.move(bestDirection);
        }
    }

    @Override
    public void updateCost() {
        // cost doesn't matter, this is the only thing we will be doing for now
        this.risk.values[0] = 1;
        this.risk.values[1] = 1;
    }

    @Override
    public void updateRisk() {
        // risk doesn't matter, this is the only thing we will be doing for now

        // make a way to bail if we have multiple cats on our trail
        if (multipleCats || lostCat) {
            this.risk.values[0] = 99999;
        } else {
            this.risk.values[0] = 0;
        }

    }

    @Override
    public String toString() {
        return "{Baiting cat " + catId + " to " + destination + "}";
    }
}
