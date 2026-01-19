package erbazzone.util;

import battlecode.common.*;

public class DirDirToIntMap extends GenericMap {
    public DirDirToIntMap() {
        super(3, 1);
    }

    public static String encodeKey(Direction d1, Direction d2) {
        return new StringBuilder().append(Character.MAX_VALUE).append((char) d1.ordinal()).append((char) d2.ordinal())
                .toString();
    }

    public static String encodeVal(int val) {
        return new StringBuilder().append((char) val).toString();
    }

    public int put(Direction d1, Direction d2, int val) {
        putInternal(encodeKey(d1, d2), encodeVal(val));
        return val;
    }

    public int get(Direction d1, Direction d2) {
        int index = getInternal(encodeKey(d1, d2));
        return index == -1 ? -1 : data.charAt(index);
    }

}
