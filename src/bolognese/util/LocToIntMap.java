package bolognese.util;

import battlecode.common.*;

public class LocToIntMap extends GenericMap {
    public LocToIntMap() {
        super(2, 1);
    }

    public static String encodeKey(MapLocation key) {
        return "" + (char) key.x + (char) key.y;
    }

    public static String encodeVal(int val) {
        return "" + (char) val;
    }

    public static int decodeVal(String valEnc) {
        return valEnc == null ? -1 : valEnc.charAt(0);
    }

    public int put(MapLocation keyLoc, int val) {
        putInternal(encodeKey(keyLoc), encodeVal(val));
        return val; // For convenience, return the value
    }

    public int get(MapLocation keyLoc) {
        return decodeVal(getInternal(encodeKey(keyLoc)));
    }
}
