package japaya_alpha.util;

import battlecode.common.*;
import japaya_alpha.impl.Globals;
import japaya_alpha.util.Debugger.Level;

// TODO: Make this cache results so repeated calls don't waste computation

//This is just FastIterableLocSet and FastLocIntMap but with these 3 functions
//  1. getNthNearest(MapLocation l, int n)
//  2. getAllInRange(MapLocation l, int radius)
//  3. getSize()
// Unlike the other Fast functions, I (abank) wrote it myself instead of stealing it from 4 Musketeers
public class FastSpatialStorage extends FastIterableLocSet {

    private StringBuilder cachedSorted = new StringBuilder();
    private MapLocation cachedLoc = null;
    private int cachedVersion = -1;

    public FastSpatialStorage() {
        super();
    }

    public FastSpatialStorage(int len) {
        super(len);
    }

    private int chebyshevDistance(MapLocation a, MapLocation b) {
        return Math.max(Math.abs(a.x - b.x), Math.abs(a.y - b.y));
    }

    private StringBuilder getSortedString(MapLocation l) {
        // We check l for null before calling this
        if (l.equals(cachedLoc) && cachedVersion == version) {
            return cachedSorted;
        }

        MapLocation[] locs = getIterable();

        // Radix base 8 sort
        // This function looks really long and scary, but it's really not
        // It's just bloated because we have to have Strings for 0-7
        StringBuilder zero = new StringBuilder();
        StringBuilder one = new StringBuilder();
        StringBuilder two = new StringBuilder();
        StringBuilder three = new StringBuilder();
        StringBuilder four = new StringBuilder();
        StringBuilder five = new StringBuilder();
        StringBuilder six = new StringBuilder();
        StringBuilder seven = new StringBuilder();

        // Sort by chebyshev distance (diagonals treated as length 1)
        // Max distance is 60 (for max map size 60x60), so only need 2 iterations of
        // radix

        // lsd iteration
        for (int i = 0; i < size; ++i) {
            Debugger.info("LSD - locs[" + i + "] = " + locs[i]);
            try {
                Globals.RC.setIndicatorDot(locs[i], 255, 255, 0);
            } catch (Exception e) {
                Debugger.exception(e);
            }
            int distance = chebyshevDistance(l, locs[i]);
            String toSort = "^" + (char) locs[i].x + (char) locs[i].y + (char) distance;
            int lsd = distance % 8;
            switch (lsd) {
                case 0 -> zero.append(toSort);
                case 1 -> one.append(toSort);
                case 2 -> two.append(toSort);
                case 3 -> three.append(toSort);
                case 4 -> four.append(toSort);
                case 5 -> five.append(toSort);
                case 6 -> six.append(toSort);
                case 7 -> seven.append(toSort);
                default -> {
                    // Optional handling
                }
            }

        }

        // merge each digit's string and clear them all
        StringBuilder sorted = new StringBuilder();
        sorted.append(zero).append(one).append(two).append(three).append(four).append(five).append(six).append(seven);
        zero = new StringBuilder();
        one = new StringBuilder();
        two = new StringBuilder();
        three = new StringBuilder();
        four = new StringBuilder();
        five = new StringBuilder();
        six = new StringBuilder();
        seven = new StringBuilder();

        // msd iteration
        for (int i = 0; i < size; ++i) {
            Debugger.info("MSD - locs[" + i + "] = " + locs[i]);
            int msd = (int) sorted.charAt(i * 4 + 3) / 8;
            String toSort = "^" + sorted.charAt(i * 4 + 1) + "" + sorted.charAt(i * 4 + 2) + ""
                    + sorted.charAt(i * 4 + 3);
            switch (msd) {
                case 0 -> zero.append(toSort);
                case 1 -> one.append(toSort);
                case 2 -> two.append(toSort);
                case 3 -> three.append(toSort);
                case 4 -> four.append(toSort);
                case 5 -> five.append(toSort);
                case 6 -> six.append(toSort);
                case 7 -> seven.append(toSort);
                default -> {
                    // Optional: handle unexpected msd values
                }
            }
        }

        // Final sorted array
        cachedSorted.setLength(0);
        cachedSorted.append(zero).append(one).append(two).append(three).append(four).append(five)
                .append(six).append(seven); // haha 6 7
        cachedVersion = version;
        cachedLoc = l;

        return sorted;
    }

    public MapLocation getClosest(MapLocation l) {
        return getNthNearest(l, 1);
    }

    private boolean validParams(MapLocation l, int n) {
        if (size < n) {
            Debugger.warn("Received index too large (" + n + " > " + size + "), returning null");
            return false;
        }
        if (l == null) {
            Debugger.warn("Received null location");
            return false;
        }
        return true;
    }

    public MapLocation getNthNearest(MapLocation l, int n) {
        Debugger.info("Args " + l + " " + n);
        if (!validParams(l, n)) {
            return null;
        }
        Debugger.info("Underlying size: " + size + " - ");
        StringBuilder sorted = getSortedString(l);
        Debugger.info("Sorted returned string with length" + sorted.length());
        // Get the nth MapLocation
        --n; // n=1 is supposed to be the 1st closest point
        return new MapLocation(sorted.charAt(n * 4 + 1), sorted.charAt(n * 4 + 2));
    }

    public MapLocation[] getNClosest(MapLocation l, int n) {
        if (!validParams(l, n)) {
            return null;
        }
        // TODO: We could instead update the underlying iterable set object and just
        // return that, giving us the whole thing for free and we don't need to allocate
        MapLocation[] closest = new MapLocation[n];

        StringBuilder sorted = getSortedString(l);
        for (int i = n; --i >= 0;) {
            closest[i] = new MapLocation(sorted.charAt(i * 4 + 1), sorted.charAt(i * 4 + 2));
        }
        return closest;
    }

    public FastIterableLocSet getAllInRange(MapLocation l, int radius) {
        FastIterableLocSet locsWithinRadius = new FastIterableLocSet();
        MapLocation[] locs = getIterable();
        for (int i = 0; i < size; ++i) {
            if (l.distanceSquaredTo(locs[i]) <= radius) {
                locsWithinRadius.add(locs[i]);
            }
        }
        return locsWithinRadius;
    }

}
