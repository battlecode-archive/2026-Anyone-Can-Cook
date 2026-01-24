package fettuccine;

import fettuccine.util.SymmetryManager;
import battlecode.common.*;

import fettuccine.data.*;

public final class ArrayComms {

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

    private static final int NUM_CHEESE_MINES_TO_COMM = 10;
    private static final int NUM_POIS = 10;
    private static final int MINER_EXPIRE_TIMER = 25;

    private static class Indices {
        static final int KING_LOC_RANGE_BEGIN = 0;
        static final int KING_LOC_RANGE_END = KING_LOC_RANGE_BEGIN + GameConstants.MAX_NUMBER_OF_RAT_KINGS;
        static final int RAT_KING_STATES = KING_LOC_RANGE_END;
        static final int MINE_LOC_RANGE_BEGIN = RAT_KING_STATES + 1;
        static final int MINE_LOC_RANGE_END = MINE_LOC_RANGE_BEGIN + NUM_CHEESE_MINES_TO_COMM;
        static final int MINE_LAST_RETURN_BEGIN = MINE_LOC_RANGE_END;
        static final int MINE_LAST_RETURN_END = MINE_LAST_RETURN_BEGIN + NUM_CHEESE_MINES_TO_COMM;
        static final int POI_RANGE_BEGIN = MINE_LAST_RETURN_END;
        static final int POI_RANGE_END = POI_RANGE_BEGIN + NUM_POIS * 2;
    }

    private static int KING_LOC_INDEX = -1;
    private static int KING_HEARTBEAT_MASK;
    private static int previousState;

    public static void registerKing() throws GameActionException {
        int states = Globals.RC.readSharedArray(Indices.RAT_KING_STATES);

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
        Globals.RC.writeSharedArray(Indices.RAT_KING_STATES, states);

        // Write our location to our index
        updateKingLocation();
    }

    public static void heartbeat() throws GameActionException {
        // Get the differences in the heartbeats, accounting for this turn as well
        int newState = Globals.RC.readSharedArray(Indices.RAT_KING_STATES) ^ KING_HEARTBEAT_MASK;
        int differences = newState ^ previousState;

        // Where there are none, reset the corresponding index (that king is dead)
        int mask = 0b1000000000;
        for (int index = Indices.KING_LOC_RANGE_END; --index >= Indices.KING_LOC_RANGE_BEGIN; mask >>= 1) {
            if ((mask & differences) == 0 && Globals.RC.readSharedArray(index) != 0) {
                Globals.RC.writeSharedArray(index, 0);
                newState &= ~(mask >> 5);
            }
        }

        // Write the new state to the array
        Globals.RC.writeSharedArray(Indices.RAT_KING_STATES, newState);
        previousState = newState;
    }

    public static void updateKingLocation() throws GameActionException {
        Globals.RC.writeSharedArray(KING_LOC_INDEX, Encode.loc(Globals.RC.getLocation()));
    }

    public static void readAllyKingLocations(RatKingInfo kingInfo) throws GameActionException {
        for (int index = Indices.KING_LOC_RANGE_END; --index >= Indices.KING_LOC_RANGE_BEGIN;) {
            MapLocation loc = Decode.loc(Globals.RC.readSharedArray(index));
            if (loc != null) {
                kingInfo.update(index, loc);
            } else {
                kingInfo.remove(index);
            }
        }
    }

    public static void writeCheeseMine(MapLocation loc) throws GameActionException {
        int encoding = Encode.loc(loc);
        for (int index = Indices.MINE_LOC_RANGE_END; --index >= Indices.MINE_LOC_RANGE_BEGIN;) {
            int encoded = Globals.RC.readSharedArray(index);
            MapLocation arrLoc = Decode.loc(encoded);
            // Check if we already know about this mine
            if (encoding == encoded) {
                return;
            }
            // If we hit null, it is a space we can put it in
            if (arrLoc == null) {
                System.out.println("Writing cheese mine " + loc + " at " + index);
                Globals.RC.writeSharedArray(index, Encode.loc(loc));
                return;
            }
        }
    }

