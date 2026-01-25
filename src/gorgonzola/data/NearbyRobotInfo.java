package gorgonzola.data;

import battlecode.common.*;

import gorgonzola.*;

public class NearbyRobotInfo {
    public MapLocation heardEnemy = null;
    public int heardEnemyRound = 0;

    // We want to store the map of enemies around us. We do this by assigning a bit
    // to each location.
    long data;
    static long walls;

    public static final long FULL_MASK = 0b1111111_1111111_1111111_1111111_1111111_1111111_1111111L;

    // NOTE: These bitmasks are all inverted, because we use them to clear the
    // spaces in that direction

    /*
     * XXXXXXX
     * OXXXXXO
     * OOXXXOO
     * OOO_OOO
     * OOOOOOO
     * OOOOOOO
     * OOOOOOO
     */
    public static final long N_BITMASK = 0b0000000_1000001_1100011_1111111_1111111_1111111_1111111L;

    /*
     * OOOXXXX
     * OOOXXXX
     * OOOXXXX
     * OOO_XXX
     * OOOOOOO
     * OOOOOOO
     * OOOOOOO
     */
    public static final long NE_BITMASK = 0b1110000_1110000_1110000_1111000_1111111_1111111_1111111L;

    /*
     * OOOOOOX
     * OOOOOXX
     * OOOOXXX
     * OOO_XXX
     * OOOOXXX
     * OOOOOXX
     * OOOOOOX
     */
    public static final long E_BITMASK = 0b1111110_1111100_1111000_1111000_1111000_1111100_1111110L;

    /*
     * OOOOOOO
     * OOOOOOO
     * OOOOOOO
     * OOO_XXX
     * OOOXXXX
     * OOOXXXX
     * OOOXXXX
     */
    public static final long SE_BITMASK = 0b1111111_1111111_1111111_1111000_1110000_1110000_1110000L;

    /*
     * OOOOOOO
     * OOOOOOO
     * OOOOOOO
     * OOO_OOO
     * OOXXXOO
     * OXXXXXO
     * XXXXXXX
     */
    public static final long S_BITMASK = 0b1111111_1111111_1111111_1111111_1100011_1000001_0000000L;

    /*
     * OOOOOOO
     * OOOOOOO
     * OOOOOOO
     * XXX_OOO
     * XXXXOOO
     * XXXXOOO
     * XXXXOOO
     */
    public static final long SW_BITMASK = 0b1111111_1111111_1111111_0001111_0000111_0000111_0000111L;

    /*
     * XOOOOOO
     * XXOOOOO
     * XXXOOOO
     * XXX_OOO
     * XXXOOOO
     * XXOOOOO
     * XOOOOOO
     */
    public static final long W_BITMASK = 0b0111111_0011111_0001111_0001111_0001111_0011111_0111111L;

    /*
     * XXXXOOO
     * XXXXOOO
     * XXXXOOO
     * XXX_OOO
     * OOOOOOO
     * OOOOOOO
     * OOOOOOO
     */
    public static final long NW_BITMASK = 0b0000111_0000111_0000111_0001111_1111111_1111111_1111111L;

