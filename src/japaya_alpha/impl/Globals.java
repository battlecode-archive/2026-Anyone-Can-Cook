package japaya_alpha.impl;

import battlecode.common.*;

import japaya_alpha.impl.actions.*;
import japaya_alpha.util.*;

// This class must be initialized with all members before anything else is run. 
// All members should be up to date at all times, or exceptions should be noted
public final class Globals {

    // Useful global constant objects
    public static final Disintegrate disintegrate = new Disintegrate();
    public static final EndTurn endTurn = new EndTurn();
    public static final StringBuilder debugStringBuilder = new StringBuilder();

    public static RobotController RC;
    public static int ID;

    public static java.util.Random RANDOM;

    public static int MAP_WIDTH;
    public static int MAP_HEIGHT;
    public static int MAP_AREA;

    public static int MAX_CHEESE_MINES;

    public static BugNav BUG_NAV;

    // Useful action-maintained objects

    public static double confidence = 0.5; // A double that represents how confident we are that our known gamestate
                                           // accurately reflects the complete gamestate

    public static MapLocation location;

    public static int totalKings; // NOTE: Includes dead kings

    public static int deadKings; // This may be an underestimate if not noticed yet

    public static FastSpatialStorage cheeseMineLocations;

    public static void updateCheeseMineLocations() {
        MapInfo[] infos = getNearbyMapInfos();
        for (int i = infos.length; --i >= 0;) {
            MapInfo info = infos[i];
            if (info.hasCheeseMine()) {
                Globals.cheeseMineLocations.add(info.getMapLocation());
            }
        }
    }

    // Lazy-loaded objects

    private static MapInfo[] nearbyInfos;

    public static void resetNearbyMapInfos() {
        nearbyInfos = null;
    }

    public static MapInfo[] getNearbyMapInfos() {
        if (nearbyInfos == null) {
            nearbyInfos = Globals.RC.senseNearbyMapInfos();
        }
        return nearbyInfos;
    }

    private static FastSpatialStorage nearbyCheese;

    public static FastSpatialStorage getNearbyCheese() {
        if (nearbyCheese == null) {
            MapInfo[] infos = getNearbyMapInfos();
            int infoLen = infos.length;
            nearbyCheese = new FastSpatialStorage(infoLen);
            for (int i = infoLen; --i >= 0;) {
                MapInfo info = infos[i];
                if (info.getCheeseAmount() > 0) {
                    Globals.nearbyCheese.add(info.getMapLocation());
                }
            }
        }
        return nearbyCheese;
    }

    public static void resetNearbyCheese() {
        nearbyCheese = null;
    }

    private static FastSpatialStorage kingLocations; // Lazy loaded on request

    public static void resetKingLocations() {
        kingLocations = null;
    }

    public static FastSpatialStorage getKingLocations() throws GameActionException {
        if (kingLocations == null) {
            kingLocations = Comms.getKings();
        }
        return kingLocations;
    }

    public static void init(RobotController rc) throws GameActionException {
        RC = rc;
        ID = RC.getID();

        RANDOM = new java.util.Random();
        RANDOM.setSeed(ID);

        MAP_WIDTH = RC.getMapWidth();
        MAP_HEIGHT = RC.getMapHeight();
        MAP_AREA = MAP_WIDTH * MAP_HEIGHT;

        MAX_CHEESE_MINES = MAP_AREA / GameConstants.MIN_CHEESE_MINE_SPACING_SQUARED;

        BUG_NAV = new BugNav();

        location = RC.getLocation();

        totalKings = Comms.getTotalNumKings();
        deadKings = Comms.getNumDeadKings();

        cheeseMineLocations = new FastSpatialStorage(MAX_CHEESE_MINES);

        switch (RC.getType()) {
            case RAT_KING:
                initRatKing();
            case BABY_RAT:
                initBabyRat();
            default:
                // We shouldn't be a cat?
        }
    }

    // Rat king only globals

    public static int RAT_KING_INDEX;

    public static void initRatKing() throws GameActionException {
        RAT_KING_INDEX = Comms.getKingIndex();

        Comms.addNewKing();
    }

    // Baby rat only globals

    public static void initBabyRat() {

    }
}
