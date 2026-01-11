package japaya_alpha.impl;

import java.util.PriorityQueue;

import battlecode.common.*;
import japaya_alpha.impl.actions.Crash;
import japaya_alpha.util.*;

/*

The global shared array this year has 64 values from 0-1023, so 10 bits per value

*/
public class Comms {

    // We have 4 bits for squeak types
    private static final int SQUEAK_TYPE_BITLENGTH = 4;

    public static class SqueakID {
        private static final int EMPTY_SQUEAK = 0;
        private static final int CAT_LOCATION = 1;
        private static final int ENEMY_KING_LOCATION = 2;
    }

    private static final int SQUEEK_VALUE_BITLENGTH = 16;

    private class Squeak {
        int value;
        int priority;
        int expirationRound;

        Squeak(int value, int priority, int expiration) {
            this.value = value;
            this.priority = priority;
            this.expirationRound = Globals.RC.getRoundNum() + expiration;
        }
    }

    private static final int SQUEEK_QUEUE_INITIAL_CAPACITY = 16; // this is probably overkill
    private static final PriorityQueue<Squeak> squeakQueue = new PriorityQueue<>(SQUEEK_QUEUE_INITIAL_CAPACITY,
            (s0, s1) -> Integer.compare(s0.priority, s1.priority));
    private static boolean forceSqueak = false;

    public void squeakEnemyKingLocation(MapLocation loc, int priority, int expiration) {
        int value = (Translator.encodeLoc(loc, 0) << SQUEAK_TYPE_BITLENGTH) + SqueakID.ENEMY_KING_LOCATION;
        squeakQueue.add(new Squeak(value, priority, expiration));
    }

    public void squeakCatLocation(MapLocation loc, int priority, int expiration) {
        int value = (Translator.encodeLoc(loc, 0) << SQUEAK_TYPE_BITLENGTH) + SqueakID.CAT_LOCATION;
        squeakQueue.add(new Squeak(value, priority, expiration));
    }

    public void forceSqueak() {
        forceSqueak = true;
    }

    /*
     * The map size is 30x30 - 60x60, for 10 bit coordinates means 2x2 resolution,
     * definitely
     * sufficient.
     * 
     * We add 1 so that any 0 indices are known to be empty
     * 
     * Conversions:
     * (x, y) => i { ((x >>> 1) << 5) | (y >>> 1) }
     * 
     * i => (x, y) { (i >> 4, (i & 0b11111) << 1}
     */
    private static final int X_COORDINATE_BITLENGTH = (int) Math
            .ceil(Math.log(GameConstants.MAP_MAX_WIDTH) / Math.log(2));
    private static final int Y_COORDINATE_BITLENGTH = (int) Math
            .ceil(Math.log(GameConstants.MAP_MAX_HEIGHT) / Math.log(2));

    private static final int X_COORDINATE_BITMASK = (1 << X_COORDINATE_BITLENGTH) - 1;
    private static final int Y_COORDINATE_BITMASK = (1 << Y_COORDINATE_BITLENGTH) - 1;

    private static class Translator {
        static int encodeLoc(MapLocation loc, int compression) {
            return (((loc.x >> compression) << (Y_COORDINATE_BITLENGTH - compression)) | (loc.y >> compression)) + 1;
        }

        static MapLocation decodeLoc(int i, int compression) {
            if (i == 0) {
                return null;
            }
            --i;
            return new MapLocation((i >> (Y_COORDINATE_BITLENGTH - compression)) << compression,
                    (i & (Y_COORDINATE_BITMASK >> compression)) << compression);
        }
    }

    private static final int COMM_ARRAY_BITLENGTH = (int) Math
            .ceil(Math.log(GameConstants.COMM_ARRAY_MAX_VALUE) / Math.log(2));

    private static final int COMM_ARRAY_LOC_COMPRESSION = Math.ceilDiv(X_COORDINATE_BITLENGTH + Y_COORDINATE_BITLENGTH
            - COMM_ARRAY_BITLENGTH, 2);

    private static class Indices {
        // Rat king locations will be stored in this range
        static final int KING_LOC_RANGE_BEGIN = 0;
        static final int KING_LOC_RANGE_END = KING_LOC_RANGE_BEGIN + GameConstants.MAX_NUMBER_OF_RAT_KINGS;

