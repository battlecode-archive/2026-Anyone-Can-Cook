package gorgonzola;

import battlecode.common.*;
import gorgonzola.data.NearbyRobotInfo;
import gorgonzola.goals.BabyRat;

public class SqueakComms {

    // Low 4 bits of every messae go to messae type
    //
    // These should be in order of increasing importance. Squeaks are cached until
    // the end of the turn, and the highest importance squeak that is tried will be
    // sent at that point.
    public static class ID {
        public static final int NONE = -1;
        public static final int EMPTY = 0;

        // Information about wall locations
        //
        // 4 bits for Squeak ID
        // 4 x 7 bits for relative location
        public static final int WALL = 1;

        // Information about cheese mines
        //
        // 4 bits for Squeak ID
        // 4 x 7 bits for relative location
        public static final int MINE = 2;

        // Information about enemy rat kings / cats
        //
        // 4 bits for Squeak ID
        // 7 bits for relative location
        // 13 bits for king ID
        // 8 bits to spare (chaining?) I forget what chaining was supposed to mean lol
        public static final int ENEMY_RAT_KING = 3;
        public static final int CAT = 4;

        // Information about an enemy baby rat
        //
        // 4 bits for Squeak ID
        // 4 x 7 bits for relative location
        public static final int ENEMY_BABY = 5;

        // The absolute location of a mine, used when babies report back to kings
        //
        // 4 bits for Squeak ID
        // 12 bits for absolute location
        // 1 bit for if they got cheese from the mine
        // 15 bits to spare
        public static final int MINE_ABSOLUTE = 6;

        // Squeaks that we are trying to become a king
        //
        // 4 bits for squeak ID
        // 28 bits to spare
        public static final int BECOME_KING = 7;

        // Reports the mine target a baby rat is going to
        //
        // 4 biits for squeak ID
        // 12 bits for absolute location
        // 15 bits to spare
        public static final int MINE_ASSIGNMENT = 8;
    }

    private static class Encode {
        // 7 bits
        static int relativeLoc(MapLocation origin, MapLocation loc) {
            return (loc.x - origin.x + 5) * 11 + (loc.y - origin.y + 5) + 1;
        }

        // 12 bits
        static int absoluteLoc(MapLocation loc) {
            return ((loc.x << 6) | loc.y) + 1;
        }
    }

    private static class Decode {
        static MapLocation relativeLoc(MapLocation origin, int bytes) {
            if (bytes == 0) {
                return null;
            }
            --bytes;
            return new MapLocation(bytes / 11, bytes % 11).translate(origin.x - 5, origin.y - 5);
        }

        static MapLocation absoluteLoc(int bytes) {
            if (bytes == 0) {
                return null;
            }
            --bytes;
            return new MapLocation(bytes >> 6, bytes & 0b111111);
        }
    }

    public static void readSqueaks() throws GameActionException {
        readSqueaksInternal(false);
    }

    public static void readSqueaksInit() throws GameActionException {
        readSqueaksInternal(true);
    }

    private static final int MAX_SQUEAKS_TO_READ = 10;

    private static void readSqueaksInternal(boolean init) throws GameActionException {
        Message[] squeaks = Globals.RC.readSqueaks(Globals.RC.getRoundNum());

        for (int i = Math.min(squeaks.length, MAX_SQUEAKS_TO_READ); --i >= 0;) {
            Message squeak = squeaks[i];
            Globals.runsBeforeUs.put(squeak.getSenderID());
            handleSqueak(squeak, init);
        }

        squeaks = Globals.RC.readSqueaks(Globals.RC.getRoundNum() - 1);

        for (int i = Math.min(squeaks.length, MAX_SQUEAKS_TO_READ); --i >= 0;) {
            Message squeak = squeaks[i];
            // If we have it in runsBeforeUs, we already processed this message
            if (!Globals.runsBeforeUs.contains(squeak.getSenderID())) {
                handleSqueak(squeak, init);
            }
        }
    }

