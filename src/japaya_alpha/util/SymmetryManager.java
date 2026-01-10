package japaya_alpha.util;

import japaya_alpha.impl.Globals;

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

    static int getSym() {
        return switch (discardedSyms) {
            case HC -> H;
            case VC -> V;
            case RC -> R;
            default -> 0;
        };
    }

    static void checkSym() {
        if (base == null)
            return;
        if (Clock.getBytecodesLeft() < 400)
            return;
        if (getSym() != 0)
            return;
        MapInfo[] infos = Globals.getNearbyMapInfos();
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

    static MapLocation getSymmetric(MapLocation loc) {
        return switch (getSym()) {
            case H -> new MapLocation(Globals.RC.getMapWidth() - loc.x - 1, loc.y);
            case V -> new MapLocation(loc.x, Globals.RC.getMapHeight() - loc.y - 1);
            case R -> new MapLocation(Globals.RC.getMapWidth() - loc.x - 1, Globals.RC.getMapHeight() - loc.y - 1);
            default -> null;
        };
    }

    static void setBase(MapLocation loc) {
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
    private static int chebyshevDistance(MapLocation a, MapLocation b) {
        return Math.max(Math.abs(a.x - b.x), Math.abs(a.y - b.y));
    }

    static MapLocation getBestExpectedTarget() {
        if (base == null)
            return null;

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
            return null;
        }

        // 1 symmetry in play (just pick the target)
        if (rotationalInPlay && !verticalInPlay && !horizontalInPlay) {
            return bR;
        }
        if (verticalInPlay && !horizontalInPlay && !rotationalInPlay) {
            return bV;
        }
        if (horizontalInPlay && !rotationalInPlay && !verticalInPlay) {
            return bH;
        }

        // 2 symmetries in play
        // The expected distance formula simplifies to just picking the closer target
        int selfToR = chebyshevDistance(myLoc, bR);
        int selfToH = chebyshevDistance(myLoc, bH);
        int selfToV = chebyshevDistance(myLoc, bV);
        if (rotationalInPlay && verticalInPlay && !horizontalInPlay) {
            // rotational first vs vertical first
            if (selfToR > selfToV) {
                return bR;
            } else {
                return bV;
            }
        }
        if (rotationalInPlay && horizontalInPlay && !verticalInPlay) {
            // rotational first vs horizontal first
            if (selfToR > selfToH) {
                return bR;
            } else {
                return bH;
            }
        }
        if (verticalInPlay && horizontalInPlay && !rotationalInPlay) {
            // vertical first vs horizontal first
            if (selfToV > selfToH) {
                return bR;
            } else {
                return bH;
            }
        }

        // All 3 symmetries in play
        // Need to compute the full paths
        // Note that distances are commutative (rToV = vToR)
        int rToV = chebyshevDistance(bR, bV);
        int rToH = chebyshevDistance(bR, bH);
        int hToV = chebyshevDistance(bH, bV);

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

        double lowestExpectedPath = expectedRHV;
        MapLocation bestTarget = bR;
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