    public void showDebug() throws GameActionException {
        for (int xOff = -3; xOff <= 3; xOff++) {
            for (int yOff = -3; yOff <= 3; yOff++) {
                int maxOff = Math.max(Math.abs(xOff), Math.abs(yOff));
                int red = maxOff == 1 ? 255 : 0;
                int green = maxOff == 2 ? 255 : 0;
                int blue = maxOff == 3 ? 255 : 0;
                int offsetCode = ((xOff + 3) << 4) | (yOff + 3);
                long offsetMask = switch (offsetCode) {
                    case 0x00 -> 0b0000000_0000000_0000000_0000000_0000000_0000000_1000000L;
                    case 0x10 -> 0b0000000_0000000_0000000_0000000_0000000_0000000_0100000L;
                    case 0x20 -> 0b0000000_0000000_0000000_0000000_0000000_0000000_0010000L;
                    case 0x30 -> 0b0000000_0000000_0000000_0000000_0000000_0000000_0001000L;
                    case 0x40 -> 0b0000000_0000000_0000000_0000000_0000000_0000000_0000100L;
                    case 0x50 -> 0b0000000_0000000_0000000_0000000_0000000_0000000_0000010L;
                    case 0x60 -> 0b0000000_0000000_0000000_0000000_0000000_0000000_0000001L;

                    case 0x01 -> 0b0000000_0000000_0000000_0000000_0000000_1000000_0000000L;
                    case 0x11 -> 0b0000000_0000000_0000000_0000000_0000000_0100000_0000000L;
                    case 0x21 -> 0b0000000_0000000_0000000_0000000_0000000_0010000_0000000L;
                    case 0x31 -> 0b0000000_0000000_0000000_0000000_0000000_0001000_0000000L;
                    case 0x41 -> 0b0000000_0000000_0000000_0000000_0000000_0000100_0000000L;
                    case 0x51 -> 0b0000000_0000000_0000000_0000000_0000000_0000010_0000000L;
                    case 0x61 -> 0b0000000_0000000_0000000_0000000_0000000_0000001_0000000L;

                    case 0x02 -> 0b0000000_0000000_0000000_0000000_1000000_0000000_0000000L;
                    case 0x12 -> 0b0000000_0000000_0000000_0000000_0100000_0000000_0000000L;
                    case 0x22 -> 0b0000000_0000000_0000000_0000000_0010000_0000000_0000000L;
                    case 0x32 -> 0b0000000_0000000_0000000_0000000_0001000_0000000_0000000L;
                    case 0x42 -> 0b0000000_0000000_0000000_0000000_0000100_0000000_0000000L;
                    case 0x52 -> 0b0000000_0000000_0000000_0000000_0000010_0000000_0000000L;
                    case 0x62 -> 0b0000000_0000000_0000000_0000000_0000001_0000000_0000000L;

                    case 0x03 -> 0b0000000_0000000_0000000_1000000_0000000_0000000_0000000L;
                    case 0x13 -> 0b0000000_0000000_0000000_0100000_0000000_0000000_0000000L;
                    case 0x23 -> 0b0000000_0000000_0000000_0010000_0000000_0000000_0000000L;
                    case 0x33 -> 0b0000000_0000000_0000000_0001000_0000000_0000000_0000000L;
                    case 0x43 -> 0b0000000_0000000_0000000_0000100_0000000_0000000_0000000L;
                    case 0x53 -> 0b0000000_0000000_0000000_0000010_0000000_0000000_0000000L;
                    case 0x63 -> 0b0000000_0000000_0000000_0000001_0000000_0000000_0000000L;

                    case 0x04 -> 0b0000000_0000000_1000000_0000000_0000000_0000000_0000000L;
                    case 0x14 -> 0b0000000_0000000_0100000_0000000_0000000_0000000_0000000L;
                    case 0x24 -> 0b0000000_0000000_0010000_0000000_0000000_0000000_0000000L;
                    case 0x34 -> 0b0000000_0000000_0001000_0000000_0000000_0000000_0000000L;
                    case 0x44 -> 0b0000000_0000000_0000100_0000000_0000000_0000000_0000000L;
                    case 0x54 -> 0b0000000_0000000_0000010_0000000_0000000_0000000_0000000L;
                    case 0x64 -> 0b0000000_0000000_0000001_0000000_0000000_0000000_0000000L;

                    case 0x05 -> 0b0000000_1000000_0000000_0000000_0000000_0000000_0000000L;
                    case 0x15 -> 0b0000000_0100000_0000000_0000000_0000000_0000000_0000000L;
                    case 0x25 -> 0b0000000_0010000_0000000_0000000_0000000_0000000_0000000L;
                    case 0x35 -> 0b0000000_0001000_0000000_0000000_0000000_0000000_0000000L;
                    case 0x45 -> 0b0000000_0000100_0000000_0000000_0000000_0000000_0000000L;
                    case 0x55 -> 0b0000000_0000010_0000000_0000000_0000000_0000000_0000000L;
                    case 0x65 -> 0b0000000_0000001_0000000_0000000_0000000_0000000_0000000L;

                    case 0x06 -> 0b1000000_0000000_0000000_0000000_0000000_0000000_0000000L;
                    case 0x16 -> 0b0100000_0000000_0000000_0000000_0000000_0000000_0000000L;
                    case 0x26 -> 0b0010000_0000000_0000000_0000000_0000000_0000000_0000000L;
                    case 0x36 -> 0b0001000_0000000_0000000_0000000_0000000_0000000_0000000L;
                    case 0x46 -> 0b0000100_0000000_0000000_0000000_0000000_0000000_0000000L;
                    case 0x56 -> 0b0000010_0000000_0000000_0000000_0000000_0000000_0000000L;
                    case 0x66 -> 0b0000001_0000000_0000000_0000000_0000000_0000000_0000000L;
                    default -> 0; // The coordinate was not in the grid
                };
                if ((data & offsetMask) != 0) {
                    Globals.RC.setIndicatorDot(Globals.RC.getLocation().translate(xOff, yOff), red, green, blue);
                }
            }
        }
        MapLocation nearest = getNearest();
        if (getNearest() != null) {
            Globals.RC.setIndicatorLine(Globals.RC.getLocation(), nearest, 255, 255, 255);
        }
    }

    public void clear() {
        data = 0;
    }

    public void clear(Direction dir) {
        data &= switch (dir) {
            case NORTH -> N_BITMASK;
            case NORTHEAST -> NE_BITMASK;
            case EAST -> E_BITMASK;
            case SOUTHEAST -> SE_BITMASK;
            case SOUTH -> S_BITMASK;
            case SOUTHWEST -> SW_BITMASK;
            case WEST -> W_BITMASK;
            case NORTHWEST -> NW_BITMASK;
            default -> FULL_MASK;
        };
    }

    // NOTE: This must be called on the class after moving
    public static void updateWallsMove(Direction dir) {
        switch (dir) {
            case NORTH:
                walls >>= 7;
                break;
            case NORTHEAST:
                walls &= 0b0111111_0111111_0111111_0111111_0111111_0111111_0111111L;
                walls >>= 6;
                break;
            case EAST:
                walls &= 0b0111111_0111111_0111111_0111111_0111111_0111111_0111111L;
                walls <<= 1;
                break;
            case SOUTHEAST:
                walls &= 0b0111111_0111111_0111111_0111111_0111111_0111111_0111111L;
                walls <<= 8;
                break;
            case SOUTH:
                walls <<= 7;
                break;
            case SOUTHWEST:
                walls &= 0b1111110_1111110_1111110_1111110_1111110_1111110_1111110L;
                walls <<= 6;
                break;
            case WEST:
                walls &= 0b1111110_1111110_1111110_1111110_1111110_1111110_1111110L;
                walls >>= 1;
                break;
            case NORTHWEST:
                walls &= 0b1111110_1111110_1111110_1111110_1111110_1111110_1111110L;
                walls >>= 8;
                break;
            case CENTER:
                // Do nothing
        }
        // Eliminate any overflow and remove center from enemy list
        walls &= 0b1111111_1111111_1111111_1110111_1111111_1111111_1111111L;
    }

