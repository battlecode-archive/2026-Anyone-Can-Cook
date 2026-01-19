package fettuccine.data;

import battlecode.common.*;

public class RatKingInfo {

    private MapLocation loc1;
    private MapLocation loc2;
    private MapLocation loc3;
    private MapLocation loc4;
    private MapLocation loc5;

    private int id1;
    private int id2;
    private int id3;
    private int id4;
    private int id5;

    public int size = 0;

    public boolean isEmpty() {
        return size == 0;
    }

    public void remove(int id) {
        MapLocation lastLoc = null;
        int lastID = -1;

        // Get the last entry
        switch (size) {
            case 5:
                lastLoc = loc5;
                lastID = id5;
                break;
            case 4:
                lastLoc = loc4;
                lastID = id4;
                break;
            case 3:
                lastLoc = loc3;
                lastID = id3;
                break;
            case 2:
                lastLoc = loc2;
                lastID = id2;
                break;
            case 1:
                lastLoc = loc1;
                lastID = id1;
                break;
            case 0:
                throw new RuntimeException("Cannot remove " + id + " from empty king info");
        }

        // If the last entry isn't the one removed,
        // Swap with the entry of the location
        if (id != lastID) {
            switch (size - 1) {
                case 4:
                    if (id == id4) {
                        loc4 = lastLoc;
                        id4 = lastID;
                        break;
                    }
                case 3:
                    if (id == id3) {
                        loc3 = lastLoc;
                        id3 = lastID;
                        break;
                    }
                case 2:
                    if (id == id2) {
                        loc2 = lastLoc;
                        id2 = lastID;
                        break;
                    }
                case 1:
                    if (id == id1) {
                        loc1 = lastLoc;
                        id1 = lastID;
                        break;
                    }
                default:
                    if (id != lastID) {
                        throw new RuntimeException("Did not find entry " + id + " in king info");
                    }
            }
        }

        // Decrement the size
        --size;
    }

    public void remove(MapLocation loc) {
        MapLocation lastLoc = null;
        int lastID = -1;

        // Get the last entry
        switch (size) {
            case 5:
                lastLoc = loc5;
                lastID = id5;
                break;
            case 4:
                lastLoc = loc4;
                lastID = id4;
                break;
            case 3:
                lastLoc = loc3;
                lastID = id3;
                break;
            case 2:
                lastLoc = loc2;
                lastID = id2;
                break;
            case 1:
                lastLoc = loc1;
                lastID = id1;
                break;
            case 0:
                throw new RuntimeException("Cannot remove " + loc + " from empty king info");
        }

        // If the last entry isn't the one removed,
        // Swap with the entry of the location
        if (!loc.equals(lastLoc)) {
            switch (size - 1) {
                case 4:
                    if (loc.equals(loc4)) {
                        loc4 = lastLoc;
                        id4 = lastID;
                        break;
                    }
                case 3:
                    if (loc.equals(loc3)) {
                        loc3 = lastLoc;
                        id3 = lastID;
                        break;
                    }
                case 2:
                    if (loc.equals(loc2)) {
                        loc2 = lastLoc;
                        id2 = lastID;
                        break;
                    }
                case 1:
                    if (loc.equals(loc1)) {
                        loc1 = lastLoc;
                        id1 = lastID;
                        break;
                    }
                default:
                    if (!loc.equals(lastLoc)) {
                        throw new RuntimeException("Did not find entry " + loc + " in king info");
                    }
            }
        }

        // Decrement the size
        --size;
    }

    public void update(int id, MapLocation loc) {
        // Look for an existing entry
        switch (size) {
            case 5:
                if (id5 == id) {
                    loc5 = loc;
                    return;
                }
            case 4:
                if (id4 == id) {
                    loc4 = loc;
                    return;
                }
            case 3:
                if (id3 == id) {
                    loc3 = loc;
                    return;
                }
            case 2:
                if (id2 == id) {
                    loc2 = loc;
                    return;
                }
            case 1:
                if (id1 == id) {
                    loc1 = loc;
                    return;
                }
            case 0:
                break;
        }

        // We didn't find an existing ID with that entry, so we can now add onw
        size++;
        switch (size) {
            case 6:
                throw new RuntimeException("More than 5 kings");
            case 5:
                id5 = id;
                loc5 = loc;
                return;
            case 4:
                id4 = id;
                loc4 = loc;
                return;
            case 3:
                id3 = id;
                loc3 = loc;
                return;
            case 2:
                id2 = id;
                loc2 = loc;
                return;
            case 1:
                id1 = id;
                loc1 = loc;
                return;
        }
    }
}