        /*
         * Each king gets 2 bits:
         * - I'm alive
         * - Heartbeat
         *
         * When a king spawns in, it ticks one of the alive bits. This corresponds to an
         * index to store its location in the array. This way, each king gets a "lock"
         * on their index.
         *
         * Every round, the king is responsible for flipping its heartbeat bit. This is
         * how other kings know that it is alive. If another king notices a heartbeat
         * doesn't get flipped, it clears those bits.
         *
         * NOTE: Bytecode overflows may cause issues with this system, maybe in the
         * future we add counters for saying "If 3 turns go by, then assume dead"
         *
         * Top 5 bits are for heartbeat, bottom 5 bits are for claiming. LSB gets king
         * slot 0, MSB gets king slot 5.
         */
        static final int RAT_KING_STATES = KING_LOC_RANGE_END;
    }

    // Caches comms values to save reads / writes
    public static FastIntIntMap cache = new FastIntIntMap();

    public static int KING_LOC_INDEX = -1;
    public static int KING_HEARTBEAT_MASK;

    public static int previousState;

    private static void write(int index, int val) throws GameActionException {
        if (Globals.RC.getType().equals(UnitType.BABY_RAT)) {
            new Crash("Baby rats cannot write to shared array (and therefore comms cache)").run();
        }
        cache.put(index, val);
    }

    private static int read(int index) throws GameActionException {
        int val = cache.get(index);
        if (val == -1) {
            val = Globals.RC.readSharedArray(index);
            cache.put(index, val);
        }
        return val;
    }

    public static void flushCache() throws GameActionException {
        if (Globals.RC.getType() == UnitType.RAT_KING) {
            String pair;
            previousState = read(Indices.RAT_KING_STATES);
            while ((pair = cache.pop()) != null) {
                int sep = pair.indexOf("|");
                int index = Integer.parseInt(pair.substring(0, sep));
                int value = Integer.parseInt(pair.substring(sep + 1));
                Globals.RC.writeSharedArray(index, value);
            }
        } else {
            cache.reset();
        }
        // Reset force squeak
        boolean wasForceSet = forceSqueak;
        forceSqueak = false;

        Squeak squeak = squeakQueue.poll();
        // Poll squeaks until we get one that isn't expired
        while (squeak != null && squeak.expirationRound < Globals.RC.getRoundNum()) {
            squeak = squeakQueue.poll();
        }
        // If we didn't get one, check if we are supposed to squeak anyways
        if (squeak == null) {
            if (wasForceSet) {
                Globals.RC.squeak(SqueakID.EMPTY_SQUEAK);
            }
            return;
        }
        // Check if we can pack a second squeak into our message
        Squeak squeak2 = squeakQueue.poll();
        while (squeak2 != null && squeak.expirationRound < Globals.RC.getRoundNum()) {
            squeak2 = squeakQueue.poll();
        }
        // Merge it into squeak 1
        if (squeak2 != null) {
            squeak.value |= squeak2.value << SQUEEK_VALUE_BITLENGTH;
        }
        // Actually do the squeak
        Globals.RC.squeak(squeak.value);
    }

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
            new Crash("King ended up with invalid index").run();
        }

        // Set a heartbeat index
        KING_HEARTBEAT_MASK = (mask << 5);

        states |= mask; // Set the index to be claimed
        states ^= KING_HEARTBEAT_MASK; // Flip our heartbeat index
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
    }

    public static void updateKingLocation() throws GameActionException {
        write(KING_LOC_INDEX, Translator.encodeLoc(Globals.RC.getLocation(), COMM_ARRAY_LOC_COMPRESSION));
    }

    public static FastSpatialStorage getKingLocations() throws GameActionException {
        FastSpatialStorage kings = new FastSpatialStorage(GameConstants.MAX_NUMBER_OF_RAT_KINGS);
        for (int index = Indices.KING_LOC_RANGE_END; --index >= Indices.KING_LOC_RANGE_BEGIN;) {
            if (index == KING_LOC_INDEX) {
                kings.add(Globals.RC.getLocation());
                continue;
            }
            MapLocation loc = Translator.decodeLoc(read(index), COMM_ARRAY_LOC_COMPRESSION);
            if (loc != null) {
                kings.add(loc);
            }
        }
        return kings;
    }

}