    // NOTE: This must be called for each instance after moving
    public void updateMove(Direction dir) {
        switch (dir) {
            case NORTH:
                data >>= 7;
                break;
            case NORTHEAST:
                data &= 0b0111111_0111111_0111111_0111111_0111111_0111111_0111111L;
                data >>= 6;
                break;
            case EAST:
                data &= 0b0111111_0111111_0111111_0111111_0111111_0111111_0111111L;
                data <<= 1;
                break;
            case SOUTHEAST:
                data &= 0b0111111_0111111_0111111_0111111_0111111_0111111_0111111L;
                data <<= 8;
                break;
            case SOUTH:
                data <<= 7;
                break;
            case SOUTHWEST:
                data &= 0b1111110_1111110_1111110_1111110_1111110_1111110_1111110L;
                data <<= 6;
                break;
            case WEST:
                data &= 0b1111110_1111110_1111110_1111110_1111110_1111110_1111110L;
                data >>= 1;
                break;
            case NORTHWEST:
                data &= 0b1111110_1111110_1111110_1111110_1111110_1111110_1111110L;
                data >>= 8;
                break;
            case CENTER:
                // Do nothing
        }
        // Eliminate any overflow and remove center from enemy list
        data &= 0b1111111_1111111_1111111_1110111_1111111_1111111_1111111L;

        // Clear heard enemy if we see it
        if (heardEnemy != null && (Globals.RC.getLocation().isWithinDistanceSquared(heardEnemy,
                UnitType.BABY_RAT.getVisionRadiusSquared(), dir, UnitType.BABY_RAT.getVisionAngle())
                || Globals.RC.getRoundNum() - heardEnemyRound > 10)) {
            heardEnemy = null;
        }
    }

    public static void addWall(MapLocation loc) {
        MapLocation myLoc = Globals.RC.getLocation();
        int offsetCode = ((loc.x - myLoc.x + 3) << 4) | (loc.y - myLoc.y + 3);
        walls |= switch (offsetCode) {
            case 0x00 -> 0b0000000_0000000_0000000_0000000_0000000_0000000_1000000L;
            case 0x10 -> 0b0000000_0000000_0000000_0000000_0000000_0000000_0100000L;
            case 0x20 -> 0b0000000_0000000_0000000_0000000_0000000_0000000_0010000L;
            case 0x30 -> 0b0000000_0000000_0000000_0000000_0000000_0000000_0001000L;
            case 0x40 -> 0b0000000_0000000_0000000_0000000_0000000_0000000_0000100L;
            case 0x50 -> 0b0000000_0000000_0000000_0000000_0000000_0000000_0000010L;
            case 0x60 -> 0b0000000_0000000_0000000_0000000_0000000_0000000_0000001L;

            case 0x01 -> 0b0000000_0000000_0000000_0000000_0000000_1000000_0000000L;
            case 0x11 -> 0b0000000_0000000_0000000_0000000_0000000_0100000_0000000L;
            case 0x21 -> 0b0000000_0000000_0000000_0000000_0000000_0010000_0000000L;
            case 0x31 -> 0b0000000_0000000_0000000_0000000_0000000_0001000_0000000L;
            case 0x41 -> 0b0000000_0000000_0000000_0000000_0000000_0000100_0000000L;
            case 0x51 -> 0b0000000_0000000_0000000_0000000_0000000_0000010_0000000L;
            case 0x61 -> 0b0000000_0000000_0000000_0000000_0000000_0000001_0000000L;

            case 0x02 -> 0b0000000_0000000_0000000_0000000_1000000_0000000_0000000L;
            case 0x12 -> 0b0000000_0000000_0000000_0000000_0100000_0000000_0000000L;
            case 0x22 -> 0b0000000_0000000_0000000_0000000_0010000_0000000_0000000L;
            case 0x32 -> 0b0000000_0000000_0000000_0000000_0001000_0000000_0000000L;
            case 0x42 -> 0b0000000_0000000_0000000_0000000_0000100_0000000_0000000L;
            case 0x52 -> 0b0000000_0000000_0000000_0000000_0000010_0000000_0000000L;
            case 0x62 -> 0b0000000_0000000_0000000_0000000_0000001_0000000_0000000L;

            case 0x03 -> 0b0000000_0000000_0000000_1000000_0000000_0000000_0000000L;
            case 0x13 -> 0b0000000_0000000_0000000_0100000_0000000_0000000_0000000L;
            case 0x23 -> 0b0000000_0000000_0000000_0010000_0000000_0000000_0000000L;
            // SKIP 0x33, THIS IS OUR CURRENT LOCATION, DON'T STORE ENEMIES AT IT
            case 0x43 -> 0b0000000_0000000_0000000_0000100_0000000_0000000_0000000L;
            case 0x53 -> 0b0000000_0000000_0000000_0000010_0000000_0000000_0000000L;
            case 0x63 -> 0b0000000_0000000_0000000_0000001_0000000_0000000_0000000L;

            case 0x04 -> 0b0000000_0000000_1000000_0000000_0000000_0000000_0000000L;
            case 0x14 -> 0b0000000_0000000_0100000_0000000_0000000_0000000_0000000L;
            case 0x24 -> 0b0000000_0000000_0010000_0000000_0000000_0000000_0000000L;
            case 0x34 -> 0b0000000_0000000_0001000_0000000_0000000_0000000_0000000L;
            case 0x44 -> 0b0000000_0000000_0000100_0000000_0000000_0000000_0000000L;
            case 0x54 -> 0b0000000_0000000_0000010_0000000_0000000_0000000_0000000L;
            case 0x64 -> 0b0000000_0000000_0000001_0000000_0000000_0000000_0000000L;

            case 0x05 -> 0b0000000_1000000_0000000_0000000_0000000_0000000_0000000L;
            case 0x15 -> 0b0000000_0100000_0000000_0000000_0000000_0000000_0000000L;
            case 0x25 -> 0b0000000_0010000_0000000_0000000_0000000_0000000_0000000L;
            case 0x35 -> 0b0000000_0001000_0000000_0000000_0000000_0000000_0000000L;
            case 0x45 -> 0b0000000_0000100_0000000_0000000_0000000_0000000_0000000L;
            case 0x55 -> 0b0000000_0000010_0000000_0000000_0000000_0000000_0000000L;
            case 0x65 -> 0b0000000_0000001_0000000_0000000_0000000_0000000_0000000L;

            case 0x06 -> 0b1000000_0000000_0000000_0000000_0000000_0000000_0000000L;
            case 0x16 -> 0b0100000_0000000_0000000_0000000_0000000_0000000_0000000L;
            case 0x26 -> 0b0010000_0000000_0000000_0000000_0000000_0000000_0000000L;
            case 0x36 -> 0b0001000_0000000_0000000_0000000_0000000_0000000_0000000L;
            case 0x46 -> 0b0000100_0000000_0000000_0000000_0000000_0000000_0000000L;
            case 0x56 -> 0b0000010_0000000_0000000_0000000_0000000_0000000_0000000L;
            case 0x66 -> 0b0000001_0000000_0000000_0000000_0000000_0000000_0000000L;
            default -> 0; // The coordinate was not in the grid
        };
    }

