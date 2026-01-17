package bolognese.util;

import battlecode.common.*;

public class SpatialStorage {

    StringBuilder data = null;

    public SpatialStorage(StringBuilder unsortedLocs) {
        this.data = sortFrom(unsortedLocs);
    }

    public boolean isEmpty() {
        return data.isEmpty();
    }

    public int size() {
        return data.length() / 4;
    }

    public MapLocation getNthNearest(int n) {
        if (--n >= size()) {
            return null;
        }
        n *= 4;
        return new MapLocation(data.charAt(n), data.charAt(n + 1));
    }

    public MapLocation getNearest() {
        return getNthNearest(1);
    }

    public int getNumInRange(int chebyschev) {
        for (int i = data.length(); (i -= 4) >= 0;) {
            if (chebyschev <= data.charAt(i + 3)) {
                return i / 4;
            }
        }
        return 0;
    }

    public static StringBuilder sortFrom(StringBuilder unsorted) {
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

        for (int i = unsorted.length(); (i -= 4) >= 0;) {
            String substr = unsorted.substring(i, i + 4);
            switch (unsorted.charAt(i + 3) % 8) {
                case 0 -> zero.append(substr);
                case 1 -> one.append(substr);
                case 2 -> two.append(substr);
                case 3 -> three.append(substr);
                case 4 -> four.append(substr);
                case 5 -> five.append(substr);
                case 6 -> six.append(substr);
                case 7 -> seven.append(substr);
                default -> {
                }
            }
        }

        StringBuilder ret = new StringBuilder().append(zero).append(one).append(two).append(three).append(four)
                .append(five).append(six).append(seven);

        zero.setLength(0);
        one.setLength(0);
        two.setLength(0);
        three.setLength(0);
        four.setLength(0);
        five.setLength(0);
        six.setLength(0);
        seven.setLength(0);

        for (int i = ret.length(); (i -= 4) >= 0;) {
            String substr = ret.substring(i, i + 4);
            switch (ret.charAt(i + 3) / 8) {
                case 0 -> zero.append(substr);
                case 1 -> one.append(substr);
                case 2 -> two.append(substr);
                case 3 -> three.append(substr);
                case 4 -> four.append(substr);
                case 5 -> five.append(substr);
                case 6 -> six.append(substr);
                case 7 -> seven.append(substr);
                default -> {
                }
            }
        }

        ret.setLength(0);
        return ret.append(zero).append(one).append(two).append(three).append(four).append(five).append(six)
                .append(seven);
    }

}