    public static void readCheesemineLocations() throws GameActionException {
        for (int index = Indices.MINE_LOC_RANGE_END; --index >= Indices.MINE_LOC_RANGE_BEGIN;) {
            MapLocation loc = Decode.loc(Globals.RC.readSharedArray(index));
            if (loc == null) {
                return;
            }
            Globals.mines.getNoReload().updateFromComms(loc);
        }
    }

    public static void mineReturner(MapLocation mineLoc) throws GameActionException {
        int encoding = Encode.loc(mineLoc);
        // Find the index of the mine in the array
        for (int index = Indices.MINE_LOC_RANGE_END; --index >= Indices.MINE_LOC_RANGE_BEGIN;) {
            int encoded = Globals.RC.readSharedArray(index);
            MapLocation loc = Decode.loc(encoded);
            if (loc == null) {
                return;
            }
            if (encoding == encoded) {
                Globals.RC.writeSharedArray(Indices.MINE_LAST_RETURN_BEGIN - Indices.MINE_LOC_RANGE_BEGIN + index,
                        Globals.RC.getRoundNum() >> 1);
            }
        }
    }

    public static MapLocation checkForExpiredMiners() throws GameActionException {
        for (int index = Indices.MINE_LOC_RANGE_END; --index >= Indices.MINE_LOC_RANGE_BEGIN;) {
            MapLocation loc = Decode.loc(Globals.RC.readSharedArray(index));
            if (loc == null) {
                return null;
            }
            int lastUpdate = Globals.RC
                    .readSharedArray(Indices.MINE_LAST_RETURN_BEGIN - Indices.MINE_LOC_RANGE_BEGIN + index) << 1;
            if (lastUpdate + MINER_EXPIRE_TIMER < Globals.RC.getRoundNum()) {
                return loc;
            }
        }
        return null;
    }

    public static class POI {
        public static class ID {
            public final static int EMPTY = 0;
            public final static int RUSH = 1;
            public final static int ENEMY_KING = 2;
            public final static int CHOKE_POINT = 3;
            public final static int CAT = 4;
            public final static int CHEESE_MINE = 5;
            public final static int ALLY_KING = 6;
        }

        public final int id;
        public final MapLocation loc;

        public POI(int id, MapLocation loc) {
            this.id = id;
            this.loc = loc;
        }

        @Override
        public String toString() {
            return new StringBuilder().append((char) id).append((char) (loc.x * 64 + loc.y)).append(Character.MAX_VALUE)
                    .toString();
        }

        public StringBuilder toStringBuilder() {
            return new StringBuilder().append((char) id).append((char) (loc.x * 64 + loc.y))
                    .append(Character.MAX_VALUE);
        }

        public POI stringbuilderToPOI(StringBuilder s, int index) {
            int base = 3 * index;
            int id = s.charAt(base);
            int locInt = s.charAt(base + 1);
            return new POI(id, new MapLocation(locInt / 64, locInt % 64));
        }
    }

    // Caller is responsible for checking which slot we want to set this in
    //
    // NOTE: index is the index for the stored array in globals, not the comms array
    public static void writePOI(int index, POI poi) throws GameActionException {
        index *= 2;
        int locationIndex = Indices.POI_RANGE_BEGIN + index;
        int idIndex = Indices.POI_RANGE_BEGIN + index + 1;
        Globals.RC.writeSharedArray(locationIndex, Encode.loc(poi.loc));
        Globals.RC.writeSharedArray(idIndex, poi.id);
    }

    public static POI readPOI(int index) throws GameActionException {
        index *= 2;
        int locIndex = Indices.POI_RANGE_BEGIN + index;
        int idIndex = Indices.POI_RANGE_BEGIN + index + 1;

        int id = Globals.RC.readSharedArray(idIndex);
        if (id == POI.ID.EMPTY) {
            return null;
        }
        if (id == POI.ID.RUSH) {
            return new POI(id, SymmetryManager.getBestExpectedTarget());
        }
        int loc = Globals.RC.readSharedArray(locIndex);
        return new POI(id, Decode.loc(loc));
    }

    public static final POI[] pois = new POI[NUM_POIS];

    public static POI[] readPOIs() throws GameActionException {
        for (int i = NUM_POIS; --i >= 0;) {
            pois[i] = readPOI(i);
        }
        return pois;
    }

}
