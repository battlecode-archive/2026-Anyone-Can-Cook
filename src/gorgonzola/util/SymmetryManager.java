package gorgonzola.util;

import gorgonzola.Globals;

import battlecode.common.*;

// Symmetry manager class stolen from XSquare
// https://github.com/IvanGeffner/BC25/blob/master/basic45/SymmetryManager.java
public class SymmetryManager {

    static final int H = 1, V = 2, R = 4;
    static final int HC = (~H) & 7, VC = (~V) & 7, RC = (~R) & 7;

    static boolean foundH = false, foundR = false, foundV = false;

    static MapLocation base = null;
    static MapLocation bR, bH, bV;

    static int discardedSyms = 0;

    static MapLocation L;
    static int symX, symY;

    static long w, r;

    static long[] mapWalls = new long[60];
    static long[] mapMines = new long[60];
    static long[] mapVision = new long[60];

    static void discardH() {
        discardedSyms |= H;
    }

    static void discardV() {
        discardedSyms |= V;
    }

    static void discardR() {
        discardedSyms |= R;
    }

    public static int getSym() {
        return switch (discardedSyms) {
            case HC -> H;
            case VC -> V;
            case RC -> R;
            default -> 0;
        };
    }

    public static void checkSym() throws GameActionException {
        if (base == null)
            return;
        if (Clock.getBytecodesLeft() < 400)
            return;
        if (getSym() != 0)
            return;
        MapInfo[] infos = Globals.nearbyMapInfos.get();
        for (MapInfo m : infos) {
            if (Clock.getBytecodesLeft() < 400)
                return;
            L = m.getMapLocation();
            mapVision[L.x] |= (1L << L.y);
            w = m.isWall() ? 1L : 0L;
            r = m.hasCheeseMine() ? 1L : 0L;
            mapWalls[L.x] |= (w << L.y);
            mapMines[L.x] |= (r << L.y);
            symX = Globals.RC.getMapWidth() - L.x - 1;
            symY = Globals.RC.getMapHeight() - L.y - 1;
            if (((mapVision[symX] & (1L << L.y)) != 0)
                    && (((mapWalls[symX] >>> L.y) & 1) != w || ((mapMines[symX] >>> L.y) & 1) != r))
                discardH();
            if (((mapVision[L.x] & (1L << symY)) != 0)
                    && (((mapWalls[L.x] >>> symY) & 1) != w || ((mapMines[L.x] >>> symY) & 1) != r))
                discardV();
            if (((mapVision[symX] & (1L << symY)) != 0)
                    && (((mapWalls[symX] >>> symY) & 1) != w || ((mapMines[symX] >>> symY) & 1) != r))
                discardR();
        }
    }

    public static MapLocation getSymmetric(MapLocation loc) {
        return switch (getSym()) {
            case H -> new MapLocation(Globals.RC.getMapWidth() - loc.x - 1, loc.y);
            case V -> new MapLocation(loc.x, Globals.RC.getMapHeight() - loc.y - 1);
            case R -> new MapLocation(Globals.RC.getMapWidth() - loc.x - 1, Globals.RC.getMapHeight() - loc.y - 1);
            default -> null;
        };
    }

    public static boolean isSymmetric(MapLocation loc1, MapLocation loc2){
        MapLocation hSym = new MapLocation(Globals.RC.getMapWidth() - loc1.x - 1, loc1.y);
        MapLocation vSym = new MapLocation(loc1.x, Globals.RC.getMapHeight() - loc1.y - 1);
        MapLocation rSym = new MapLocation(Globals.RC.getMapWidth() - loc1.x - 1, Globals.RC.getMapHeight() - loc1.y - 1);
        //Account for off-by 1
        return loc2.distanceSquaredTo(hSym)<=2 || loc2.distanceSquaredTo(vSym)<=2 || loc2.distanceSquaredTo(rSym)<=2;
    }

    public static void setBase(MapLocation loc) {
        base = loc;
        bR = new MapLocation(Globals.RC.getMapWidth() - base.x - 1, Globals.RC.getMapHeight() - base.y - 1);
        bV = new MapLocation(base.x, Globals.RC.getMapHeight() - base.y - 1);
        bH = new MapLocation(Globals.RC.getMapWidth() - base.x - 1, base.y);
    }

    static MapLocation getTarget() {
        if (base == null)
            return null;
        MapLocation myLoc = Globals.RC.getLocation();
        if ((discardedSyms & R) == 0 && !foundR) {
            if (myLoc.distanceSquaredTo(bR) < 10)
                foundR = true;
            else
                return bR;
        }
        if ((discardedSyms & V) == 0 && !foundV) {
            if (myLoc.distanceSquaredTo(bV) < 10)
                foundV = true;
            else
                return bV;
        }
        if ((discardedSyms & H) == 0 && !foundH) {
            if (myLoc.distanceSquaredTo(bH) < 10)
                foundH = true;
            else
                return bH;
        }
        return null;
    }

    /**
     * Everything above is XSquare code
     * However, I found his getTarget function to be suboptimal.
     * We want to minimize the expected time it takes to reach an enemy base.
     * An 'expected time' for a rush target is =
     * chebyshevDistance(rc.getLocation(), target1)/3 +
     * chebyshevDistance(rc.getLocation(), target1,
     * target2)/3 + chebyshevDistance(rc.getLocation(), target1,target2, target3)/3
     * When there are only 2 rush targets, just pick the closer one
     * There are a perfectly reasonable number of possible paths, so we can brute
     * force it.
     * WARNING: our distance calculation doesn't take into account walls. Walls can
     * ruin the rush, so take it into account elsewhere.
     */