    public void addRobot(MapLocation loc) {
        MapLocation myLoc = Globals.RC.getLocation();
        int offsetCode = ((loc.x - myLoc.x + 3) << 4) | (loc.y - myLoc.y + 3);
        data |= switch (offsetCode) {
            case 0x00 -> 0b0000000_0000000_0000000_0000000_0000000_0000000_1000000L;
            case 0x10 -> 0b0000000_0000000_0000000_0000000_0000000_0000000_0100000L;
            case 0x20 -> 0b0000000_0000000_0000000_0000000_0000000_0000000_0010000L;
            case 0x30 -> 0b0000000_0000000_0000000_0000000_0000000_0000000_0001000L;
            case 0x40 -> 0b0000000_0000000_0000000_0000000_0000000_0000000_0000100L;
            case 0x50 -> 0b0000000_0000000_0000000_0000000_0000000_0000000_0000010L;
            case 0x60 -> 0b0000000_0000000_0000000_0000000_0000000_0000000_0000001L;

            case 0x01 -> 0b0000000_0000000_0000000_0000000_0000000_1000000_0000000L;
            case 0x11 -> 0b0000000_0000000_0000000_0000000_0000000_0100000_0000000L;
            case 0x21 -> 0b0000000_0000000_0000000_0000000_0000000_0010000_0000000L;
            case 0x31 -> 0b0000000_0000000_0000000_0000000_0000000_0001000_0000000L;
            case 0x41 -> 0b0000000_0000000_0000000_0000000_0000000_0000100_0000000L;
            case 0x51 -> 0b0000000_0000000_0000000_0000000_0000000_0000010_0000000L;
            case 0x61 -> 0b0000000_0000000_0000000_0000000_0000000_0000001_0000000L;

            case 0x02 -> 0b0000000_0000000_0000000_0000000_1000000_0000000_0000000L;
            case 0x12 -> 0b0000000_0000000_0000000_0000000_0100000_0000000_0000000L;
            case 0x22 -> 0b0000000_0000000_0000000_0000000_0010000_0000000_0000000L;
            case 0x32 -> 0b0000000_0000000_0000000_0000000_0001000_0000000_0000000L;
            case 0x42 -> 0b0000000_0000000_0000000_0000000_0000100_0000000_0000000L;
            case 0x52 -> 0b0000000_0000000_0000000_0000000_0000010_0000000_0000000L;
            case 0x62 -> 0b0000000_0000000_0000000_0000000_0000001_0000000_0000000L;

            case 0x03 -> 0b0000000_0000000_0000000_1000000_0000000_0000000_0000000L;
            case 0x13 -> 0b0000000_0000000_0000000_0100000_0000000_0000000_0000000L;
            case 0x23 -> 0b0000000_0000000_0000000_0010000_0000000_0000000_0000000L;
            // SKIP 0x33, THIS IS OUR CURRENT LOCATION, DON'T STORE ENEMIES AT IT
            case 0x43 -> 0b0000000_0000000_0000000_0000100_0000000_0000000_0000000L;
            case 0x53 -> 0b0000000_0000000_0000000_0000010_0000000_0000000_0000000L;
            case 0x63 -> 0b0000000_0000000_0000000_0000001_0000000_0000000_0000000L;

            case 0x04 -> 0b0000000_0000000_1000000_0000000_0000000_0000000_0000000L;
            case 0x14 -> 0b0000000_0000000_0100000_0000000_0000000_0000000_0000000L;
            case 0x24 -> 0b0000000_0000000_0010000_0000000_0000000_0000000_0000000L;
            case 0x34 -> 0b0000000_0000000_0001000_0000000_0000000_0000000_0000000L;
            case 0x44 -> 0b0000000_0000000_0000100_0000000_0000000_0000000_0000000L;
            case 0x54 -> 0b0000000_0000000_0000010_0000000_0000000_0000000_0000000L;
            case 0x64 -> 0b0000000_0000000_0000001_0000000_0000000_0000000_0000000L;

            case 0x05 -> 0b0000000_1000000_0000000_0000000_0000000_0000000_0000000L;
            case 0x15 -> 0b0000000_0100000_0000000_0000000_0000000_0000000_0000000L;
            case 0x25 -> 0b0000000_0010000_0000000_0000000_0000000_0000000_0000000L;
            case 0x35 -> 0b0000000_0001000_0000000_0000000_0000000_0000000_0000000L;
            case 0x45 -> 0b0000000_0000100_0000000_0000000_0000000_0000000_0000000L;
            case 0x55 -> 0b0000000_0000010_0000000_0000000_0000000_0000000_0000000L;
            case 0x65 -> 0b0000000_0000001_0000000_0000000_0000000_0000000_0000000L;

            case 0x06 -> 0b1000000_0000000_0000000_0000000_0000000_0000000_0000000L;
            case 0x16 -> 0b0100000_0000000_0000000_0000000_0000000_0000000_0000000L;
            case 0x26 -> 0b0010000_0000000_0000000_0000000_0000000_0000000_0000000L;
            case 0x36 -> 0b0001000_0000000_0000000_0000000_0000000_0000000_0000000L;
            case 0x46 -> 0b0000100_0000000_0000000_0000000_0000000_0000000_0000000L;
            case 0x56 -> 0b0000010_0000000_0000000_0000000_0000000_0000000_0000000L;
            case 0x66 -> 0b0000001_0000000_0000000_0000000_0000000_0000000_0000000L;
            default -> 0; // The coordinate was not in the grid
        };
    }

