package bolognese.util;

import battlecode.common.*;

public class LocIntToIntMap extends GenericMap {
    public LocIntToIntMap() {
        super(4, 1);
    }

    public static String encodeKey(MapLocation keyLoc, int keyVal) {
        return new StringBuilder().append(Character.MAX_VALUE).append((char) keyLoc.x).append((char) keyLoc.y)
                .append((char) keyVal).toString();
    }

    public static String encodeVal(int val) {
        return new StringBuilder().append((char) val).toString();
    }

    public int put(MapLocation keyLoc, int keyVal, int val) {
        putInternal(encodeKey(keyLoc, keyVal), encodeVal(val));
        return val; // For convenience, return the value
    }

    public int get(MapLocation keyLoc, int keyVal) {
        int index = getInternal(encodeKey(keyLoc, keyVal));
        return index == -1 ? -1 : data.charAt(index);
    }
}
