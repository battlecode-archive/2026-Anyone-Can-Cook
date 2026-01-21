package fettuccine.goals;

import battlecode.common.*;
import fettuccine.Globals;

public class SmartPath {

    // Chunks are always 8 x 8, driven by the bitlength of a long

    // Number of chunks to span the map width
    private static int WIDTH_CHUNKS;

    // Number of chunks to span the map height
    private static int HEIGHT_CHUNKS;

    // Total number of chunks to store
    private static int NUM_CHUNKS;

    public static void init() {
        WIDTH_CHUNKS = Math.ceilDiv(Globals.RC.getMapWidth(), 8);
        HEIGHT_CHUNKS = Math.ceilDiv(Globals.RC.getMapHeight(), 8);
        NUM_CHUNKS = WIDTH_CHUNKS * HEIGHT_CHUNKS;

        walls = new long[NUM_CHUNKS];
        // Check for grid bigger than the map and add artificial walls
        int leftover;
        if ((leftover = Globals.RC.getMapWidth() % 8) != 0) {
            for (int i = NUM_CHUNKS; (i -= WIDTH_CHUNKS) >= 0;) {

            }
        }

        dirt = new long[NUM_CHUNKS];
        explored = new long[NUM_CHUNKS];
        scratch = new long[NUM_CHUNKS];
    }

    // Stores our current knowledge of walls
    private static long[] walls;

    // Stores our current knowledge of dirt
    private static long[] dirt;

    // Stores our explored tiles
    private static long[] explored;

    // How many steps are we willing to take to avoid digging dirt?
    public static final int DIRT_PENALTY = 3;

