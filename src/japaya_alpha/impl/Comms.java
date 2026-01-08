package japaya_alpha.impl;

import battlecode.common.*;

import japaya_alpha.util.*;

/*

The global shared array this year has 64 values from 0-1023, so 10 bits per value

The map size is 30x30 - 60x60, for 10 bit coordinates means 2x2 resolution, definitely
sufficient.

We add 1 so that any 0 indices are known to be empty

Conversions:
    (x, y) => i { ((x >>> 1) << 5) & (y >>> 1) }

    i => (x, y) { (i >> 4, (i & 0b11111) << 1}

Index | Description
------|---------------------------------------
    0 | The number of rat kings we have created
    1 | The number of confirmed dead rat kings
 2-17 | The coordinates of the kings 

*/
public class Comms {

    static final int COMM_MAX = 1023;

    private static class Translator {
        static int encodeLoc(MapLocation loc) {
            return ((loc.x >>> 1) << 5) & (loc.y >>> 1) + 1;
        }

        static MapLocation decodeLoc(int i) {
            if (i == 0 || i == COMM_MAX) {
                return null;
            } // COMM_MAX represents an invalid location
            --i;
            return new MapLocation(i >> 4, (i & 0b11111) << 1);
        }
    }

    private static class Indices {
        static final int TOTAL_NUM_KINGS = 0;
        static final int NUM_DEAD_KINGS = 1;
        static final int KING_LOC_RANGE_BEGIN = 2;
        static final int KING_LOC_RANGE_END = 17; // Inclusive TODO: GameConstants has max kings
    }

    // Read king data

    public static int getTotalNumKings() throws GameActionException {
        return Globals.RC.readSharedArray(Indices.TOTAL_NUM_KINGS);
    }

    // NOTE: getTotalNumKings() MUST be called before this method
    public static int getKingIndex() {
        return Globals.totalKings + Indices.KING_LOC_RANGE_BEGIN - 1;
    }

    public static int getNumDeadKings() throws GameActionException {
        return Globals.RC.readSharedArray(Indices.NUM_DEAD_KINGS);
    }

    // NOTE: getTotalNumKings() and getNumDeadKings() MUST be called before this
    // method
    public static FastSpatialStorage getKings() throws GameActionException {
        int aliveKings = Globals.totalKings - Globals.deadKings;
        FastSpatialStorage kings = new FastSpatialStorage(aliveKings);

        for (int commsIndex = Indices.KING_LOC_RANGE_BEGIN; kings.getSize() < aliveKings; commsIndex++) {
            MapLocation loc = Translator.decodeLoc(Globals.RC.readSharedArray(commsIndex++));
            if (loc != null) {
                kings.add(loc);
            }
        }
        return kings;
    }

    // Write king data

    // NOTE: getTotalNumKings() MUST be called before this method
    public static void addNewKing() throws GameActionException {
        Globals.RC.writeSharedArray(Indices.TOTAL_NUM_KINGS, Globals.totalKings + 1);
        updateKingLocation();
    }

    // NOTE: getKingIndex() MUST be called before this method
    public static void updateKingLocation() throws GameActionException {
        if (Globals.RAT_KING_INDEX > Indices.KING_LOC_RANGE_END) {
            return; // Overflow protection TODO: Should we take the place of a dead king?
        }
        Globals.RC.writeSharedArray(Globals.RAT_KING_INDEX, Translator.encodeLoc(Globals.RC.getLocation()));
    }

    // NOTE: getNumDeadKings() MUST be called before this method
    // TODO: When is this method called? Must be called by another king, how do we
    // notice? Maybe have kings "ping" the array every turn?
    public static void updateDeadKing(int kingIndex) throws GameActionException {
        if (kingIndex > Indices.KING_LOC_RANGE_END) {
            return; // Overflow protection TODO: Should we take the place of a dead king?
        }
        Globals.RC.writeSharedArray(kingIndex, COMM_MAX);
        Globals.RC.writeSharedArray(Indices.NUM_DEAD_KINGS, ++Globals.deadKings);
    }
}