    public static void handleSqueak(Message squeak, boolean init) throws GameActionException {
        Globals.nearbyAllies.getNoReload().addRobot(squeak.getSource());
        int bytes = squeak.getBytes();
        int msgID = bytes & 0xF;
        switch (msgID) {
            case ID.EMPTY:
                break;
            case ID.ENEMY_RAT_KING: {
                MapLocation loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 4) & 0b1111111));
                int id = (bytes >> 11) & 0b1111111111111;
                Globals.enemyRatKings.getNoReload().update(id, loc);
                break;
            }
            case ID.CAT: {
                MapLocation loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 4) & 0b1111111));
                int id = (bytes >> 11) & 0b1111111111111;
                Globals.cats.getNoReload().update(id, loc);
                break;
            }
            case ID.ENEMY_BABY: {
                MapLocation loc;
                if ((loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 4) & 0b1111111))) != null) {
                    Globals.nearbyEnemies.getNoReload().addRobot(loc);
                    Globals.nearbyEnemies.getNoReload().addRobotHeard(loc);
                }
                if ((loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 11) & 0b1111111))) != null) {
                    Globals.nearbyEnemies.getNoReload().addRobot(loc);
                    Globals.nearbyEnemies.getNoReload().addRobotHeard(loc);
                }
                if ((loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 18) & 0b1111111))) != null) {
                    Globals.nearbyEnemies.getNoReload().addRobot(loc);
                    Globals.nearbyEnemies.getNoReload().addRobotHeard(loc);
                }
                if ((loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 25) & 0b1111111))) != null) {
                    Globals.nearbyEnemies.getNoReload().addRobot(loc);
                    Globals.nearbyEnemies.getNoReload().addRobotHeard(loc);
                }
                break;
            }
            case ID.MINE: {
                MapLocation loc;
                if ((loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 4) & 0b1111111))) != null) {
                    Globals.mines.getNoReload().update(loc, false);
                }
                if ((loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 11) & 0b1111111))) != null) {
                    Globals.mines.getNoReload().update(loc, false);
                }
                if ((loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 18) & 0b1111111))) != null) {
                    Globals.mines.getNoReload().update(loc, false);
                }
                if ((loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 25) & 0b1111111))) != null) {
                    Globals.mines.getNoReload().update(loc, false);
                }
                break;
            }
            case ID.WALL: {
                MapLocation loc;
                if ((loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 4) & 0b1111111))) != null) {
                    NearbyRobotInfo.addWall(loc);
                }
                if ((loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 11) & 0b1111111))) != null) {
                    NearbyRobotInfo.addWall(loc);
                }
                if ((loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 18) & 0b1111111))) != null) {
                    NearbyRobotInfo.addWall(loc);
                }
                if ((loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 25) & 0b1111111))) != null) {
                    NearbyRobotInfo.addWall(loc);
                }
                break;
            }
            case ID.MINE_ABSOLUTE: {
                Globals.mines.getNoReload().update(Decode.absoluteLoc((bytes >> 4) & 0xFFF), (bytes >> 16) != 0);
                break;
            }
            case ID.MINE_ASSIGNMENT: {
                MapLocation loc = Decode.absoluteLoc((bytes >> 4));
                // If someone squeaks about the same mine in the same round before us, find
                // another one
                if (squeak.getRound() == Globals.RC.getRoundNum() && BabyRat.cheeseMineAssignment != null
                        && loc.isWithinDistanceSquared(BabyRat.cheeseMineAssignment, 2)) {
                    if (idWithSameAssignment != -1 && idWithSameAssignment != squeak.getSenderID()) {
                        idWithSameAssignment = -1;
                        Globals.mines.get().markClaimed(BabyRat.cheeseMineAssignment);
                        BabyRat.lastMineAssignment = BabyRat.cheeseMineAssignment;
                        BabyRat.cheeseMineAssignment = null;
                    } else {
                        idWithSameAssignment = squeak.getSenderID();
                    }
                }
                break;
            }
            case ID.BECOME_KING: {
                BabyRat.nearbyWantToBeKing = squeak.getSource();
                break;
            }
            default:
                new RuntimeException("Received unknown squeak type");
        }
    }

    private static int idWithSameAssignment = -1;

    private static int cachedSqueak = 0;
    private static int cachedSqueakID = ID.NONE;

    // Relative location offsets can become out of date if we move, so we instead
    // cache them and set the bits later
    private static MapLocation squeakLoc1 = null;
    private static MapLocation squeakLoc2 = null;
    private static MapLocation squeakLoc3 = null;
    private static MapLocation squeakLoc4 = null;
    private static int relativeLocs = 0;

    public static void sendSqueak() {
        if (Globals.RC.getType().isRatKingType()) {
            return;
        }
        if (cachedSqueakID != ID.NONE) {
            MapLocation myLoc = Globals.RC.getLocation();
            // We need to calculate relative positions from where we are now, in case we
            // moved before squeaking
            switch (cachedSqueakID) {
                case ID.MINE:
                case ID.WALL:
                case ID.ENEMY_BABY:
                    switch (relativeLocs) {
                        case 4:
                            cachedSqueak |= (Encode.relativeLoc(myLoc, squeakLoc4) << 25);
                        case 3:
                            cachedSqueak |= (Encode.relativeLoc(myLoc, squeakLoc3) << 18);
                        case 2:
                            cachedSqueak |= (Encode.relativeLoc(myLoc, squeakLoc2) << 11);
                        case 1:
                            cachedSqueak |= (Encode.relativeLoc(myLoc, squeakLoc1) << 4);
                            break;
                        default:
                            throw new RuntimeException("This should be unreachable");
                    }
                    break;
                case ID.ENEMY_RAT_KING:
                case ID.CAT:
                    cachedSqueak |= (Encode.relativeLoc(myLoc, squeakLoc1) << 4);
                    break;
                default:
                    break; // No need to do relative loc encoding for these messages
            }

            Globals.RC.squeak(cachedSqueak);
        }

        cachedSqueak = 0;
        cachedSqueakID = ID.NONE;
    }

    public static void squeak() {
        if (cachedSqueakID >= ID.EMPTY) {
            return;
        }
        cachedSqueak = ID.EMPTY;
        cachedSqueakID = ID.EMPTY;
    }

    public static void squeakMine(MapLocation loc) {
        if (!Globals.RC.onTheMap(loc)) {
            throw new RuntimeException("Squeaking mine " + loc + " not on the map");
        }
        if (cachedSqueakID > ID.MINE) {
            return;
        }
        if (cachedSqueakID != ID.MINE) {
            cachedSqueak = ID.MINE;
            cachedSqueakID = ID.MINE;
            relativeLocs = 0;
        }
        switch (relativeLocs) {
            case 3:
                squeakLoc4 = loc;
                break;
            case 2:
                squeakLoc3 = loc;
                break;
            case 1:
                squeakLoc2 = loc;
                break;
            case 0:
                squeakLoc1 = loc;
                break;
            default:
                return;
        }
        relativeLocs++;
    }

    public static void squeakWall(MapLocation loc) {
        if (cachedSqueakID > ID.WALL) {
            return;
        }
        if (cachedSqueakID != ID.WALL) {
            cachedSqueak = ID.WALL;
            cachedSqueakID = ID.WALL;
            relativeLocs = 0;
        }
        switch (relativeLocs) {
            case 3:
                squeakLoc4 = loc;
                break;
            case 2:
                squeakLoc3 = loc;
                break;
            case 1:
                squeakLoc2 = loc;
                break;
            case 0:
                squeakLoc1 = loc;
                break;
            default:
                return;
        }
        relativeLocs++;
    }

    public static void squeakEnemyRatKing(int id, MapLocation loc) {
        if (cachedSqueakID >= ID.ENEMY_RAT_KING) {
            return;
        }
        cachedSqueakID = ID.ENEMY_RAT_KING;
        squeakLoc1 = loc;
        cachedSqueak = ID.ENEMY_RAT_KING | (id << 11);
    }

    public static void squeakCat(int id, MapLocation loc) {
        if (cachedSqueakID >= ID.CAT) {
            return;
        }
        cachedSqueakID = ID.CAT;
        squeakLoc1 = loc;
        cachedSqueak = ID.CAT | (id << 11);
    }

    public static void squeakEnemy(MapLocation loc) {
        if (cachedSqueakID > ID.ENEMY_BABY) {
            return;
        }
        if (cachedSqueakID != ID.ENEMY_BABY) {
            cachedSqueak = ID.ENEMY_BABY;
            cachedSqueakID = ID.ENEMY_BABY;
            relativeLocs = 0;
        }
        switch (relativeLocs) {
            case 3:
                squeakLoc4 = loc;
                break;
            case 2:
                squeakLoc3 = loc;
                break;
            case 1:
                squeakLoc2 = loc;
                break;
            case 0:
                squeakLoc1 = loc;
                break;
            default:
                return;
        }
        relativeLocs++;
    }

    public static void squeakMineAbsolute(MapLocation loc) {
        if (cachedSqueakID >= ID.MINE_ABSOLUTE) {
            return;
        }
        cachedSqueakID = ID.MINE_ABSOLUTE;
        int locBits = Encode.absoluteLoc(loc);
        cachedSqueak = ID.MINE_ABSOLUTE | (locBits << 4);
    }

    public static void squeakCheeseTransfer(MapLocation loc) {
        if (cachedSqueakID > ID.MINE_ABSOLUTE) {
            return;
        }
        cachedSqueakID = ID.MINE_ABSOLUTE;
        int locBits = Encode.absoluteLoc(loc);
        cachedSqueak = ID.MINE_ABSOLUTE | (locBits << 4) | (1 << 16);
    }

    public static void squeakMineAssignment(MapLocation loc) {
        if (cachedSqueakID > ID.MINE_ASSIGNMENT) {
            return;
        }
        cachedSqueakID = ID.MINE_ASSIGNMENT;
        int locBits = Encode.absoluteLoc(loc);
        cachedSqueak = ID.MINE_ASSIGNMENT | (locBits << 4);
    }

    public static void squeakWantToBeKing() {
        if (cachedSqueakID >= ID.BECOME_KING) {
            return;
        }
        cachedSqueakID = ID.BECOME_KING;
        cachedSqueak = ID.BECOME_KING;

    }
}
