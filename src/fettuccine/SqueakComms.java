package fettuccine;

import battlecode.common.*;

public class SqueakComms {

    // Low 4 bits of every messae go to messae type
    public static class ID {
        public static final int EMPTY = 0;

        // 4 bits for Squeak ID
        // 7 bits for relative location
        // 13 bits for king ID
        // 8 bits to spare (chaining?)
        public static final int ENEMY_RAT_KING = 1;
        public static final int CAT = 2;
    }

    private static class Encode {
        // 7 bits
        static int relativeLoc(MapLocation origin, MapLocation loc) {
            return (loc.x - origin.x + 5) * 11 + (loc.y - origin.y + 5);
        }
    }

    private static class Decode {
        static MapLocation relativeLoc(MapLocation origin, int bytes) {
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
            default:
                new RuntimeException("Received unknown squeak type");
        }

    }

    public static boolean squeakEnemyRatKing(int id, MapLocation loc) {
        int locBits = Encode.relativeLoc(Globals.RC.getLocation(), loc);
        int message = ID.ENEMY_RAT_KING | (locBits << 4) | (id << 11);
        return Globals.RC.squeak(message);
    }

    public static boolean squeakCat(int id, MapLocation loc) {
        int locBits = Encode.relativeLoc(Globals.RC.getLocation(), loc);
        int message = ID.CAT | (locBits << 4) | (id << 11);
        return Globals.RC.squeak(message);
    }

}