    public void addRobotHeard(MapLocation loc) {
        heardEnemy = loc;
        heardEnemyRound = Globals.RC.getRoundNum();
    }

    public void removeRobot(MapLocation loc) {
        MapLocation myLoc = Globals.RC.getLocation();
        int offsetCode = ((loc.x - myLoc.x + 3) << 4) | (loc.y - myLoc.y + 3);
        data &= switch (offsetCode) {
            case 0x00 -> 0b1111111_1111111_1111111_1111111_1111111_1111111_0111111L;
            case 0x10 -> 0b1111111_1111111_1111111_1111111_1111111_1111111_1011111L;
            case 0x20 -> 0b1111111_1111111_1111111_1111111_1111111_1111111_1101111L;
            case 0x30 -> 0b1111111_1111111_1111111_1111111_1111111_1111111_1110111L;
            case 0x40 -> 0b1111111_1111111_1111111_1111111_1111111_1111111_1111011L;
            case 0x50 -> 0b1111111_1111111_1111111_1111111_1111111_1111111_1111101L;
            case 0x60 -> 0b1111111_1111111_1111111_1111111_1111111_1111111_1111110L;

            case 0x01 -> 0b1111111_1111111_1111111_1111111_1111111_0111111_1111111L;
            case 0x11 -> 0b1111111_1111111_1111111_1111111_1111111_1011111_1111111L;
            case 0x21 -> 0b1111111_1111111_1111111_1111111_1111111_1101111_1111111L;
            case 0x31 -> 0b1111111_1111111_1111111_1111111_1111111_1110111_1111111L;
            case 0x41 -> 0b1111111_1111111_1111111_1111111_1111111_1111011_1111111L;
            case 0x51 -> 0b1111111_1111111_1111111_1111111_1111111_1111101_1111111L;
            case 0x61 -> 0b1111111_1111111_1111111_1111111_1111111_1111110_1111111L;

            case 0x02 -> 0b1111111_1111111_1111111_1111111_0111111_1111111_1111111L;
            case 0x12 -> 0b1111111_1111111_1111111_1111111_1011111_1111111_1111111L;
            case 0x22 -> 0b1111111_1111111_1111111_1111111_1101111_1111111_1111111L;
            case 0x32 -> 0b1111111_1111111_1111111_1111111_1110111_1111111_1111111L;
            case 0x42 -> 0b1111111_1111111_1111111_1111111_1111011_1111111_1111111L;
            case 0x52 -> 0b1111111_1111111_1111111_1111111_1111101_1111111_1111111L;
            case 0x62 -> 0b1111111_1111111_1111111_1111111_1111110_1111111_1111111L;

            case 0x03 -> 0b1111111_1111111_1111111_0111111_1111111_1111111_1111111L;
            case 0x13 -> 0b1111111_1111111_1111111_1011111_1111111_1111111_1111111L;
            case 0x23 -> 0b1111111_1111111_1111111_1101111_1111111_1111111_1111111L;
            case 0x33 -> 0b1111111_1111111_1111111_1110111_1111111_1111111_1111111L;
            case 0x43 -> 0b1111111_1111111_1111111_1111011_1111111_1111111_1111111L;
            case 0x53 -> 0b1111111_1111111_1111111_1111101_1111111_1111111_1111111L;
            case 0x63 -> 0b1111111_1111111_1111111_1111110_1111111_1111111_1111111L;

            case 0x04 -> 0b1111111_1111111_0111111_1111111_1111111_1111111_1111111L;
            case 0x14 -> 0b1111111_1111111_1011111_1111111_1111111_1111111_1111111L;
            case 0x24 -> 0b1111111_1111111_1101111_1111111_1111111_1111111_1111111L;
            case 0x34 -> 0b1111111_1111111_1110111_1111111_1111111_1111111_1111111L;
            case 0x44 -> 0b1111111_1111111_1111011_1111111_1111111_1111111_1111111L;
            case 0x54 -> 0b1111111_1111111_1111101_1111111_1111111_1111111_1111111L;
            case 0x64 -> 0b1111111_1111111_1111110_1111111_1111111_1111111_1111111L;

            case 0x05 -> 0b1111111_0111111_1111111_1111111_1111111_1111111_1111111L;
            case 0x15 -> 0b1111111_1011111_1111111_1111111_1111111_1111111_1111111L;
            case 0x25 -> 0b1111111_1101111_1111111_1111111_1111111_1111111_1111111L;
            case 0x35 -> 0b1111111_1110111_1111111_1111111_1111111_1111111_1111111L;
            case 0x45 -> 0b1111111_1111011_1111111_1111111_1111111_1111111_1111111L;
            case 0x55 -> 0b1111111_1111101_1111111_1111111_1111111_1111111_1111111L;
            case 0x65 -> 0b1111111_1111110_1111111_1111111_1111111_1111111_1111111L;

            case 0x06 -> 0b0111111_1111111_1111111_1111111_1111111_1111111_1111111L;
            case 0x16 -> 0b1011111_1111111_1111111_1111111_1111111_1111111_1111111L;
            case 0x26 -> 0b1101111_1111111_1111111_1111111_1111111_1111111_1111111L;
            case 0x36 -> 0b1110111_1111111_1111111_1111111_1111111_1111111_1111111L;
            case 0x46 -> 0b1111011_1111111_1111111_1111111_1111111_1111111_1111111L;
            case 0x56 -> 0b1111101_1111111_1111111_1111111_1111111_1111111_1111111L;
            case 0x66 -> 0b1111110_1111111_1111111_1111111_1111111_1111111_1111111L;
            default -> 0b1111111_1111111_1111111_1111111_1111111_1111111_1111111L; // The coordinate was not in the grid
        };
    }

