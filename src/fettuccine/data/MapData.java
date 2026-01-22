package fettuccine.data;

import battlecode.common.*;

import fettuccine.*;

public class MapData {

    // Chunks are always 8x8, driven by the bitlength of a long

    // The number of chunks to span the map width-wise
    private static int WIDTH_CHUNKS;
    private static int HEIGHT_CHUNKS;
    private static int NUM_CHUNKS;

    public static void init() {
        WIDTH_CHUNKS = Math.ceilDiv(Globals.RC.getMapWidth(), 8);
        HEIGHT_CHUNKS = Math.ceilDiv(Globals.RC.getMapHeight(), 8);
        NUM_CHUNKS = WIDTH_CHUNKS * HEIGHT_CHUNKS;
    }

    // Gets the index of the chunk a location is in
    public static int getChunkIndex(MapLocation loc) {
        return (loc.y >>> 3) * WIDTH_CHUNKS + (loc.x >>> 3);
    }

    // Gets the index of the bit within a chunk representing this location
    public static int getLocalIndex(MapLocation loc) {
        return ((loc.y & 0b111) << 3) | (loc.x & 0b111);
    }

    // Gets the mask for a specific location within its chunk
    public static long getLocalMask(MapLocation loc) {
        return 1L << getLocalIndex(loc);
    }

    public MapData() {
        this.data = new long[NUM_CHUNKS];
    }

    // The array of chunks that compose the map data
    public final long[] data;

    // Sets a bit
    public void set(MapLocation loc) {
        data[getChunkIndex(loc)] |= getLocalMask(loc);
    }

    // Unset a bit
    public void unset(MapLocation loc) {
        data[getChunkIndex(loc)] &= ~getLocalMask(loc);
    }

    // Queries if a bit is set
    public boolean get(MapLocation loc) {
        return (data[getChunkIndex(loc)] & getLocalMask(loc)) != 0;
    }
}
