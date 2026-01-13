package bolognese.util;

import battlecode.common.*;

public class LocToIntMap extends GenericMap {
    public LocToIntMap() {
        super(2, 1);
    }

    public static String encodeKey(MapLocation keyLoc) {
        return new StringBuilder().append(Character.MAX_VALUE).append((char) keyLoc.x).append((char) keyLoc.y)
                .toString();
    }

    public static String encodeVal(int val) {
        return new StringBuilder().append((char) val).toString();
    }

    public int put(MapLocation keyLoc, int val) {
        putInternal(encodeKey(keyLoc), encodeVal(val));
        return val; // For convenience, return the value
    }

    public int get(MapLocation keyLoc) {
        return data.charAt(getInternal(encodeKey(keyLoc)));
    }
}