    // Masks for the locations we would be at after moving
    private static final long LOC_CENTER_MASK = 0b0000000_0000000_0000000_0001000_0000000_0000000_0000000L;
    private static final long LOC_NORTH_MASK = 0b0000000_0000000_0001000_0000000_0000000_0000000_0000000L;
    private static final long LOC_NORTHEAST_MASK = 0b0000000_0000000_0000100_0000000_0000000_0000000_0000000L;
    private static final long LOC_EAST_MASK = 0b0000000_0000000_0000000_0000100_0000000_0000000_0000000L;
    private static final long LOC_SOUTHEAST_MASK = 0b0000000_0000000_0000000_0000000_0000100_0000000_0000000L;
    private static final long LOC_SOUTH_MASK = 0b0000000_0000000_0000000_0000000_0001000_0000000_0000000L;
    private static final long LOC_SOUTHWEST_MASK = 0b0000000_0000000_0000000_0000000_0010000_0000000_0000000L;
    private static final long LOC_WEST_MASK = 0b0000000_0000000_0000000_0010000_0000000_0000000_0000000L;
    private static final long LOC_NORTHWEST_MASK = 0b0000000_0000000_0010000_0000000_0000000_0000000_0000000L;

    // 3x3 kernels for the different directions we could have moved
    private static final long CHEBY_NORTH_MASK = 0b0000000_0011100_0011100_0011100_0000000_0000000_0000000L;
    private static final long CHEBY_NORTHEAST_MASK = 0b0000000_0001110_0001110_0001110_0000000_0000000_0000000L;
    private static final long CHEBY_EAST_MASK = 0b0000000_0000000_0001110_0001110_0001110_0000000_0000000L;
    private static final long CHEBY_SOUTHEAST_MASK = 0b0000000_0000000_0000000_0001110_0001110_0001110_0000000L;
    private static final long CHEBY_SOUTH_MASK = 0b0000000_0000000_0000000_0011100_0011100_0011100_0000000L;
    private static final long CHEBY_SOUTHWEST_MASK = 0b0000000_0000000_0000000_0111000_0111000_0111000_0000000L;
    private static final long CHEBY_WEST_MASK = 0b0000000_0000000_0111000_0111000_0111000_0000000_0000000L;
    private static final long CHEBY_NORTHWEST_MASK = 0b0000000_0111000_0111000_0111000_0000000_0000000_0000000L;
    private static final long CHEBY_CENTER_MASK = 0b0000000_0000000_0011100_0011100_0011100_0000000_0000000L;

    public int getNumInCheby1(Direction dir) {
        // We can skip flood fill here:
        // - If there is a wall at the location we are checking, we can't move here
        // - If there is a wall blocking an enemy, there isn't an enemy there
        // - No other walls matter
        return Long.bitCount(data & ~LOC_CENTER_MASK & switch (dir) {
            case NORTH -> CHEBY_NORTH_MASK & ~LOC_NORTH_MASK;
            case NORTHEAST -> CHEBY_NORTHEAST_MASK & ~LOC_NORTHEAST_MASK;
            case EAST -> CHEBY_EAST_MASK & ~LOC_EAST_MASK;
            case SOUTHEAST -> CHEBY_SOUTHEAST_MASK & ~LOC_SOUTHEAST_MASK;
            case SOUTH -> CHEBY_SOUTH_MASK & ~LOC_SOUTH_MASK;
            case SOUTHWEST -> CHEBY_SOUTHWEST_MASK & ~LOC_SOUTHWEST_MASK;
            case WEST -> CHEBY_WEST_MASK & ~LOC_WEST_MASK;
            case NORTHWEST -> CHEBY_NORTHWEST_MASK & ~LOC_NORTHWEST_MASK;
            case CENTER -> CHEBY_CENTER_MASK;
        });
    }

    public long dilate(long value) {
        value |= (value >> 7) | ((value << 7) & FULL_MASK); // North / south
        // East / west
        value |= ((value & 0b1111110_1111110_1111110_1111110_1111110_1111110_1111110L) >> 1)
                | ((value & 0b0111111_0111111_0111111_0111111_0111111_0111111_0111111L) << 1);
        return value;
    }

