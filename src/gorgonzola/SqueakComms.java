package gorgonzola;

import battlecode.common.*;
import gorgonzola.ArrayComms.POI;
import gorgonzola.data.NearbyRobotInfo;
import gorgonzola.goals.BabyRat;
import gorgonzola.goals.BabyRat.RatRole;
import gorgonzola.goals.RatKing;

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
        // 16 bits to spare
        public static final int MINE_ABSOLUTE = 6;

        // A squeak that we want to send a POI message back to a king
        //
        // 4 bits for Squeak ID
        // 12 bits for POI absolute location
        // 4 bits for POI type
        // 12 bits to spare
        public static final int NEW_POI_MESSAGE = 7;

        // A squeak that we decided to focus on a new POI
        //
        // 4 bits for Squeak ID
        // 12 bits for POI absolute location
        // 4 bits for POI type
        // 12 bits to spare
        public static final int FOCUS_POI_MESSAGE = 8;

        // A squeak indicating we returned from our assigned mine with cheese
        //
        // 4 bits for Squeak ID
        // 12 bits for mine absolute location
        // 16 bits to spare
        public static final int RETURN_CHEESE = 9;

        // Assigns a POI to the robot we spawned this turn
        //
        // 4 bits for Squeak ID
        // 12 bits for POI absolute location
        // 4 bits for POI type
        // 12 bits to spare
        public static final int POI_ASSIGNMENT = 15;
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

        // If we end squeak reading and still have the current message set, we are the
        // messenger
        //
        // No one who runs after us responded with a squeak.
        if (Globals.currentMessage != null) {
            BabyRat.preMessagePOI = BabyRat.targetPOI;
            BabyRat.preMessageRole = BabyRat.role;
            BabyRat.role = BabyRat.RatRole.MESSENGER;
            cachedPOI = null;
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
                }
                if ((loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 11) & 0b1111111))) != null) {
                    Globals.nearbyEnemies.getNoReload().addRobot(loc);
                }
                if ((loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 18) & 0b1111111))) != null) {
                    Globals.nearbyEnemies.getNoReload().addRobot(loc);
                }
                if ((loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 25) & 0b1111111))) != null) {
                    Globals.nearbyEnemies.getNoReload().addRobot(loc);
                }
                break;
            }
            case ID.MINE: {
                MapLocation loc;
                if ((loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 4) & 0b1111111))) != null) {
                    Globals.mines.getNoReload().update(loc);
                }
                if ((loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 11) & 0b1111111))) != null) {
                    Globals.mines.getNoReload().update(loc);
                }
                if ((loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 18) & 0b1111111))) != null) {
                    Globals.mines.getNoReload().update(loc);
                }
                if ((loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 25) & 0b1111111))) != null) {
                    Globals.mines.getNoReload().update(loc);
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
                Globals.mines.getNoReload().update(Decode.absoluteLoc(bytes >> 4));
                break;
            }
            case ID.FOCUS_POI_MESSAGE: // Intentional fallthrough
            case ID.NEW_POI_MESSAGE: {
                ArrayComms.POI poi = new ArrayComms.POI(bytes >> 16, Decode.absoluteLoc((bytes >> 4) & 0xFFF));
                if (Globals.RC.getType().isBabyRatType()) {
                    // Someone decided to send a message to the king. If we hear this squeak
                    // in the current round, we were created after the squeaker, and we should
                    // transfer the message for them.
                    //
                    // If we hear this squeak from a previous round, it means someone who
                    // spawned after us is taking care of the message, and we don't need to
                    // be responsible for it.
                    //
                    // This means that if we don't hear anyone forward our squeak, we are
                    // responsible for delivering the message.
                    if (Globals.RC.getRoundNum() == squeak.getRound()) {
                        // Globals.currentMessage = poi;
                        // We should try to hand-off the squeak to someone else
                        if (msgID == ID.NEW_POI_MESSAGE) {
                            squeakNewPOIMessage(poi);
                        } else {
                            squeakFocusPOIMessage(poi);
                        }
                        cachedPOI = poi;
                    } else {
                        // Someone else is handling the POI
                        //
                        // TODO: Do location checking maybe?
                        if (Globals.currentMessage != null && Globals.currentMessage.id == poi.id) {
                            Globals.currentMessage = null;
                        }
                    }
                }
                // If we are a rat king (or a baby rat), put the POI in our memory
                Globals.pointsOfInterest.get().put(poi);
                if (poi.id == POI.ID.CHEESE_MINE) {
                    Globals.mines.getNoReload().update(poi.loc);
                    if (Globals.RC.getType().isRatKingType()) {
                        ArrayComms.writeCheeseMine(poi.loc);
                    }
                }
                if (msgID == ID.FOCUS_POI_MESSAGE && Globals.RC.getType().isRatKingType()) {
                    RatKing.focusPOI = poi;
                }
                break;
            }
            case ID.POI_ASSIGNMENT: {
                if (!init) {
                    break;
                }
                // TODO: be smarter about this?
                POI poi = new ArrayComms.POI(bytes >> 16, Decode.absoluteLoc((bytes >> 4) & 0xFFF));
                System.out.println("Received poi: " + poi.id + poi.loc);
                switch (poi.id) {
                    case POI.ID.CHEESE_MINE:
                        BabyRat.role = RatRole.CHEESE;
                        BabyRat.targetPOI = poi;
                        break;
                    case POI.ID.ALLY_KING:
                        BabyRat.role = RatRole.EXPLORE_CHEESE;
                        break;
                    default:
                        // TODO: Handle other cases?
                        break;
                }
                break;
            }
            case ID.RETURN_CHEESE: {
                MapLocation loc = Decode.absoluteLoc(bytes >> 4);
                Globals.mines.getNoReload().update(loc);
                if (Globals.RC.getType().isRatKingType()) {
                    ArrayComms.mineReturner(loc);
                }
            }
            default:
                new RuntimeException("Received unknown squeak type");
        }
    }

    private static int cachedSqueak = 0;
    private static int cachedSqueakID = ID.NONE;
    private static POI cachedPOI = null;

    // Relative location offsets can become out of date if we move, so we instead
    // cache them and set the bits later
    private static MapLocation squeakLoc1 = null;
    private static MapLocation squeakLoc2 = null;
    private static MapLocation squeakLoc3 = null;
    private static MapLocation squeakLoc4 = null;
    private static int relativeLocs = 0;

    public static void sendSqueak() {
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

        if (cachedPOI != null && Globals.currentMessage == null) {
            Globals.currentMessage = cachedPOI;
        }
        cachedSqueak = 0;
        cachedSqueakID = ID.NONE;
        cachedPOI = null;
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

    public static void squeakNewPOIMessage(ArrayComms.POI poi) {
        if (cachedSqueakID >= ID.NEW_POI_MESSAGE) {
            return;
        }
        cachedSqueakID = ID.NEW_POI_MESSAGE;
        int locBits = Encode.absoluteLoc(poi.loc);
        cachedSqueak = ID.NEW_POI_MESSAGE | (locBits << 4) | (poi.id << 16);
    }

    public static void squeakFocusPOIMessage(ArrayComms.POI poi) {
        if (cachedSqueakID >= ID.FOCUS_POI_MESSAGE) {
            return;
        }
        cachedSqueakID = ID.FOCUS_POI_MESSAGE;
        int locBits = Encode.absoluteLoc(poi.loc);
        cachedSqueak = ID.FOCUS_POI_MESSAGE | (locBits << 4) | (poi.id << 16);
    }

    public static void squeakAssignPOI(ArrayComms.POI poi) {
        if (!Globals.RC.onTheMap(poi.loc)) {
            throw new RuntimeException("Squeaking poi " + poi.loc + " not on the map");
        }
        if (cachedSqueakID >= ID.POI_ASSIGNMENT) {
            return;
        }
        cachedSqueakID = ID.POI_ASSIGNMENT;
        int locBits = Encode.absoluteLoc(poi.loc);
        cachedSqueak = ID.POI_ASSIGNMENT | (locBits << 4) | (poi.id << 16);
    }

    public static void squeakReturnCheese(MapLocation mineLoc) {
        if (cachedSqueakID >= ID.RETURN_CHEESE) {
            return;
        }
        cachedSqueakID = ID.RETURN_CHEESE;
        int locBits = Encode.absoluteLoc(mineLoc);
        cachedSqueak = ID.RETURN_CHEESE | (locBits << 4);
    }
}
