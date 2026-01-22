package fettuccine.goals;

import battlecode.common.*;
import fettuccine.Globals;
import fettuccine.data.MapData;

public class EscapeBox {

    // How many steps are we willing to take to avoid digging dirt?
    public static final int DIRT_PENALTY = 3;

    // Calculates the actual moves that should be taken to reach the target
    public static void evaluate(int weight) throws GameActionException {
        // TODO: Add caching instead of creating a new instance for every call
        new EscapeBox().run(weight);
    }

    // The target we deide to find our way towards
    private static MapLocation target;

    // Keeps track of spaces pathfinding has already visited
    private static long[] visited = new long[MapData.NUM_CHUNKS];

    // The cost of our current frontier
    private int d = 0;

    // The forntier buckets used for flood fill
    private final int NUM_BUCKETS = DIRT_PENALTY + 2;
    private long[][] buckets = new long[NUM_BUCKETS][MapData.NUM_CHUNKS];

    // Constructs a pathfinder for a given target
    private EscapeBox() {
    }

    // Runs with the provided max weight to assign to an action
    private void run(int weight) throws GameActionException {
        // Get the data we need from globals
        long[] walls = Globals.walls.get().data;
        long[] dirt = Globals.dirt.get().data;
        MapData explored = Globals.explored.get();

        // Check if the current target has been explored, if so we reset
        if (target != null && explored.get(target)) {
            System.out.println("Resetting target " + target + " since it was explored");
            d = 0;
            buckets = new long[NUM_BUCKETS][MapData.NUM_CHUNKS];
            visited = new long[MapData.NUM_CHUNKS];
            target = null;
        }

        // Pick a target if we need to
        if (target == null) {
            // If our current d value is 0, seed the flood fill with our current location
            if (d == 0) {
                MapLocation source = Globals.RC.getLocation();
                int sourceChunkIndex = MapData.getChunkIndex(source);
                long sourceChunkMask = MapData.getLocalMask(source);
                buckets[0][sourceChunkIndex] = sourceChunkMask;
                visited[sourceChunkIndex] = sourceChunkMask;
            }

            // The goal is to find the closest frontier
            int frontierChunkIndex = -1;
            long frontierChunkMask = 0;

            // Flood fill a path to the target
            outerLoop: for (; Clock.getBytecodesLeft() > 7000; ++d) {
                long[] bucket = buckets[d % NUM_BUCKETS];

                // Check if we found any unexplored tiles
                for (int i = MapData.NUM_CHUNKS; --i >= 0;) {
                    if ((frontierChunkMask = bucket[i] & ~explored.data[i]) != 0) {
                        frontierChunkIndex = i;
                        break outerLoop;
                    }
                }

                // Dilate the current grid
                long[] cand = dilate(bucket);

                // Post processing
                for (int i = MapData.NUM_CHUNKS; --i >= 0;) {
                    long candidates = cand[i];
                    // Remove any locations known to be walls or that we have visited already
                    candidates &= ~(walls[i] | visited[i]);

                    // If we didn't expand anything, new, we can skip
                    if (candidates == 0) {
                        // Need to reset the dirt slot ahead of us
                        buckets[(d + DIRT_PENALTY + 1) % NUM_BUCKETS][i] = 0;
                        continue;
                    }

                    // Add new locations to the visited list
                    visited[i] |= candidates;

                    // Set the next buckets
                    buckets[(d + 1) % NUM_BUCKETS][i] |= (candidates & ~dirt[i]);
                    buckets[(d + DIRT_PENALTY + 1) % NUM_BUCKETS][i] = (candidates & dirt[i]);
                }
            }

            // Check if we actually found the frontier
            if (frontierChunkIndex == -1) {
                return;
            }

            // Convert the frontier to a location
            int bit = Long.numberOfTrailingZeros(frontierChunkMask);
            target = new MapLocation(((frontierChunkIndex % MapData.WIDTH_CHUNKS) << 3) + (bit & 0b111),
                    ((frontierChunkIndex / MapData.WIDTH_CHUNKS) << 3) + (bit >>> 3));
        }

        // Bugnav to it - TODO: Do better than bugnav perhaps?
        BugNavGoal.evaluate(weight, target);
    }

    // Bitmasks for chunk edges
    private static final long FILE_A = 0x0101010101010101L; // x == 0
    private static final long NOT_A = ~FILE_A;
    private static final long FILE_H = 0x8080808080808080L; // x == 7
    private static final long NOT_H = ~FILE_H;
    private static final long ROW_0 = 0x00000000000000FFL; // y == 0
    private static final long ROW_7 = 0xFF00000000000000L; // y == 7

