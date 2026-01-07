package japaya_alpha.impl;

import battlecode.common.*;

/*

The global shared array this year has 64 values from 0-1023, so 10 bits per value

The map size is 30x30 - 60x60, for 10 bit coordinates means 2x2 resolution, definitely
sufficient.

// TODO: Should we add 1 to all, so we know 0 is an invalid location?

Conversions:
    (x, y) => i { ((x >>> 1) << 5) & (y >>> 1) }

    i => (x, y) { (i >> 4, (i & 0b11111) << 1}

Index | Description
------|---------------------------------------
    0 | The number of rat kings we have created
    1 | The number of confirmed dead rat kings
 2-17 | The coordinates of the kings // TODO: Is this a good number?

*/
public class Comms {

    static final int COMM_MAX = 1023;

    private static class Translator {
        static int encodeLoc(MapLocation loc) {
            return ((loc.x >>> 1) << 5) & (loc.y >>> 1);
        }

        static MapLocation decodeLoc(int i) {
            if (i == COMM_MAX) { return null; } // COMM_MAX represents an invalid location
            return new MapLocation(i >> 4, (i & 0b11111) << 1);
        }
    }

    private static class Indices {
        static final int TOTAL_NUM_KINGS = 0;
        static final int NUM_DEAD_KINGS = 1;
        static final int KING_LOC_RANGE_BEGIN = 2;
        static final int KING_LOC_RANGE_END = 17; // Inclusive
    }

    // Read king data

    public static int getTotalNumKings() throws GameActionException {
        return Globals.RC.readSharedArray(Indices.TOTAL_NUM_KINGS);
    }

    public static int getNumDeadKings() throws GameActionException {
        return Globals.RC.readSharedArray(Indices.NUM_DEAD_KINGS);
    }

    public static MapLocation[] getKings() throws GameActionException {
        int totalKings = getTotalNumKings();
        int deadKings = getNumDeadKings();
        int aliveKings = totalKings - deadKings;
        MapLocation[] kings = new MapLocation[aliveKings];
    
        int kingsIndex = 0;
        for (int commsIndex = Indices.KING_LOC_RANGE_BEGIN; kingsIndex < aliveKings; commsIndex++) {
            MapLocation loc = Translator.decodeLoc(Globals.RC.readSharedArray(commsIndex++));
            if (loc != null) {
                kings[kingsIndex++] = loc;
            }
        }
        return kings;
    }

    // Write king data
    
    // TODO: Once this is in global state, we don't have to read before writing?
    public static int addNewKing(MapLocation loc) throws GameActionException {
        int kingNum = Globals.RC.readSharedArray(Indices.TOTAL_NUM_KINGS);
        Globals.RC.writeSharedArray(Indices.TOTAL_NUM_KINGS, kingNum + 1);
        updateKingLocation(kingNum, loc);
        return kingNum;
    }

    public static void updateKingLocation(int kingNum, MapLocation loc) throws GameActionException {
        int kingIndex = Indices.KING_LOC_RANGE_BEGIN + kingNum;
        if (kingIndex > Indices.KING_LOC_RANGE_END) {
            return; // Overflow protection TODO: Should we take the place of a dead king?
        }
        Globals.RC.writeSharedArray(kingIndex, Translator.encodeLoc(loc));
    }

    public static void updateDeadKing(int kingNum, MapLocation loc) throws GameActionException {
        int kingIndex = Indices.KING_LOC_RANGE_BEGIN + kingNum;
        if (kingIndex > Indices.KING_LOC_RANGE_END) {
            return; // Overflow protection TODO: Should we take the place of a dead king?
        }
        Globals.RC.writeSharedArray(kingIndex, COMM_MAX);

        // TODO: This value should be in global state, use that instead of reading array
        Globals.RC.writeSharedArray(Indices.NUM_DEAD_KINGS, Globals.RC.readSharedArray(Indices.NUM_DEAD_KINGS) + 1);
    }
}
