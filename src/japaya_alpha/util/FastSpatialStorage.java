package japaya_alpha.util;

import battlecode.common.*;

//This is just FastIterableLocSet and FastLocIntMap but with these 3 functions
//  1. getNthNearest(MapLocation l, int n)
//  2. getAllInRange(MapLocation l, int radius)
//  3. getSize()
// Unlike the other Fast functions, I (abank) wrote it myself instead of stealing it from 4 Musketeers
public class FastSpatialStorage {
    private FastIterableLocSet set;

    public FastSpatialStorage() {
        this(100);
    }

    public FastSpatialStorage(int len) {
        set = new FastIterableLocSet();
    }

    private int chebyshevDistance(MapLocation a, MapLocation b) {
        return Math.max(Math.abs(a.x - b.x), Math.abs(a.y - b.y));
    }

    public MapLocation getNthNearest(MapLocation l, int n) {
        if (set.size < n)
            return null;
        this.updateIterable();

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
        for (int i = 0; i < set.size; ++i) {
            int distance = chebyshevDistance(l, set.locs[i]);
            String toSort = "^" + (char) set.locs[i].x + (char) set.locs[i].y + (char) distance;
            int lsd = distance % 8;
            // Normally, this would be a switch statement, but they're illegal in AIC
            if (lsd == 0) {
                zero.append(toSort);
            } else if (lsd == 1) {
                one.append(toSort);
            } else if (lsd == 2) {
                two.append(toSort);
            } else if (lsd == 3) {
                three.append(toSort);
            } else if (lsd == 4) {
                four.append(toSort);
            } else if (lsd == 5) {
                five.append(toSort);
            } else if (lsd == 6) {
                six.append(toSort);
            } else if (lsd == 7) {
                seven.append(toSort);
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
        for (int i = 0; i < set.size; ++i) {
            int msd = (int) sorted.charAt(i * 4 + 3) / 8;
            String toSort = "^" + sorted.charAt(i * 4 + 1) + "" + sorted.charAt(i * 4 + 2) + ""
                    + sorted.charAt(i * 4 + 3);
            if (msd == 0) {
                zero.append(toSort);
            } else if (msd == 1) {
                one.append(toSort);
            } else if (msd == 2) {
                two.append(toSort);
            } else if (msd == 3) {
                three.append(toSort);
            } else if (msd == 4) {
                four.append(toSort);
            } else if (msd == 5) {
                five.append(toSort);
            } else if (msd == 6) {
                six.append(toSort);
            } else if (msd == 7) {
                seven.append(toSort);
            }
        }

        // Final sorted array
        sorted = new StringBuilder();
        sorted.append(zero).append(one).append(two).append(three).append(four).append(five).append(six).append(seven);

        // Get the nth MapLocation
        --n; // n=1 is supposed to be the 1st closest point
        return new MapLocation(sorted.charAt(n * 4 + 1), sorted.charAt(n * 4 + 2));
    }

    public FastIterableLocSet getAllInRange(MapLocation l, int radius) {
        FastIterableLocSet locsWithinRadius = new FastIterableLocSet();
        this.updateIterable();
        for (int i = 0; i < set.size; ++i) {
            if (l.distanceSquaredTo(set.locs[i]) <= radius) {
                locsWithinRadius.add(set.locs[i]);
            }
        }
        return locsWithinRadius;
    }

    public int getSize() {
        return set.size;
    }

    public void add(MapLocation loc) {
        set.add(loc);
    }

    public void add(int x, int y) {
        set.add(x, y);
    }

    public void remove(MapLocation loc) {
        set.remove(loc);
    }

    public void remove(int x, int y) {
        set.remove(x, y);
    }

    public void updateIterable() {
        set.updateIterable();
    }
}