    private long[] dilate(long[] source) {
        long[] scratch = new long[MapData.NUM_CHUNKS];
        // For each non-empty chunk, do:
        // 1) intra-chunk dilation (no cross-chunk bleed)
        // 2) push edge bleed into neighbor chunks' border rows/cols (including
        // diagonals via +/-1 on that border)
        for (int idx = MapData.NUM_CHUNKS; --idx >= 0;) {
            long s = source[idx];
            if (s == 0L)
                continue;

            int cx = idx % MapData.WIDTH_CHUNKS;
            int cy = idx / MapData.WIDTH_CHUNKS;

            // ---- (1) Intra-chunk dilation (within 8x8 only) ----
            long x = s | ((s & NOT_H) << 1) | ((s & NOT_A) >>> 1);
            long y = x | (x << 8) | (x >>> 8);
            scratch[idx] |= y;

            // ---- (2) Cross-chunk bleed (push) ----

            // East neighbor (cx+1): fill neighbor FILE_A, with y +/- 1 (diagonals)
            if (cx + 1 < MapData.WIDTH_CHUNKS) {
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
            if (cy + 1 < MapData.HEIGHT_CHUNKS) {
                long row0 = (s & ROW_7) >>> 56; // our y=7 -> neighbor y=0
                long row0h = row0 | ((row0 & NOT_H) << 1) | ((row0 & NOT_A) >>> 1); // add x +/- 1
                row0h &= ROW_0; // keep only row 0
                scratch[idx + MapData.WIDTH_CHUNKS] |= row0h;
            }

            // South neighbor (cy-1): fill neighbor ROW_7, with x +/- 1 (diagonals)
            if (cy > 0) {
                long row7 = (s & ROW_0) << 56; // our y=0 -> neighbor y=7
                long row7h = row7 | ((row7 & NOT_H) << 1) | ((row7 & NOT_A) >>> 1); // add x +/- 1
                row7h &= ROW_7; // keep only row 7
                scratch[idx - MapData.WIDTH_CHUNKS] |= row7h;
            }

            // ---- (3) Diagonal chunk-corner bleed (push) ----
            // Corner bits in our chunk (bit = x + 8*y)
            final long BL = 1L << 0; // (0,0)
            final long BR = 1L << 7; // (7,0)
            final long TL = 1L << 56; // (0,7)
            final long TR = 1L << 63; // (7,7)

            // NE chunk gets our TR -> its BL
            if (cx + 1 < MapData.WIDTH_CHUNKS && cy + 1 < MapData.HEIGHT_CHUNKS) {
                if ((s & TR) != 0)
                    scratch[idx + 1 + MapData.WIDTH_CHUNKS] |= BL;
            }

            // NW chunk gets our TL -> its BR
            if (cx > 0 && cy + 1 < MapData.HEIGHT_CHUNKS) {
                if ((s & TL) != 0)
                    scratch[idx - 1 + MapData.WIDTH_CHUNKS] |= BR;
            }

            // SE chunk gets our BR -> its TL
            if (cx + 1 < MapData.WIDTH_CHUNKS && cy > 0) {
                if ((s & BR) != 0)
                    scratch[idx + 1 - MapData.WIDTH_CHUNKS] |= TL;
            }

            // SW chunk gets our BL -> its TR
            if (cx > 0 && cy > 0) {
                if ((s & BL) != 0)
                    scratch[idx - 1 - MapData.WIDTH_CHUNKS] |= TR;
            }
        }

        return scratch;
    }

    // Debug-print a chunked bitboard grid.
    // - data: chunk bitboards, row-major by chunk: idx = cx + chunksX*cy
    // - chunksX/chunksY: number of chunks in each direction
    // Prints each chunk separated by a space; blank line between chunk-rows.
    // Uses bit layout bit = x + 8*y (bottom-left origin).
    public static void printChunks(long[] data) {
        final int CHUNK_SIZE = 8;

        StringBuilder sb = new StringBuilder();

        // Chunk rows: print from top chunk-row down to bottom
        for (int cy = MapData.HEIGHT_CHUNKS - 1; cy >= 0; --cy) {
            // Within each chunk, print from top row (y=7) down to bottom (y=0)
            for (int ry = CHUNK_SIZE - 1; ry >= 0; --ry) {
                for (int cx = 0; cx < MapData.WIDTH_CHUNKS; ++cx) {
                    int idx = cx + MapData.WIDTH_CHUNKS * cy;
                    long chunk = data[idx];

                    for (int rx = 0; rx < CHUNK_SIZE; ++rx) {
                        int bit = rx + (ry << 3); // rx + 8*ry
                        sb.append(((chunk >>> bit) & 1L) != 0 ? '1' : '0');
                    }

                    if (cx != MapData.WIDTH_CHUNKS - 1)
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
