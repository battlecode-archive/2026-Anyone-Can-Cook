package gorgonzola;

import battlecode.common.*;

import gorgonzola.data.*;

public final class ArrayComms {

    private static final IntMap cache = new IntMap();

    private static int read(int index) throws GameActionException {
        int val = cache.get(index);
        if (val == -1) {
            val = cache.put(index, Globals.RC.readSharedArray(index));
        }
        return val;
    }

    private static void write(int index, int value) throws GameActionException {
        cache.put(index, value);
    }

    public static void flushCache() throws GameActionException {
        if (Globals.RC.getType().isRatKingType()) {
            for (int i = cache.size(); --i >= 0;) {
                Globals.RC.writeSharedArray(cache.keyAt(i), cache.valAt(i));
            }
        }
        cache.reset();
    }

    private static class Encode {
        static int loc(MapLocation loc) {
            return (((loc.x >> 1) << 5) | (loc.y >> 1)) + 1;
        }
    }

    private static class Decode {
        static MapLocation loc(int val) {
            if (val == 0) {
                return null;
            }
            --val;
            return new MapLocation(val >> 4, (val & 0b11111) << 1);
        }
    }

    private static final int NUM_CHEESE_MINES_TO_COMM = 20;

    private static class Indices {
        static final int KING_LOC_RANGE_BEGIN = 0;
        static final int KING_LOC_RANGE_END = KING_LOC_RANGE_BEGIN + GameConstants.MAX_NUMBER_OF_RAT_KINGS;
        static final int RAT_KING_STATES = KING_LOC_RANGE_END;
        static final int MINE_LOC_RANGE_BEGIN = RAT_KING_STATES + 1;
        static final int MINE_LOC_RANGE_END = MINE_LOC_RANGE_BEGIN + NUM_CHEESE_MINES_TO_COMM;
        static final int MINE_UPDATE_RANGE_BEGIN = MINE_LOC_RANGE_END;
        static final int MINE_UPDATE_RANGE_END = MINE_LOC_RANGE_BEGIN + NUM_CHEESE_MINES_TO_COMM;
    }

    private static int KING_LOC_INDEX = -1;
    private static int KING_HEARTBEAT_MASK;
    private static int previousState;

    public static void registerKing() throws GameActionException {
        int states = read(Indices.RAT_KING_STATES);

        // Claim an empty index
        int mask = 0b10000;
        for (KING_LOC_INDEX = Indices.KING_LOC_RANGE_END; --KING_LOC_INDEX >= Indices.KING_LOC_RANGE_BEGIN; mask >>= 1) {
            if ((mask & states) == 0) {
                break;
            }
        }

        if (KING_LOC_INDEX < 0) {
            throw new RuntimeException("King ended up with invalid index: " + KING_LOC_INDEX);
        }

        // Set a heartbeat index
        KING_HEARTBEAT_MASK = (mask << 5);

        states |= mask; // Set the index to be claimed
        states ^= KING_HEARTBEAT_MASK; // Flip our heartbeat index
        previousState = states;
        write(Indices.RAT_KING_STATES, states);

        // Write our location to our index
        updateKingLocation();
    }

    public static void heartbeat() throws GameActionException {
        // Get the differences in the heartbeats, accounting for this turn as well
        int newState = read(Indices.RAT_KING_STATES) ^ KING_HEARTBEAT_MASK;
        int differences = newState ^ previousState;

        // Where there are none, reset the corresponding index (that king is dead)
        int mask = 0b1000000000;
        for (int index = Indices.KING_LOC_RANGE_END; --index >= Indices.KING_LOC_RANGE_BEGIN; mask >>= 1) {
            if ((mask & differences) == 0 && read(index) != 0) {
                write(index, 0);
                newState &= ~(mask >> 5);
            }
        }

        // Write the new state to the array
        write(Indices.RAT_KING_STATES, newState);
        previousState = newState;
    }

    public static void updateKingLocation() throws GameActionException {
        write(KING_LOC_INDEX, Encode.loc(Globals.RC.getLocation()));
    }

    public static void readAllyKingLocations(RatKingInfo kingInfo) throws GameActionException {
        for (int index = Indices.KING_LOC_RANGE_END; --index >= Indices.KING_LOC_RANGE_BEGIN;) {
            MapLocation loc = Decode.loc(read(index));
            if (loc != null) {
                kingInfo.update(index, loc);
            } else {
                kingInfo.remove(index);
            }
        }
    }

    public static void writeCheeseMine(MapLocation loc, boolean updateRound) throws GameActionException {
        int encoding = Encode.loc(loc);
        for (int index = Indices.MINE_LOC_RANGE_END; --index >= Indices.MINE_LOC_RANGE_BEGIN;) {
            int encodedEntry = read(index);
            // Check if we already know about this mine
            if (encoding == encodedEntry) {
                if (updateRound) {
                    write(index - Indices.MINE_LOC_RANGE_BEGIN + Indices.MINE_UPDATE_RANGE_BEGIN,
                            Globals.RC.getRoundNum() >> 1);
                }
                return;
            }
            // If we hit null, it is a space we can put it in
            if (encodedEntry == 0) {
                write(index, encoding);
                if (updateRound) {
                    write(index - Indices.MINE_LOC_RANGE_BEGIN + Indices.MINE_UPDATE_RANGE_BEGIN,
                            Globals.RC.getRoundNum() >> 1);
                }
                return;
            }
        }
    }

    public static int getCheeseMineLastUpdate(MapLocation loc) throws GameActionException {
        int encoding = Encode.loc(loc);
        for (int index = Indices.MINE_LOC_RANGE_END; --index >= Indices.MINE_LOC_RANGE_BEGIN;) {
            int encodedEntry = read(index);
            if (encoding == encodedEntry) {
                return Globals.RC
                        .readSharedArray(index - Indices.MINE_LOC_RANGE_BEGIN + Indices.MINE_UPDATE_RANGE_BEGIN) << 1;
            }
        }
        return -1;
    }

    public static void readCheesemineLocations() throws GameActionException {
        for (int index = Indices.MINE_LOC_RANGE_END; --index >= Indices.MINE_LOC_RANGE_BEGIN;) {
            MapLocation loc = Decode.loc(read(index));
            if (loc == null) {
                return;
            }
            Globals.mines.getNoReload().updateFromComms(loc);
        }
    }
}
