package bolognese.impl;

import battlecode.common.*;

import bolognese.control.actions.*;
import bolognese.util.*;

// This class must be initialized with all members before anything else is run. 
// All members should be up to date at all times, or exceptions should be noted
public final class Globals {

    // Useful global constant objects
    public static final Disintegrate disintegrate = new Disintegrate();
    public static final EndTurn endTurn = new EndTurn();
    public static final Resign resign = new Resign();

    public static RobotController RC;

    public static FastMath FASTMATH;

    public static BugNav BUGNAV;

    public static MapLocation MAP_CENTER;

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
        for (int i = getNearbyMapInfos().length; --i >= 0;) {
            if (nearbyInfos[i].getMapLocation().equals(loc)) {
                nearbyInfos[i] = Globals.RC.senseMapInfo(loc);
                return;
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

    public static void updateRobotInfo(int ID) throws GameActionException {
        for (int i = getNearbyRobots().length; --i >= 0;) {
            if (nearbyRobots[i] != null && nearbyRobots[i].getID() == ID) {
                nearbyRobots[i] = Globals.RC.senseRobot(ID);
                return;
            }
        }
    }

    public static void updateRobotInfo(MapLocation loc) throws GameActionException {
        for (int i = getNearbyRobots().length; --i >= 0;) {
            if (nearbyRobots[i] != null && nearbyRobots[i].getLocation().equals(loc)) {
                nearbyRobots[i] = Globals.RC.senseRobotAtLocation(loc);
                return;
            }
        }
    }

    /**
     * NOTE: THIS MAY RETURN NULLS IN THE MIDDLE OF THE ARRAY IF WE KILL A ROBOT
     */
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

    private static FastSpatialStorage enemyRatKings = new FastSpatialStorage(GameConstants.MAX_NUMBER_OF_RAT_KINGS);
    private static FastIntLocMap enemyRatKingLocs = new FastIntLocMap();
    private static FastIntIntMap enemyRatKingUpdates = new FastIntIntMap();
    private static FastIntIntMap enemyRatKingHp = new FastIntIntMap();

    private static void updateEnemyRatKingsAndCats() {
        if (enemyRatKings.isEmpty()) {
            RobotInfo[] nearbyRobots = getNearbyRobots();
            for (int i = nearbyRobots.length; --i >= 0;) {
                RobotInfo info = nearbyRobots[i];
                if (info == null) {
                    continue;
                }

                int id = info.getID() & 0b111111;
                MapLocation loc = info.getLocation();
                if (info.getType().equals(UnitType.CAT)) {
                    catHp.put(id, info.getHealth());
                    catUpdates.put(id, RC.getRoundNum());
                    catLocs.put(id, loc);
                } else if (info.getType().equals(UnitType.RAT_KING)
                        && RC.getTeam().opponent().equals(info.getTeam())) {
                    // Store enemy kings only using the end of their ID.
                    // TODO: Maybe reconsider this, it is because of stacking squeaks
                    enemyRatKingHp.put(id, info.getHealth());
                    enemyRatKingUpdates.put(id, RC.getRoundNum());
                    enemyRatKingLocs.put(id, loc);
                }
            }
            for (FastIntLocMap.Iterator itr = enemyRatKingLocs.getIterator(); itr.isValid(); itr.increment()) {
                enemyRatKings.add(itr.getValue());
            }
            for (FastIntLocMap.Iterator itr = catLocs.getIterator(); itr.isValid(); itr.increment()) {
                cats.add(itr.getValue());
            }

        }
    }

    public static void resetEnemyRatKings() {
        enemyRatKings.clear();
    }

    public static FastSpatialStorage getEnemyRatKings() {
        updateEnemyRatKingsAndCats();
        return enemyRatKings;
    }

    public static int getEnemyKingHp(int id) {
        updateEnemyRatKingsAndCats();
        return enemyRatKingHp.get(id & 0b111111);
    }

    public static int getEnemyKingLastUpdate(int id) {
        updateEnemyRatKingsAndCats();
        return enemyRatKingUpdates.get(id & 0b111111);
    }

    // NOTE: This ID is the low bits of the ID
    public static int getEnemyKingID(MapLocation loc) {
        updateEnemyRatKingsAndCats();
        return enemyRatKingLocs.getInverse(loc);
    }

    public static void addEnemyKingFromSqueak(int id, MapLocation loc, int squeakRound) {
        // This is called at the beginning of the turn before we get the enemyRatKings
        enemyRatKingLocs.put(id, loc);
        enemyRatKingUpdates.put(id, squeakRound);
    }

    // NOTE: No official max number of cats
    private static FastSpatialStorage cats = new FastSpatialStorage(100);
    private static FastIntLocMap catLocs = new FastIntLocMap();
    private static FastIntIntMap catUpdates = new FastIntIntMap();
    private static FastIntIntMap catHp = new FastIntIntMap();

    public static void resetCats() {
        cats.clear();
    }

    public static FastSpatialStorage getCats() {
        updateEnemyRatKingsAndCats();
        return cats;
    }

    public static boolean canSeeMe(RobotInfo robot) {
        MapLocation myLoc = RC.getLocation();
        MapLocation location = robot.getLocation();
        int distanceSquared = robot.getType().getVisionRadiusSquared();
        Direction facingDir = robot.getDirection();
        double theta = robot.getType().getVisionAngle();
        boolean useBottomLeft = robot.getType().isCatType();
        // prevent division by 0 error
        if (myLoc.equals(location)) {
            return true;
        }

        double adjustment = 1e-3;

        boolean isValidDistance = useBottomLeft ? myLoc.bottomLeftDistanceSquaredTo(location) <= distanceSquared
                : myLoc.distanceSquaredTo(location) <= distanceSquared;

        // calculate angle (degrees) between facingDir and direction to location
        double dx = location.x - (useBottomLeft ? (myLoc.x + 0.5) : myLoc.x);
        double dy = location.y - (useBottomLeft ? (myLoc.y + 0.5) : myLoc.y);

        boolean isValidAngle;
        if (facingDir == Direction.CENTER) { //
            isValidAngle = true;
        } else {
            double cosSim = (facingDir.dx * dx + facingDir.dy * dy)
                    / (Math.sqrt((dx * dx + dy * dy) * (facingDir.dx * facingDir.dx + facingDir.dy * facingDir.dy)));
            double halfAngle = Math.toDegrees(Math.abs(Math.acos(cosSim)));
            isValidAngle = halfAngle - adjustment <= theta / 2;
        }
        return isValidDistance && isValidAngle;
    }

    public static int getCatHp(int id) {
        updateEnemyRatKingsAndCats();
        return catHp.get(id & 0b111111);
    }

    public static int getCatLastUpdate(int id) {
        updateEnemyRatKingsAndCats();
        return catUpdates.get(id & 0b111111);
    }

    // NOTE: This ID is the low bits of the ID
    public static int getCatID(MapLocation loc) {
        updateEnemyRatKingsAndCats();
        return catLocs.getInverse(loc);
    }

    public static void addCatFromSqueak(int id, MapLocation loc, int squeakRound) {
        catLocs.put(id, loc);
        catUpdates.put(id, squeakRound);
    }

    public static void init(RobotController rc) throws GameActionException {
        RC = rc;
        EndTurn.expectedRound = RC.getRoundNum();

        FASTMATH = new FastMath();
        FASTMATH.initRand();

        BUGNAV = new BugNav();
        
        //Set home-base in symmetry manager to spawn location for now...
        SymmetryManager.setBase(RC.getLocation());
        SymmetryManager.getBestExpectedTarget();

        MAP_CENTER = new MapLocation(RC.getMapWidth() >> 1, RC.getMapHeight() >> 1);

        MAX_NUM_CHEESE_MINES = RC.getMapWidth() * RC.getMapHeight() / GameConstants.MIN_CHEESE_MINE_SPACING_SQUARED;
        cheeseMineLocations = new FastSpatialStorage(MAX_NUM_CHEESE_MINES);
        updateCheeseMineLocations();

        switch (RC.getType()) {
            case RAT_KING:
                initRatKing();
                break;
            case BABY_RAT:
                initBabyRat();
                break;
            default:
                Debugger.ASSERT(false, "We are somehow a cat");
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
