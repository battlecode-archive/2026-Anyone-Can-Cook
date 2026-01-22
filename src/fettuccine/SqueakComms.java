package fettuccine;

import battlecode.common.*;
import fettuccine.ArrayComms.POI;
import fettuccine.goals.BabyRat;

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
        public static final int POI_MESSAGE = 7;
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
        Message[] squeaks = Globals.RC.readSqueaks(Globals.RC.getRoundNum());

        for (int i = squeaks.length; --i >= 0;) {
            Message squeak = squeaks[i];
            Globals.runsBeforeUs.put(squeak.getSenderID());
            handleSqueak(squeak);
        }

        squeaks = Globals.RC.readSqueaks(Globals.RC.getRoundNum() - 1);

        for (int i = squeaks.length; --i >= 0;) {
            Message squeak = squeaks[i];
            // If we have it in runsBeforeUs, we already processed this message
            if (!Globals.runsBeforeUs.contains(squeak.getSenderID())) {
                handleSqueak(squeak);
            }
        }

        // If we end squeak reading and still have the current message set, we are the
        // messenger
        //
        // No one who runs after us responded with a squeak.
        if (Globals.currentMessage != null) {
            BabyRat.role = BabyRat.RatRole.MESSENGER;
        }
    }

    public static void handleSqueak(Message squeak) throws GameActionException {
        Globals.nearbyAllies.getNoReload().add(squeak.getSource());
        int bytes = squeak.getBytes();
        switch (bytes & 0xF) {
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
                    Globals.nearbyEnemies.getNoReload().add(loc);
                }
                if ((loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 11) & 0b1111111))) != null) {
                    Globals.nearbyEnemies.getNoReload().add(loc);
                }
                if ((loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 18) & 0b1111111))) != null) {
                    Globals.nearbyEnemies.getNoReload().add(loc);
                }
                if ((loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 25) & 0b1111111))) != null) {
                    Globals.nearbyEnemies.getNoReload().add(loc);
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
                    Globals.walls.getNoReload().set(loc);
                }
                if ((loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 11) & 0b1111111))) != null) {
                    Globals.walls.getNoReload().set(loc);
                }
                if ((loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 18) & 0b1111111))) != null) {
                    Globals.walls.getNoReload().set(loc);
                }
                if ((loc = Decode.relativeLoc(squeak.getSource(), ((bytes >> 25) & 0b1111111))) != null) {
                    Globals.walls.getNoReload().set(loc);
                }
                break;
            }
            case ID.MINE_ABSOLUTE: {
                Globals.mines.getNoReload().update(Decode.absoluteLoc(bytes >> 4));
                break;
            }
            case ID.POI_MESSAGE: {
                ArrayComms.POI poi = new ArrayComms.POI(bytes >> 16, Decode.absoluteLoc((bytes >> 4) & 0xFFF));
                if (Globals.RC.getType().isBabyRatType()) {
                    System.out.println("Received POI squeak from "+squeak.getSenderID());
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
                        squeakPOIMessage(poi);
                    } else {
                        // Someone else is handling the POI
                        //
                        // TODO: Do location checking maybe?
                        if (Globals.currentMessage != null && Globals.currentMessage.id == poi.id /*&& Globals.currentMessage.loc == poi.loc*/) {
                            Globals.currentMessage = null;
                        }
                    }
                } else {
                    // If we are a rat king, put the POI in the comms array
                    //
                    // TODO: Pick index more intelligently, for now just use 0
                    ArrayComms.writePOI(0, poi);
                }
                break;
            }
            default:
                new RuntimeException("Received unknown squeak type");
        }
    }

    private static int cachedSqueak = 0;
    private static int cachedSqueakID = ID.NONE;
    private static POI cachedPOI = null;

    public static void sendSqueak() {
        if (cachedSqueakID != ID.NONE) {
            Globals.RC.squeak(cachedSqueak);
        }

        if (cachedPOI !=null && Globals.currentMessage == null) {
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
        if (cachedSqueakID > ID.MINE) {
            return;
        }
        if (cachedSqueakID != ID.MINE) {
            cachedSqueak = ID.MINE;
            cachedSqueakID = ID.MINE;
        }
        int locBits = Encode.relativeLoc(Globals.RC.getLocation(), loc);
        if ((cachedSqueak & (0b1111111 << 4)) == 0) {
            locBits <<= 4;
        } else if ((cachedSqueak & (0b1111111 << 11)) == 0) {
            locBits <<= 11;
        } else if ((cachedSqueak & (0b1111111 << 18)) == 0) {
            locBits <<= 18;
        } else if ((cachedSqueak & (0b1111111 << 25)) == 0) {
            locBits <<= 25;
        } else {
            return;
        }

        cachedSqueak |= locBits;
    }

    public static void squeakWall(MapLocation loc) {
        if (cachedSqueakID > ID.WALL) {
            return;
        }
        if (cachedSqueakID != ID.WALL) {
            cachedSqueak = ID.WALL;
            cachedSqueakID = ID.WALL;
        }
        int locBits = Encode.relativeLoc(Globals.RC.getLocation(), loc);
        if ((cachedSqueak & (0b1111111 << 4)) == 0) {
            locBits <<= 4;
        } else if ((cachedSqueak & (0b1111111 << 11)) == 0) {
            locBits <<= 11;
        } else if ((cachedSqueak & (0b1111111 << 18)) == 0) {
            locBits <<= 18;
        } else if ((cachedSqueak & (0b1111111 << 25)) == 0) {
            locBits <<= 25;
        } else {
            return;
        }

        cachedSqueak |= locBits;
    }

    public static void squeakEnemyRatKing(int id, MapLocation loc) {
        if (cachedSqueakID >= ID.ENEMY_RAT_KING) {
            return;
        }
        cachedSqueakID = ID.ENEMY_RAT_KING;
        int locBits = Encode.relativeLoc(Globals.RC.getLocation(), loc);
        cachedSqueak = ID.ENEMY_RAT_KING | (locBits << 4) | (id << 11);
    }

    public static void squeakCat(int id, MapLocation loc) {
        if (cachedSqueakID >= ID.CAT) {
            return;
        }
        cachedSqueakID = ID.CAT;
        int locBits = Encode.relativeLoc(Globals.RC.getLocation(), loc);
        cachedSqueak = ID.CAT | (locBits << 4) | (id << 11);
    }

    public static void squeakEnemy(MapLocation loc) {
        if (cachedSqueakID > ID.ENEMY_BABY) {
            return;
        }
        if (cachedSqueakID != ID.ENEMY_BABY) {
            cachedSqueak = ID.ENEMY_BABY;
            cachedSqueakID = ID.ENEMY_BABY;
        }
        int locBits = Encode.relativeLoc(Globals.RC.getLocation(), loc);
        if ((cachedSqueak & (0b1111111 << 4)) == 0) {
            locBits <<= 4;
        } else if ((cachedSqueak & (0b1111111 << 11)) == 0) {
            locBits <<= 11;
        } else if ((cachedSqueak & (0b1111111 << 18)) == 0) {
            locBits <<= 18;
        } else if ((cachedSqueak & (0b1111111 << 25)) == 0) {
            locBits <<= 25;
        } else {
            return;
        }

        cachedSqueak |= locBits;
    }

    public static void squeakMineAbsolute(MapLocation loc) {
        if (cachedSqueakID >= ID.MINE_ABSOLUTE) {
            return;
        }
        cachedSqueakID = ID.MINE_ABSOLUTE;
        int locBits = Encode.absoluteLoc(loc);
        cachedSqueak = ID.MINE_ABSOLUTE | (locBits << 4);
    }

    public static void squeakPOIMessage(ArrayComms.POI poi) {
        if (cachedSqueakID >= ID.POI_MESSAGE) {
            return;
        }
        cachedSqueakID = ID.POI_MESSAGE;
        int locBits = Encode.absoluteLoc(poi.loc);
        cachedSqueak = ID.POI_MESSAGE | (locBits << 4) | (poi.id << 16);

        cachedPOI = poi;
    }
}
