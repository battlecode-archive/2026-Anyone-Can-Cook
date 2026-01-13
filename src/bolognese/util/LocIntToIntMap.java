package bolognese.util;

import battlecode.common.*;

public class LocIntToIntMap extends GenericMap {
    public LocIntToIntMap() {
        super(3, 1);
    }

    public static String encodeKey(MapLocation keyLoc, int keyVal) {
        return "" + (char) keyLoc.x + (char) keyLoc.y + (char) keyVal;
    }

    public static String encodeVal(int val) {
        return "" + (char) val;
    }

    public static int decodeVal(String valEnc) {
        return valEnc == null ? -1 : valEnc.charAt(0);
    }

    public int put(MapLocation keyLoc, int keyVal, int val) {
        putInternal(encodeKey(keyLoc, keyVal), encodeVal(val));
        return val; // For convenience, return the value
    }

    public int get(MapLocation keyLoc, int keyVal) {
        return decodeVal(getInternal(encodeKey(keyLoc, keyVal)));
    }
}
