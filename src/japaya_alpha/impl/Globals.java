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

    public static MapLocation MAP_CENTER;

    public static java.util.Random RANDOM;

    public static BugNav BUG_NAV;

    public static int MAX_NUM_CHEESE_MINES;

    // Useful action-maintained objects

    public static double confidence = 0.5; // A double that represents how confident we are that our known gamestate
                                           // accurately reflects the complete gamestate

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

    private static FastSpatialStorage kingLocations;

    public static FastSpatialStorage getKingLocations() throws GameActionException {
        if (kingLocations == null) {
            kingLocations = Comms.getKingLocations();
        }
        return kingLocations;
    }

    public static void resetKingLocations() {
        // TODO: Maybe add a reset method to the FastSpatialStorage?
        kingLocations = null;
    }

    private static MapInfo[] nearbyInfos;

    public static void resetNearbyMapInfos() {
        nearbyInfos = null;
    }

    public static void updateMapInfo(MapLocation loc) throws GameActionException {
        for (int i = nearbyInfos.length; --i >= 0;) {
            if (nearbyInfos[i].getMapLocation().equals(loc)) {
                nearbyInfos[i] = Globals.RC.senseMapInfo(loc);
                break;
            }
        }
    }

    public static MapInfo[] getNearbyMapInfos() {
        if (nearbyInfos == null) {
            nearbyInfos = Globals.RC.senseNearbyMapInfos();
        }
        return nearbyInfos;
    }

    private static RobotInfo[] nearbyRobots;

    public static void resetNearbyRobots() {
        nearbyRobots = null;
    }

    public static RobotInfo[] getNearbyRobots() {
        if (nearbyRobots == null) {
            nearbyRobots = Globals.RC.senseNearbyRobots();
        }
        return nearbyRobots;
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

    /**
     * Tracking enemy rat kings is tricky
     * We want to know the closest enemy rat king, so we use a fast spatial storage
     * However, we also want to track their ids so we can have object permanence
     * Finally, we need a flag to tell us whether the current data is outdated (we
     * want to use old rat king data so we can't set it to null)
     */
    private static FastSpatialStorage enemyRatKings;
    private static FastLocIntMap enemyRatKingsIds = new FastLocIntMap(); // must be non-null for getNearbyEnemyRatKings
                                                                         // to work
    private static boolean enemyRatKingsOutdated;

    public static void resetEnemyRatKings() {
        enemyRatKingsOutdated = true;
    }

    public static FastSpatialStorage getNearbyEnemyRatKings() {
        if (enemyRatKingsOutdated) {
            RobotInfo[] robots = getNearbyRobots();
            // robotlen doesn't actually tell us the number of enemy rat kings there are
            FastSpatialStorage enemyRatKingTemp = new FastSpatialStorage(GameConstants.MAX_NUMBER_OF_RAT_KINGS);
            FastLocIntMap enemyRatKingIdsTemp = new FastLocIntMap();

            // add info from the rat kings in vision
            for (int i = robots.length; --i >= 0;) {
                RobotInfo robot = robots[i];
                if (robot.getType() == UnitType.RAT_KING && robot.getTeam() == Globals.RC.getTeam().opponent()) {
                    int id = robot.getID();
                    MapLocation loc = robot.getLocation();
                    /*
                    try {
                        Globals.RC.setIndicatorDot(loc, 0, 0, 255);
                    } catch (Exception e) {
                    }
                    */
                    // remove id from the old enemyRatKingsIds (we will use it to add the
                    // unknown/unsensed rat kings at the end)
                    enemyRatKingsIds.remove(loc);
                    // add id to new id map
                    enemyRatKingIdsTemp.add(loc.x, loc.y, id);
                    // add loc to fastspatialstorage
                    enemyRatKingTemp.add(loc);
                }
            }

            // add info from historical data
            MapLocation[] historicalEnemyKingRats = enemyRatKingsIds.getKeys();
            int[] historicalEnemyKingRatIds = enemyRatKingsIds.getInts();
            for (int i = historicalEnemyKingRatIds.length; --i >= 0;) {
                MapLocation loc = historicalEnemyKingRats[i];
                /*
                try {
                    Globals.RC.setIndicatorDot(loc, 0, 255, 0);
                } catch (Exception e) {
                }
                */
                enemyRatKingIdsTemp.add(loc.x, loc.y, historicalEnemyKingRatIds[i]);
                enemyRatKingTemp.add(loc);
            }

            enemyRatKings = enemyRatKingTemp;
            enemyRatKingsIds = enemyRatKingIdsTemp;

            enemyRatKingsOutdated = false;
        }
        return enemyRatKings;
    }

    public static void init(RobotController rc) throws GameActionException {
        RC = rc;

        MAP_CENTER = new MapLocation(RC.getMapWidth() >> 1, RC.getMapHeight() >> 1);

        RANDOM = new java.util.Random();
        RANDOM.setSeed(RC.getID());

        BUG_NAV = new BugNav();

        MAX_NUM_CHEESE_MINES = RC.getMapWidth() * RC.getMapHeight() / GameConstants.MIN_CHEESE_MINE_SPACING_SQUARED;
        cheeseMineLocations = new FastSpatialStorage(MAX_NUM_CHEESE_MINES);
        updateCheeseMineLocations();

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

    public static void initRatKing() throws GameActionException {
        Comms.registerKing();
    }

    // Baby rat only globals

    public static void initBabyRat() {

    }
}