    public int getNumInCheby2(Direction dir) {
        // Get the 3x3 within cheby1 of the choice dir
        long cheby1Mask = switch (dir) {
            case NORTH -> CHEBY_NORTH_MASK;
            case NORTHEAST -> CHEBY_NORTHEAST_MASK;
            case EAST -> CHEBY_EAST_MASK;
            case SOUTHEAST -> CHEBY_SOUTHEAST_MASK;
            case SOUTH -> CHEBY_SOUTH_MASK;
            case SOUTHWEST -> CHEBY_SOUTHWEST_MASK;
            case WEST -> CHEBY_WEST_MASK;
            case NORTHWEST -> CHEBY_NORTHWEST_MASK;
            case CENTER -> CHEBY_CENTER_MASK;
        };

        // Remove walls
        long reachable = cheby1Mask & ~walls;

        // Dilate the reachable tiles
        reachable = dilate(reachable);

        // Remove walls and cheby1 distances
        reachable &= ~(walls | cheby1Mask);

        // Return the mask with the enemies
        return Long.bitCount(data & reachable);
    }

    public int getNumInCheby3(Direction dir) {
        // Get the 3x3 within cheby1 of the choice dir
        long cheby1Mask = switch (dir) {
            case NORTH -> CHEBY_NORTH_MASK;
            case NORTHEAST -> CHEBY_NORTHEAST_MASK;
            case EAST -> CHEBY_EAST_MASK;
            case SOUTHEAST -> CHEBY_SOUTHEAST_MASK;
            case SOUTH -> CHEBY_SOUTH_MASK;
            case SOUTHWEST -> CHEBY_SOUTHWEST_MASK;
            case WEST -> CHEBY_WEST_MASK;
            case NORTHWEST -> CHEBY_NORTHWEST_MASK;
            case CENTER -> CHEBY_CENTER_MASK;
        };

        // Remove walls
        long reachable = cheby1Mask & ~walls;

        reachable = dilate(reachable);

        // Remove walls
        reachable &= ~walls;

        // We want to ignore cheby 2 when calculating cheby 3
        long reachable2 = reachable;

        reachable = dilate(reachable);

        // Remove the walls and cheby2 reachable tiles to only get cheby 3 reachable
        reachable &= ~(walls | reachable2);

        // Return the mask with the enemies
        return Long.bitCount(data & reachable);
    }

    public int getNumInCheby4(Direction dir) {
        // Get the 3x3 within cheby1 of the choice dir
        long cheby1Mask = switch (dir) {
            case NORTH -> CHEBY_NORTH_MASK;
            case NORTHEAST -> CHEBY_NORTHEAST_MASK;
            case EAST -> CHEBY_EAST_MASK;
            case SOUTHEAST -> CHEBY_SOUTHEAST_MASK;
            case SOUTH -> CHEBY_SOUTH_MASK;
            case SOUTHWEST -> CHEBY_SOUTHWEST_MASK;
            case WEST -> CHEBY_WEST_MASK;
            case NORTHWEST -> CHEBY_NORTHWEST_MASK;
            case CENTER -> CHEBY_CENTER_MASK;
        };

        // Remove walls to get cheby 1
        long reachable = cheby1Mask & ~walls;

        // Dilate & remove walls to get cheby 2
        reachable = dilate(reachable);
        reachable &= ~walls;

        // Dilate & remove walls to get cheby 3
        reachable = dilate(reachable);
        reachable &= ~walls;
        long reachable3 = reachable;

        // Dildtae, remove walls, remove reachable 3 to get cheby 4 only
        reachable = dilate(reachable);
        reachable &= ~(walls | reachable3);

        // Return the mask with the robots
        return Long.bitCount(data & reachable);
    }

    // NOTE: If we can't reach it in cheby 3, we assume we can reach it in 4 steps
    public int getNearestDist(Direction dir) {
        if (data == 0) {
            return Integer.MAX_VALUE;
        }
        if (getNumInCheby1(dir) != 0) {
            return 1;
        }
        if (getNumInCheby2(dir) != 0) {
            return 2;
        }
        if (getNumInCheby3(dir) != 0) {
            return 3;
        }
        if (getNumInCheby4(dir) != 0) {
            return 4;
        }
        return 5;
    }

    public int getNum() {
        return Long.bitCount(data);
    }