    public static MapLocation bestTarget = null;
    public static double lowestExpectedPath = -1.0;

    public static MapLocation getBestExpectedTarget() {
        if (base == null) {
            bestTarget = null;
            lowestExpectedPath = Double.MAX_VALUE;
            return null;
        }

        MapLocation myLoc = Globals.RC.getLocation();
        if (myLoc.distanceSquaredTo(bR) < 10)
            foundR = true;
        if (myLoc.distanceSquaredTo(bV) < 10)
            foundV = true;
        if (myLoc.distanceSquaredTo(bH) < 10)
            foundH = true;

        boolean rotationalInPlay = (discardedSyms & R) == 0 && !foundR;
        boolean verticalInPlay = (discardedSyms & V) == 0 && !foundV;
        boolean horizontalInPlay = (discardedSyms & H) == 0 && !foundH;

        // No symmetries in play (uh oh)
        // Can occur in bc26 because king rats move
        if (!rotationalInPlay && !verticalInPlay && !horizontalInPlay) {
            bestTarget = null;
            lowestExpectedPath = Double.MAX_VALUE;
            return null;
        }

        // 1 symmetry in play (just pick the target)
        // The expected distance formula simplifies to just picking the closer target
        int selfToR = FastMath.chebyshevDistance(myLoc, bR);
        int selfToH = FastMath.chebyshevDistance(myLoc, bH);
        int selfToV = FastMath.chebyshevDistance(myLoc, bV);

        if (rotationalInPlay && !verticalInPlay && !horizontalInPlay) {
            bestTarget = bR;
            lowestExpectedPath = selfToR;
            return bR;
        }
        if (verticalInPlay && !horizontalInPlay && !rotationalInPlay) {
            bestTarget = bV;
            lowestExpectedPath = selfToV;
            return bV;
        }
        if (horizontalInPlay && !rotationalInPlay && !verticalInPlay) {
            bestTarget = bH;
            lowestExpectedPath = selfToH;
            return bH;
        }

        // 2 symmetries in play
        // Note that distances are commutative (rToV = vToR)
        int rToV = FastMath.chebyshevDistance(bR, bV);
        int rToH = FastMath.chebyshevDistance(bR, bH);
        int hToV = FastMath.chebyshevDistance(bH, bV);

        if (rotationalInPlay && verticalInPlay && !horizontalInPlay) {
            // rotational first vs vertical first
            if (selfToR <= selfToV) {
                bestTarget = bR;
                lowestExpectedPath = selfToR * .5 + (selfToR + rToV) * .5;
                return bR;
            } else {
                bestTarget = bV;
                lowestExpectedPath = selfToV * .5 + (selfToV + rToV) * .5;
                return bV;
            }
        }
        if (rotationalInPlay && horizontalInPlay && !verticalInPlay) {
            // rotational first vs horizontal first
            if (selfToR <= selfToH) {
                bestTarget = bR;
                lowestExpectedPath = selfToR * .5 + (selfToR + rToH) * .5;
                return bR;
            } else {
                bestTarget = bH;
                lowestExpectedPath = selfToH * .5 + (selfToH + rToH) * .5;
                return bH;
            }
        }
        if (verticalInPlay && horizontalInPlay && !rotationalInPlay) {
            // vertical first vs horizontal first
            if (selfToV <= selfToH) {
                bestTarget = bV;
                lowestExpectedPath = selfToV * .5 + (selfToV + hToV) * .5;
                return bV;
            } else {
                bestTarget = bH;
                lowestExpectedPath = selfToH * .5 + (selfToV + hToV) * .5;
                return bH;
            }
        }

        // All 3 symmetries in play
        // Need to compute the full paths

        // Assume each symmetry has 1/3 odds
        // double expectedRHV = selfToR / 3.0 + (selfToR + rToH) / 3.0 + (selfToR + rToH
        // + hToV) / 3.0;
        // Note that this commented out line ^ simplifies to the below formulas
        double expectedRHV = selfToR + rToH * 2.0 / 3.0 + hToV / 3.0;
        double expectedRVH = selfToR + rToV * 2.0 / 3.0 + hToV / 3.0;
        double expectedHRV = selfToH + rToH * 2.0 / 3.0 + rToV / 3.0;
        double expectedHVR = selfToH + hToV * 2.0 / 3.0 + rToV / 3.0;
        double expectedVRH = selfToV + rToV * 2.0 / 3.0 + rToH / 3.0;
        double expectedVHR = selfToV + hToV * 2.0 / 3.0 + rToH / 3.0;

        lowestExpectedPath = expectedRHV;
        bestTarget = bR;
        if (expectedRVH < lowestExpectedPath) {
            lowestExpectedPath = expectedRVH;
        }
        if (expectedHRV < lowestExpectedPath) {
            lowestExpectedPath = expectedHRV;
            bestTarget = bH;
        }
        if (expectedHVR < lowestExpectedPath) {
            lowestExpectedPath = expectedHVR;
            bestTarget = bH;
        }
        if (expectedVRH < lowestExpectedPath) {
            lowestExpectedPath = expectedVRH;
            bestTarget = bV;
        }
        if (expectedVHR < lowestExpectedPath) {
            lowestExpectedPath = expectedVHR;
            bestTarget = bV;
        }
        return bestTarget;
    }
}