    // Calculates the actual moves that should be taken to reach the target
    public static void evaluate(int weight, MapLocation target) {
        // TODO: Add caching instead of creating a new instance for every call
        new SmartPath(target).run(weight);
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

    // A scratch space to work with so we can avoid reallocations
    private static long[] scratch;

    // The pathfinding target for this instance
    private final MapLocation target;

    // The forntier buckets used for flood fill
    private final int NUM_BUCKETS = DIRT_PENALTY + 2;
    private final long[][] buckets = new long[NUM_BUCKETS][NUM_CHUNKS];

    // The cost of our current frontier
    private int d = 0;

    // Constructs a pathfinder for a given target
    private SmartPath(MapLocation target) {
        this.target = target;
    }

    // Runs the pathfinding with the provided max weight to assign to an action
    private void run(int weight) {
        System.out.println("Running with " + NUM_CHUNKS + " chunks");
        // Get our current location
        MapLocation source = Globals.RC.getLocation();

        // If our current d value is 0, seed the flood fill with our current location
        if (d == 0) {
            buckets[0][getChunkIndex(source)] = 1L << getLocalIndex(source);
        }

        // Flood fill a path to the target
        int before = Clock.getBytecodeNum();
        System.out.println("Before " + before);
        for (; (buckets[d % NUM_BUCKETS][getChunkIndex(target)] & getLocalMask(target)) == 0; ++d) {
            System.out.println("d = " + d + " - " + Clock.getBytecodeNum());

            // Dilate the current grid
            /* scratch = */ dilate(buckets[d % NUM_BUCKETS]);

            // Remove any locations that are known to be walls
            for (int i = NUM_CHUNKS; --i >= 0;) {
                scratch[i] &= ~walls[i];
            }

            if (d == 4) {
                break;
            }
        }
        int after = Clock.getBytecodeNum();
        System.out.println("After " + after + " (+" + (after - before) + ")");

        Globals.RC.resign();
    }

    // Bitmasks for chunk edges
    private static final long FILE_A = 0x0101010101010101L; // x == 0
    private static final long NOT_A = ~FILE_A;
    private static final long FILE_H = 0x8080808080808080L; // x == 7
    private static final long NOT_H = ~FILE_H;
    private static final long ROW_0 = 0x00000000000000FFL; // y == 0
    private static final long ROW_7 = 0xFF00000000000000L; // y == 7

    private void dilate(long[] source) {
        // For each non-empty chunk, do:
        // 1) intra-chunk dilation (no cross-chunk bleed)
        // 2) push edge bleed into neighbor chunks' border rows/cols (including
        // diagonals via +/-1 on that border)
        for (int idx = NUM_CHUNKS; --idx >= 0;) {
            long s = source[idx];
            if (s == 0L)
                continue;

            int cx = idx % WIDTH_CHUNKS;
            int cy = idx / WIDTH_CHUNKS;

            // ---- (1) Intra-chunk dilation (within 8x8 only) ----
            long x = s | ((s & NOT_H) << 1) | ((s & NOT_A) >>> 1);
            long y = x | (x << 8) | (x >>> 8);
            scratch[idx] |= y;

            // ---- (2) Cross-chunk bleed (push) ----

            // East neighbor (cx+1): fill neighbor FILE_A, with y +/- 1 (diagonals)
            if (cx + 1 < WIDTH_CHUNKS) {
                long col0 = (s & FILE_H) >>> 7; // our x=7 -> neighbor x=0
                long col0v = col0 | (col0 << 8) | (col0 >>> 8); // add y +/- 1
                col0v &= FILE_A; // keep only col 0
                scratch[idx + 1] |= col0v;
            }

            // West neighbor (cx-1): fill neighbor FILE_H, with y +/- 1 (diagonals)
            if (cx > 0) {
                long col7 = (s & FILE_A) << 7; // our x=0 -> neighbor x=7
                long col7v = col7 | (col7 << 8) | (col7 >>> 8); // add y +/- 1
                col7v &= FILE_H; // keep only col 7
                scratch[idx - 1] |= col7v;
            }

            // North neighbor (cy+1): fill neighbor ROW_0, with x +/- 1 (diagonals)
            if (cy + 1 < HEIGHT_CHUNKS) {
                long row0 = (s & ROW_7) >>> 56; // our y=7 -> neighbor y=0
                long row0h = row0 | ((row0 & NOT_H) << 1) | ((row0 & NOT_A) >>> 1); // add x +/- 1
                row0h &= ROW_0; // keep only row 0
                scratch[idx + WIDTH_CHUNKS] |= row0h;
            }

            // South neighbor (cy-1): fill neighbor ROW_7, with x +/- 1 (diagonals)
            if (cy > 0) {
                long row7 = (s & ROW_0) << 56; // our y=0 -> neighbor y=7
                long row7h = row7 | ((row7 & NOT_H) << 1) | ((row7 & NOT_A) >>> 1); // add x +/- 1
                row7h &= ROW_7; // keep only row 7
                scratch[idx - WIDTH_CHUNKS] |= row7h;
            }
        }
    }

    // Debug-print a chunked bitboard grid.
    // - data: chunk bitboards, row-major by chunk: idx = cx + chunksX*cy
    // - chunksX/chunksY: number of chunks in each direction
    // Prints each chunk separated by a space; blank line between chunk-rows.
    // Uses bit layout bit = x + 8*y (bottom-left origin).
    public static void printChunks(long[] data, int chunksX, int chunksY) {
        final int CHUNK_SIZE = 8;

        StringBuilder sb = new StringBuilder();

        // Chunk rows: print from top chunk-row down to bottom
        for (int cy = chunksY - 1; cy >= 0; --cy) {
            // Within each chunk, print from top row (y=7) down to bottom (y=0)
            for (int ry = CHUNK_SIZE - 1; ry >= 0; --ry) {
                for (int cx = 0; cx < chunksX; ++cx) {
                    int idx = cx + chunksX * cy;
                    long chunk = data[idx];

                    for (int rx = 0; rx < CHUNK_SIZE; ++rx) {
                        int bit = rx + (ry << 3); // rx + 8*ry
                        sb.append(((chunk >>> bit) & 1L) != 0 ? '1' : '0');
                    }

                    if (cx != chunksX - 1)
                        sb.append(' ');
                }
                sb.append('\n');
            }

            if (cy != 0)
                sb.append('\n'); // blank line between chunk rows
        }

        System.out.print(sb.toString());
    }

}