    public MapLocation getNearest() {
        if (data == 0) {
            return null;
        }
        // Distance sq 1
        if ((data & 0b0000000_0000000_0001000_0010100_0001000_0000000_0000000L) != 0) {
            if ((data & 0b0000000_0000000_0001000_0000000_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(0, 1);
            }
            if ((data & 0b0000000_0000000_0000000_0010000_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(-1, 0);
            }
            if ((data & 0b0000000_0000000_0000000_0000100_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(1, 0);
            }
            if ((data & 0b0000000_0000000_0000000_0000000_0001000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(0, -1);
            }
            throw new RuntimeException("IF THIS THROWS I MADE A TYPO 1");
        }
        // Distance sq 2
        if ((data & 0b0000000_0000000_0010100_0000000_0010100_0000000_0000000L) != 0) {
            if ((data & 0b0000000_0000000_0010000_0000000_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(-1, 1);
            }
            if ((data & 0b0000000_0000000_0000100_0000000_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(1, 1);
            }
            if ((data & 0b0000000_0000000_0000000_0000000_0010000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(-1, -1);
            }
            if ((data & 0b0000000_0000000_0000000_0000000_0000100_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(1, -1);
            }
            throw new RuntimeException("IF THIS THROWS I MADE A TYPO 2");
        }
        // Distance sq 4
        if ((data & 0b0000000_0001000_0000000_0100010_0000000_0001000_0000000L) != 0) {
            if ((data & 0b0000000_0001000_0000000_0000000_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(0, 2);
            }
            if ((data & 0b0000000_0000000_0000000_0100000_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(-2, 0);
            }
            if ((data & 0b0000000_0000000_0000000_0000010_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(2, 0);
            }
            if ((data & 0b0000000_0000000_0000000_0000000_0000000_0001000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(0, -2);
            }
            throw new RuntimeException("IF THIS THROWS I MADE A TYPO 4");
        }
        // Distance sq 5
        if ((data & 0b0000000_0010100_0100010_0000000_0100010_0010100_0000000L) != 0) {
            if ((data & 0b0000000_0010000_0000000_0000000_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(-1, 2);
            }
            if ((data & 0b0000000_0000100_0000000_0000000_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(1, 2);
            }
            if ((data & 0b0000000_0000000_0100000_0000000_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(-2, 1);
            }
            if ((data & 0b0000000_0000000_0000010_0000000_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(2, 1);
            }
            if ((data & 0b0000000_0000000_0000000_0000000_0100000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(-2, -1);
            }
            if ((data & 0b0000000_0000000_0000000_0000000_0000010_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(2, -1);
            }
            if ((data & 0b0000000_0000000_0000000_0000000_0000000_0010000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(-1, -2);
            }
            if ((data & 0b0000000_0000000_0000000_0000000_0000000_0000100_0000000L) != 0) {
                return Globals.RC.getLocation().translate(1, -2);
            }

            throw new RuntimeException("IF THIS THROWS I MADE A TYPO 5");
        }
        // Distance sq 8
        if ((data & 0b0000000_0100010_0000000_0000000_0000000_0100010_0000000L) != 0) {
            if ((data & 0b0000000_0100000_0000000_0000000_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(-2, 2);
            }
            if ((data & 0b0000000_0000010_0000000_0000000_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(2, 2);
            }
            if ((data & 0b0000000_0000000_0000000_0000000_0000000_0100000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(-2, -2);
            }
            if ((data & 0b0000000_0000000_0000000_0000000_0000000_0000010_0000000L) != 0) {
                return Globals.RC.getLocation().translate(2, -2);
            }

            throw new RuntimeException("IF THIS THROWS I MADE A TYPO 8");
        }
        // Distance sq 9
        if ((data & 0b0001000_0000000_0000000_1000001_0000000_0000000_0001000L) != 0) {
            if ((data & 0b0001000_0000000_0000000_0000000_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(0, 3);
            }
            if ((data & 0b0000000_0000000_0000000_1000000_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(-3, 0);
            }
            if ((data & 0b0000000_0000000_0000000_0000001_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(3, 0);
            }
            if ((data & 0b0000000_0000000_0000000_0000000_0000000_0000000_0001000L) != 0) {
                return Globals.RC.getLocation().translate(0, -3);
            }
            throw new RuntimeException("IF THIS THROWS I MADE A TYPO 9");
        }
        // Distance sq 10
        if ((data & 0b0010100_0000000_1000001_0000000_1000001_0000000_0010100L) != 0) {
            if ((data & 0b0010000_0000000_0000000_0000000_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(-1, 3);
            }
            if ((data & 0b0000100_0000000_0000000_0000000_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(1, 3);
            }
            if ((data & 0b0000000_0000000_1000000_0000000_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(-3, 1);
            }
            if ((data & 0b0000000_0000000_0000001_0000000_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(3, 1);
            }
            if ((data & 0b0000000_0000000_0000000_0000000_1000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(-3, -1);
            }
            if ((data & 0b0000000_0000000_0000000_0000000_0000001_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(3, -1);
            }
            if ((data & 0b0000000_0000000_0000000_0000000_0000000_0000000_0010000L) != 0) {
                return Globals.RC.getLocation().translate(-1, -3);
            }
            if ((data & 0b0000000_0000000_0000000_0000000_0000000_0000000_0000100L) != 0) {
                return Globals.RC.getLocation().translate(1, -3);
            }
            throw new RuntimeException("IF THIS THROWS I MADE A TYPO 10");
        }
        // Distance sq 13
        if ((data & 0b0100010_1000001_0000000_0000000_0000000_1000001_0100010L) != 0) {
            if ((data & 0b0100000_0000000_0000000_0000000_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(-2, 3);
            }
            if ((data & 0b0000010_0000000_0000000_0000000_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(2, 3);
            }
            if ((data & 0b0000000_1000000_0000000_0000000_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(-3, 2);
            }
            if ((data & 0b0000000_0000001_0000000_0000000_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(3, 2);
            }
            if ((data & 0b0000000_0000000_0000000_0000000_0000000_1000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(-3, -2);
            }
            if ((data & 0b0000000_0000000_0000000_0000000_0000000_0000001_0000000L) != 0) {
                return Globals.RC.getLocation().translate(3, -2);
            }
            if ((data & 0b0000000_0000000_0000000_0000000_0000000_0000000_0100000L) != 0) {
                return Globals.RC.getLocation().translate(-2, -3);
            }
            if ((data & 0b0000000_0000000_0000000_0000000_0000000_0000000_0000010L) != 0) {
                return Globals.RC.getLocation().translate(2, -3);
            }
            throw new RuntimeException("IF THIS THROWS I MADE A TYPO 13");
        }
        // Distance sq 18
        if ((data & 0b1000001_0000000_0000000_0000000_0000000_0000000_1000001L) != 0) {
            if ((data & 0b1000000_0000000_0000000_0000000_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(-3, 3);
            }
            if ((data & 0b0000001_0000000_0000000_0000000_0000000_0000000_0000000L) != 0) {
                return Globals.RC.getLocation().translate(3, 3);
            }
            if ((data & 0b0000000_0000000_0000000_0000000_0000000_0000000_1000000L) != 0) {
                return Globals.RC.getLocation().translate(-3, -3);
            }
            if ((data & 0b0000000_0000000_0000000_0000000_0000000_0000000_0000001L) != 0) {
                return Globals.RC.getLocation().translate(3, -3);
            }
            throw new RuntimeException("IF THIS THROWS I MADE A TYPO 18");
        }
        throw new RuntimeException("IF THIS THROWS I MADE A TYPO");
    }
}
