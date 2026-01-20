package fettuccine;

import battlecode.common.*;

public class SqueakComms {

    // Low 4 bits of every messae go to messae type
    //
    // These should be in order of increasing importance. Squeaks are cached until
    // the end of the turn, and the highest importance squeak that is tried will be
    // sent at that point.
    public static class ID {
        public static final int NONE = -1;
        public static final int EMPTY = 0;

        // 4 bits for Squeak ID
        // 4 x 7 bits for relative location
        public static final int MINE = 4;

        // 4 bits for Squeak ID
        // 7 bits for relative location
        // 13 bits for king ID
        // 8 bits to spare (chaining?)
        public static final int ENEMY_RAT_KING = 1;
        public static final int CAT = 2;

        // 4 bits for Squeak ID
        // 4 x 7 bits for relative location
        public static final int ENEMY_BABY = 3;
    }

    private static class Encode {
        // 7 bits
        static int relativeLoc(MapLocation origin, MapLocation loc) {
            return (loc.x - origin.x + 5) * 11 + (loc.y - origin.y + 5) + 1;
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
    }

    public static void readSqueaks() {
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
    }

    public static void handleSqueak(Message squeak) {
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
            default:
                new RuntimeException("Received unknown squeak type");
        }
    }

    private static int cachedSqueak = 0;
    private static int cachedSqueakID = ID.NONE;

    public static void sendSqueak() {
        if (cachedSqueakID != ID.NONE) {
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

}
