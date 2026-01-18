package bolognese.impl;

import battlecode.common.*;

import bolognese.control.actions.*;
import bolognese.impl.cached.*;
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

    public static int SPAWN_ROUND;

    // Wraps the sense methods into sensed types
    public final static class Senses {
        public static CachedMapInfoArray nearbyMapInfos = new CachedMapInfoArray();
        public static CachedRobotInfoArray nearbyRobotinfos = new CachedRobotInfoArray();
    }

    // Useful action-maintained objects

    public static FastSpatialStorage cheeseMineLocations;

    public static void updateCheeseMineLocations() {
        MapInfo[] infos = Senses.nearbyMapInfos.get();
        for (int i = infos.length; --i >= 0;) {
            MapInfo info = infos[i];
            if (info.hasCheeseMine()) {
                Globals.cheeseMineLocations.add(info.getMapLocation());
            }
        }
    }

    public static IntSet spawnedAfterMe = new IntSet();
    public static IntSet spawnedBeforeMe = new IntSet();

    public static LocToIntMap beingCarried = new LocToIntMap();
    public static LocToIntMap carrying = new LocToIntMap();

    // Lazy-loaded objects

    public static SimpleCached<FastSpatialStorage> kingLocations = new SimpleCached<FastSpatialStorage>() {
        public final void reload() throws GameActionException {
            instance = Comms.getKingLocations();
        }
    };

    public static SimpleCached<FastSpatialStorage> nearbyCheese = new SimpleCached<FastSpatialStorage>() {
        public final void reload() {
            MapInfo[] infos = Senses.nearbyMapInfos.get();
            int infoLen = infos.length;
            instance = new FastSpatialStorage(infoLen);
            for (int i = infoLen; --i >= 0;) {
                MapInfo info = infos[i];
                if (info.getCheeseAmount() > 0) {
                    instance.add(info.getMapLocation());
                }
            }
        }
    };

    public static RobotInfoMap enemyBabyRats = new RobotInfoMap();
    public static RobotInfoMap allyBabyRats = new RobotInfoMap();
    public static RobotInfoMap enemyRatKings = new RobotInfoMap();
    public static RobotInfoMap enemyCats = new RobotInfoMap();

    public static void updateRobotKnowledge() {
        RobotInfo[] nearbyRobots = Senses.nearbyRobotinfos.get();
        for (int i = nearbyRobots.length; --i >= 0;) {
            RobotInfo info = nearbyRobots[i];
            if (info == null) {
                continue;
            }
            switch (info.getType()) {
                case CAT:
                    enemyCats.update(info);
                    break;
                case RAT_KING:
                    if (!info.getTeam().equals(Globals.RC.getTeam())) {
                        enemyRatKings.update(info);
                    }
                    break;
                case BABY_RAT:
                    if (info.getTeam().equals(Globals.RC.getTeam())) {
                        allyBabyRats.update(info);
                    } else {
                        enemyBabyRats.update(info);
                    }
            }
        }
    }

    /**
     * @param myLoc     the location of the robot who's vision we are testing
     * @param facingDir which direction the robot is facing
     * @param location  the location we are testing to see if the robot can see
     * @return true if the robot can see the location, false if it can't
     */
    // Bytecode efficient canSee for baby rats
    public static boolean canSee90(MapLocation myLoc,
            Direction facingDir,
            MapLocation location) {

        int dx = location.x - myLoc.x;
        int dy = location.y - myLoc.y;

        // Distance check
        if (dx * dx + dy * dy > UnitType.BABY_RAT.getVisionRadiusSquared())
            return false;

        // CENTER sees everything
        if (facingDir == Direction.CENTER)
            return true;

        int dot = facingDir.dx * dx + facingDir.dy * dy;

        // Behind robot
        if (dot <= 0)
            return false;

        // 90° cone check: 2 * dot^2 >= dx^2 + dy^2
        return (dot * dot * 2) >= (dx * dx + dy * dy);
    }

    /**
     * @param myLoc     the location of the robot who's vision we are testing
     * @param facingDir which direction the robot is facing
     * @param location  the location we are testing to see if the robot can see
     * @return true if the robot can see the location, false if it can't
     */
    // Bytecode efficient canSee for cats
    public static boolean canSee180(MapLocation myLoc,
            Direction facingDir,
            MapLocation location) {

        double dx = location.x - (myLoc.x + 0.5);
        double dy = location.y - (myLoc.y + 0.5);

        // Distance check
        if (dx * dx + dy * dy > UnitType.CAT.getVisionRadiusSquared())
            return false;

        // CENTER sees everything
        if (facingDir == Direction.CENTER)
            return true;

        // 180° cone: anything in front
        return (facingDir.dx * dx + facingDir.dy * dy) >= 0;
    }

    public static void init(RobotController rc) throws GameActionException {
        RC = rc;
        EndTurn.END_TURN.expectedRound = RC.getRoundNum();

        FASTMATH = new FastMath();
        FASTMATH.initRand();

        BUGNAV = new BugNav();

        // Set home-base in symmetry manager to spawn location for now...
        SymmetryManager.setBase(RC.getLocation());
        SymmetryManager.getBestExpectedTarget();

        MAP_CENTER = new MapLocation(RC.getMapWidth() >> 1, RC.getMapHeight() >> 1);

        MAX_NUM_CHEESE_MINES = RC.getMapWidth() * RC.getMapHeight() / GameConstants.MIN_CHEESE_MINE_SPACING_SQUARED;

        SPAWN_ROUND = RC.getRoundNum();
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

        Move.movedCenter = false;
        Turn.turnedFacingDir = false;
        if (Globals.RC.getType() == UnitType.RAT_KING) {
            Comms.heartbeat();
        }
        Globals.kingLocations.reset();
        Globals.Senses.nearbyMapInfos.reset();
        Globals.Senses.nearbyRobotinfos.reset();
        Comms.readSqueaks();
        Globals.nearbyCheese.reset();
    }

    // Rat king only globals

    public static void initRatKing() throws GameActionException {
        Comms.registerKing();
    }

    // Baby rat only globals

    public static void initBabyRat() {

    }
}
