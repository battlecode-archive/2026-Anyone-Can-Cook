package japaya_alpha.util;

import battlecode.common.*;

// We can only use ascii values greater than max location value (59)
//
//      { - 123
//      | - 61
//      } - 125
//
// This keeps us safe from dev shenanagins as well
public class FastIntLocMap {
    private StringBuilder data = new StringBuilder();

    public void put(int key, MapLocation val) {
        int start = data.indexOf("{" + key + "|");
        if (start == -1) {
            data.append("{" + key + "|" + val + "}");
            return;
        } else {
            int end = data.indexOf("}", start);
            data.replace(data.indexOf("|", start) + 1, end, "" + (char) val.x + (char) val.y);
        }
    }

    public MapLocation get(int key) {
        int start = data.indexOf("{" + key + "|");
        if (start == -1) {
            return null;
        } else {
            int end = data.indexOf("}", start);
            return new MapLocation((int) data.charAt(end - 2), (int) data.charAt(end - 1));
        }
    }

    public int getInverse(MapLocation loc) {
        int end = data.indexOf("|" + (char) loc.x + (char) loc.y + "}");
        if (end == -1) {
            return -1;
        }
        int start = data.lastIndexOf("{", end);
        return Integer.parseInt(data.substring(start + 1, end));
    }

    public void reset() {
        data.setLength(0);
    }
}
