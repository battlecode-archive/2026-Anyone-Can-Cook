package bolognese.impl;

import java.util.PriorityQueue;

import battlecode.common.*;
import bolognese.util.*;

/*

The global shared array this year has 64 values from 0-1023, so 10 bits per value

*/
public class Comms {

    // We have 4 bits for squeak types
    private static final int SQUEAK_TYPE_BITLENGTH = 3;
    private static final int SQUEAK_TYPE_BITMSAK = (1 << SQUEAK_TYPE_BITLENGTH) - 1;

    // Lowest bits of every squeak are reserved for the squeak type
    public static class SqueakID {
        // Empty squeak is a squeak for the purpose of squeaking with no data
        private static final int EMPTY_SQUEAK = 0;

        // Location messages have the following:
        // 0-2: Message type
        // 3-9: Offset from robot
        // 10-15: Low bits of ID
        private static final int CAT = 1;
        private static final int ENEMY_KING = 2;
        private static final int CARRYING_RAT = 3;
        private static final int BEING_CARRIED = 4;
    }

    private static abstract class SqueakValue {
        abstract int constructMessage();
    }

    private static class SimpleSqueakValue extends SqueakValue {
        private final int squeakID;

        SimpleSqueakValue(int ID) {
            this.squeakID = ID;
        }

        final int constructMessage() {
            return squeakID;
        }
    }

    private static abstract class DirAndHpSqueakValue extends SqueakValue {
        private final Direction dir;
        private final int hp;

        abstract int getSqueakID();

        protected DirAndHpSqueakValue(Direction dir, int hp) {
            this.dir = dir;
            this.hp = hp;
        }

        static Direction decodeDir(int bits) {
            return Direction.values()[bits & 0xF];
        }

        static int decodeHp(int bits) {
            return bits >> 4;
        }

        final int constructMessage() {
            return (hp << 4) | dir.ordinal();
        }
    }

    private static class BeingCarriedSqueakValue extends DirAndHpSqueakValue {
        BeingCarriedSqueakValue(Direction dir, int hp) {
            super(dir, hp);
        }

        final int getSqueakID() {
            return SqueakID.BEING_CARRIED;
        }
    }

    private static class CarryingSqueakValue extends DirAndHpSqueakValue {
        CarryingSqueakValue(Direction dir, int hp) {
            super(dir, hp);
        }

        final int getSqueakID() {
            return SqueakID.CARRYING_RAT;
        }
    }

    private static abstract class RobotSqueakValue extends SqueakValue {
        private RobotInfo robot;

        abstract int getSqueakID();

        protected RobotSqueakValue(RobotInfo robot) {
            this.robot = robot;
        }

        static int decodeID(int bits) {
            return bits >> (SQUEAK_TYPE_BITLENGTH + 7);
        }

        static MapLocation decodeLoc(int bits, MapLocation senderLoc) {
            int encoding = (bits >> SQUEAK_TYPE_BITLENGTH) & 0b1111111;
            MapLocation loc = new MapLocation(encoding / 11, encoding % 11);
            return loc.translate(senderLoc.x - 5, senderLoc.y - 5);
        }

        final int constructMessage() {
            MapLocation myLoc = Globals.RC.getLocation();
            MapLocation kingLoc = robot.getLocation();

            int squeakId = getSqueakID(); // 3 bits
            int offsetEncoding = (kingLoc.x - myLoc.x + 5) * 11 + (kingLoc.y - myLoc.y + 5); // 7 bits
            int lowIDbits = robot.getID() & 0b111111; // 6 bits

            return squeakId | (offsetEncoding << SQUEAK_TYPE_BITLENGTH) | (lowIDbits << (SQUEAK_TYPE_BITLENGTH + 7));
        }
    }

    private static final class KingSqueakValue extends RobotSqueakValue {
        KingSqueakValue(RobotInfo king) {
            super(king);
        }

        final int getSqueakID() {
            return SqueakID.ENEMY_KING;
        }
    }

    private static final class CatSqueakValue extends RobotSqueakValue {
        CatSqueakValue(RobotInfo cat) {
            super(cat);
        }

        final int getSqueakID() {
            return SqueakID.CAT;
        }
    }

    private static final int SQUEEK_VALUE_BITLENGTH = 16;

    public static void readSqueaks() {
        Globals.carrying.reset();
        Globals.beingCarried.reset();

        // Current round has squeaks from only those who executed before us
        Message[] msgs = Globals.RC.readSqueaks(Globals.RC.getRoundNum());
        for (int i = msgs.length; --i >= 0;) {
            Message msg = msgs[i];
            Globals.spawnedBeforeMe.put(msg.getSenderID());
            handleSqueak(msg);
        }

        // Last round has mix of before and after, we already handled before last turn
        msgs = Globals.RC.readSqueaks(Globals.RC.getRoundNum() - 1);
        for (int i = msgs.length; --i >= 0;) {
            Message msg = msgs[i];
            if (!Globals.spawnedBeforeMe.contains(msg.getSenderID())) {
                Globals.spawnedAfterMe.put(msg.getSenderID());
                handleSqueak(msg);
            }
        }
    }

