package carbonara.util;

import battlecode.common.*;

import carbonara.impl.*;

// Inspired by 4 Musketeers
public class FastIterableLocSet {
    public int maxlen;
    public int size;

    private StringBuilder keys;
    private MapLocation[] locs;
    private int earliestRemoved;

    // THIS ALLOWS US TO CHECK FOR UPDATES, SEE IF CACHED DATA IS OUT OF DATE
    public int version = 0;

    public FastIterableLocSet() {
        this(100);
    }

    public FastIterableLocSet(int len) {
        keys = new StringBuilder();
        maxlen = len;
        locs = new MapLocation[maxlen];
    }

    private String locToStr(MapLocation loc) {
        return "^" + (char) (loc.x) + (char) (loc.y);
    }

    public boolean add(MapLocation loc) {
        if (loc.x >= Globals.RC.getMapWidth() || loc.y >= Globals.RC.getMapHeight()) {
            Debugger.exception(new Exception("OFF THE MAP: " + loc));
        }
        String key = locToStr(loc);
        if (keys.indexOf(key) == -1) {
            keys.append(key);
            size++;
            ++version;
            return true;
        }
        return false;
    }

    public void add(int x, int y) {
        if (x >= Globals.RC.getMapWidth() || y >= Globals.RC.getMapHeight()) {
            Debugger.exception(new Exception("OFF THE MAP: " + x + ", " + y));
        }
        String key = "^" + (char) x + (char) y;
        if (keys.indexOf(key) == -1) {
            keys.append(key);
            size++;
            ++version;
        }
    }

    public void remove(MapLocation loc) {
        String key = locToStr(loc);
        int index;
        if ((index = keys.indexOf(key)) >= 0) {
            keys.delete(index, index + 3);
            size--;

            if (earliestRemoved > index) {
                earliestRemoved = index;
            }
            ++version;
        }
    }

    public void remove(int x, int y) {
        String key = "^" + (char) x + (char) y;
        int index;
        if ((index = keys.indexOf(key)) >= 0) {
            keys.delete(index, index + 3);
            size--;

            if (earliestRemoved > index) {
                earliestRemoved = index;
            }
            ++version;
        }
    }

    public boolean contains(MapLocation loc) {
        return keys.indexOf(locToStr(loc)) >= 0;
    }

    public boolean contains(int x, int y) {
        return keys.indexOf("^" + (char) x + (char) y) >= 0;
    }

    public void clear() {
        size = 0;
        keys.setLength(0);
        earliestRemoved = 0;
        ++version;
    }

    // NOTE: Callers MUST check against the size member, in the class, not the
    // length member of the returned array
    public MapLocation[] getIterable() {
        for (int i = earliestRemoved / 3; i < size; i++) {
            locs[i] = new MapLocation(keys.charAt(i * 3 + 1), keys.charAt(i * 3 + 2));
        }
        earliestRemoved = size * 3;
        return locs;
    }

    public void replace(String newSet) {
        keys.replace(0, keys.length(), newSet);
        size = newSet.length() / 3;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public boolean isFull() {
        return size == maxlen;
    }
}
