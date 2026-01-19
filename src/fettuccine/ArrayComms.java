package fettuccine;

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

    private static class Indices {
        static final int KING_LOC_RANGE_BEGIN = 0;
        static final int KING_LOC_RANGE_END = KING_LOC_RANGE_BEGIN + GameConstants.MAX_NUMBER_OF_RAT_KINGS;
        static final int RAT_KING_STATES = KING_LOC_RANGE_END;
        static final int RAT_KING_SPAWNS_BEGIN = RAT_KING_STATES + 1;
        static final int RAT_KING_SPAWNS_END = RAT_KING_SPAWNS_BEGIN + 2 * GameConstants.MAX_NUMBER_OF_RAT_KINGS;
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

    public static void updateAllyKingLocations(RatKingInfo kingInfo) throws GameActionException {
        System.out.println("Updating locations " + Clock.getBytecodeNum());
        for (int index = Indices.KING_LOC_RANGE_END; --index >= Indices.KING_LOC_RANGE_BEGIN;) {
            System.out.println(" > " + index + " " + Clock.getBytecodeNum());
            MapLocation loc = Decode.loc(Globals.RC.readSharedArray(index));
            if (loc != null) {
                kingInfo.update(index, loc);
            } else {
                kingInfo.remove(index);
            }
        }
    }
}