    public static void handleSqueak(Message msg) {
        int bytes = msg.getBytes();
        MapLocation source = msg.getSource();
        int sender = msg.getSenderID();
        int round = msg.getRound();
        int lowBytes = bytes & 0xFFFF;
        int highBytes = bytes >> 16;

        handleHalfSqueak(lowBytes, source, sender, round);
        handleHalfSqueak(highBytes, source, sender, round);
    }

    private static void handleHalfSqueak(int bits, MapLocation source, int sender, int round) {
        switch (bits & SQUEAK_TYPE_BITMSAK) {
            case SqueakID.EMPTY_SQUEAK:
                break;
            case SqueakID.CAT:
                int catID = RobotSqueakValue.decodeID(bits);
                MapLocation catLoc = RobotSqueakValue.decodeLoc(bits, source);
                Globals.enemyCats.update(catID, catLoc, round);
                break;
            case SqueakID.ENEMY_KING:
                int kingID = RobotSqueakValue.decodeID(bits);
                MapLocation kingLoc = RobotSqueakValue.decodeLoc(bits, source);
                Globals.enemyRatKings.update(kingID, kingLoc, round);
                break;
            case SqueakID.CARRYING_RAT:
                Globals.carrying.put(source, sender);
                Globals.allyBabyRats.update(sender, source, round,
                        CarryingSqueakValue.decodeHp(bits), CarryingSqueakValue.decodeDir(bits));
                break;
            case SqueakID.BEING_CARRIED:
                Globals.beingCarried.put(source, sender);
                break;
            default:
                Debugger.error("Received unknown squeak type: " + (bits & SQUEAK_TYPE_BITMSAK));
        }
    }

    private static class Squeak {
        SqueakValue value;
        int priority;
        int expirationRound;

        Squeak(SqueakValue value, int priority, int expiration) {
            this.value = value;
            this.priority = priority;
            this.expirationRound = Globals.RC.getRoundNum() + expiration;
        }
    }

    private static final int SQUEEK_QUEUE_INITIAL_CAPACITY = 16; // this is probably overkill
    private static final PriorityQueue<Squeak> squeakQueue = new PriorityQueue<>(SQUEEK_QUEUE_INITIAL_CAPACITY,
            (s0, s1) -> Integer.compare(s0.priority, s1.priority));
    private static boolean forceSqueak = false;

    public static void squeakEnemyKing(RobotInfo king, int priority, int expiration) {
        squeakQueue.add(new Squeak(new KingSqueakValue(king), priority, expiration));
    }

    public static void squeakCat(RobotInfo cat, int priority, int expiration) {
        squeakQueue.add(new Squeak(new CatSqueakValue(cat), priority, expiration));
    }

    public static void squeakBeingCarried(int priority, int expiration) {
        squeakQueue.add(
                new Squeak(new BeingCarriedSqueakValue(Globals.RC.getDirection(), Globals.RC.getHealth()), priority,
                        expiration));
    }

    public static void squeakCarrying(int priority, int expiration) {
        squeakQueue.add(new Squeak(new CarryingSqueakValue(Globals.RC.getDirection(), Globals.RC.getHealth()), priority,
                expiration));
    }

    public static void squeak() {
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
        static final int RAT_KING_SPAWNS_BEGIN = RAT_KING_STATES + 1;
        static final int RAT_KING_SPAWNS_END = RAT_KING_SPAWNS_BEGIN + 2 * GameConstants.MAX_NUMBER_OF_RAT_KINGS;
    }

    // Caches comms values to save reads / writes
    public static FastIntIntMap cache = new FastIntIntMap();

    public static int KING_LOC_INDEX = -1;
    public static int KING_HEARTBEAT_MASK;

    public static int previousState;

    private static void write(int index, int val) throws GameActionException {
        Debugger.ASSERT(Globals.RC.getType().equals(UnitType.RAT_KING), "Only rat kings can write to the shared array");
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
        int msg = squeak.value.constructMessage();
        if (squeak2 != null) {
            msg |= squeak2.value.constructMessage() << SQUEEK_VALUE_BITLENGTH;
        }
        // Actually do the squeak
        Globals.RC.squeak(msg);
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

        Debugger.ASSERT(KING_LOC_INDEX >= 0, "King ended up with invalid index: " + KING_LOC_INDEX);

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

        // Reset our spawned after me fields
        notifySpawned(0);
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

    public static void notifySpawned(int id) throws GameActionException {
        write(Indices.RAT_KING_SPAWNS_BEGIN + 2 * KING_LOC_INDEX, id % 1024);
        write(Indices.RAT_KING_SPAWNS_BEGIN + 2 * KING_LOC_INDEX + 1, id / 1024);
    }

    public static void updateSpawnedAfterMe() throws GameActionException {
        for (int index = Indices.RAT_KING_SPAWNS_END; (index -= 2) >= Indices.RAT_KING_SPAWNS_BEGIN;) {
            int value = read(index) + read(index + 1) * 1024;
            if (value != 0) {
                Globals.spawnedAfterMe.put(value);
            }
        }
    }

}
