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

    private static void write(int index, int value) {
        cache.put(index, value);
    }

    public static void flushCache() throws GameActionException {
        if (Globals.RC.getType().isRatKingType()) {
            for (int i = cache.size(); --i >= 0;) {
                Globals.RC.writeSharedArray(cache.keyAt(i), cache.valAt(i));
            }
        }
        cache.reset();
        if (Globals.RC.getType().isRatKingType()) {
            // Assume we are safe from danger, this will be overwritten if we see an enemy
            clearInDanger();
        }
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

    private static class Indices {
        static final int KING_LOC_RANGE_BEGIN = 0;
        static final int KING_LOC_RANGE_END = KING_LOC_RANGE_BEGIN + GameConstants.MAX_NUMBER_OF_RAT_KINGS;
        static final int RAT_KING_STATES = KING_LOC_RANGE_END;
        static final int KING_DANGER_BEGIN = RAT_KING_STATES + 1;
        static final int KING_DANGER_END = KING_LOC_RANGE_BEGIN + GameConstants.MAX_NUMBER_OF_RAT_KINGS;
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

        System.out.println("Registered king with index " + KING_LOC_INDEX);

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
                write(Indices.KING_DANGER_BEGIN + index, 0);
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
        kingInfo.reset();
        for (int index = Indices.KING_LOC_RANGE_END; --index >= Indices.KING_LOC_RANGE_BEGIN;) {
            MapLocation loc = Decode.loc(read(index));
            if (loc != null) {
                kingInfo.update(index, loc);
            }
        }
    }

    public static boolean amILastKing() throws GameActionException {
        return Indices.KING_LOC_RANGE_END - KING_LOC_INDEX == Globals.allyRatKings.get().size;
    }

    public static void setImInDanger() {
        write(Indices.KING_DANGER_BEGIN + KING_LOC_INDEX, 1);
    }

    public static void clearInDanger() {
        write(Indices.KING_DANGER_BEGIN + KING_LOC_INDEX, 0);
    }

    public static MapLocation getClosestKingInDanger() throws GameActionException {
        MapLocation closest = null;
        int closestDist = Integer.MAX_VALUE;
        MapLocation myLoc = Globals.RC.getLocation();
        for (int index = Indices.KING_LOC_RANGE_END; --index >= Indices.KING_LOC_RANGE_BEGIN;) {
            if (read(Indices.KING_DANGER_BEGIN + index) != 0) {
                MapLocation loc = Decode.loc(read(Indices.KING_LOC_RANGE_BEGIN + index));
                if (loc == null) {
                    if (Globals.RC.getType().isRatKingType()) {
                        write(Indices.KING_DANGER_BEGIN + index, 0);
                    }
                    continue;
                }
                int dist = myLoc.distanceSquaredTo(loc);
                if (dist < closestDist) {
                    closestDist = dist;
                    closest = loc;
                }
            }
        }
        return closest;
    }
}
