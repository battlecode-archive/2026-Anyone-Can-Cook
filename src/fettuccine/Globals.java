package fettuccine;

import battlecode.common.*;

import fettuccine.data.*;
import fettuccine.util.*;

public final class Globals {

    public static RobotController RC;

    public static BugNav BUG_NAV;

    public static MapLocation MAP_CENTER;

    public static int getCurrentNumRats() {
        return (RC.getCurrentRatCost() - GameConstants.BUILD_ROBOT_BASE_COST)
                * GameConstants.NUM_ROBOTS_FOR_COST_INCREASE
                / GameConstants.BUILD_ROBOT_COST_INCREASE;
    }

    public static LazyLoaded<MapData> walls = new FlagBasedLazyLoaded<MapData>() {
        protected void reloadImpl() throws GameActionException {
            MapInfo[] nearby = nearbyMapInfos.get();
            for (int i = nearby.length; --i >= 0;) {
                MapInfo info = nearby[i];
                MapLocation loc = info.getMapLocation();
                if (info.isWall()) {
                    data.set(loc);
                    SqueakComms.squeakWall(loc);
                }
            }
        }
    };

    public static LazyLoaded<MapData> dirt = new FlagBasedLazyLoaded<MapData>() {
        protected void reloadImpl() throws GameActionException {
            MapInfo[] nearby = nearbyMapInfos.get();
            for (int i = nearby.length; --i >= 0;) {
                MapInfo info = nearby[i];
                MapLocation loc = info.getMapLocation();
                if (info.isDirt()) {
                    data.set(loc);
                } else {
                    data.unset(loc);
                }
            }
        }
    };

    public static LazyLoaded<MapData> explored = new FlagBasedLazyLoaded<MapData>() {
        protected void reloadImpl() throws GameActionException {
            MapInfo[] nearby = nearbyMapInfos.get();
            for (int i = nearby.length; --i >= 0;) {
                MapInfo info = nearby[i];
                data.set(info.getMapLocation());
            }
        }
    };

    public static LazyLoaded<MapInfo[]> nearbyMapInfos = new SimpleLazyLoaded<MapInfo[]>() {
        protected void reload() {
            data = RC.senseNearbyMapInfos();
        }
    };

    public static LazyLoaded<RobotInfo[]> nearbyRobotInfos = new SimpleLazyLoaded<RobotInfo[]>() {
        protected void reload() {
            data = RC.senseNearbyRobots();
        }
    };

    public static LazyLoaded<CheeseMineInfo> mines = new FlagBasedLazyLoaded<CheeseMineInfo>(new CheeseMineInfo()) {
        protected void reloadImpl() throws GameActionException {
            MapInfo[] nearby = nearbyMapInfos.get();
            for (int i = nearby.length; --i >= 0;) {
                MapInfo info = nearby[i];
                if (info.hasCheeseMine()) {
                    data.update(info.getMapLocation());
                    SqueakComms.squeakMine(info.getMapLocation());
                }
            }
        }
    };

    public static LazyLoaded<CatInfo> cats = new FlagBasedLazyLoaded<CatInfo>(new CatInfo()) {
        protected void reloadImpl() throws GameActionException {
            RobotInfo[] nearbyRobots = nearbyRobotInfos.get();
            for (int i = nearbyRobots.length; --i >= 0;) {
                RobotInfo robot = nearbyRobots[i];
                if (robot.getType().isCatType()) {
                    data.update(robot.getID(), robot.getLocation());
                    SqueakComms.squeakCat(robot.getID(), robot.getLocation());
                }
            }
        }
    };

    public static LazyLoaded<RatKingInfo> enemyRatKings = new FlagBasedLazyLoaded<RatKingInfo>(new RatKingInfo()) {
        protected void reloadImpl() throws GameActionException {
            Team myTeam = Globals.RC.getTeam();
            RobotInfo[] nearbyRobots = nearbyRobotInfos.get();
            // TODO: Unroll this loop
            for (int i = nearbyRobots.length; --i >= 0;) {
                RobotInfo robot = nearbyRobots[i];
                if (robot.getType().isRatKingType() && !robot.getTeam().equals(myTeam)) {
                    data.update(robot.getID(), robot.getLocation());
                    SqueakComms.squeakEnemyRatKing(robot.getID(), robot.getLocation());
                }
            }
            data.removeNotSensed();
        }
    };

    // NOTE: This does not use actual IDs, it instead uses index in the comm array
    public static LazyLoaded<RatKingInfo> allyRatKings = new FlagBasedLazyLoaded<RatKingInfo>(new RatKingInfo()) {
        protected void reloadImpl() throws GameActionException {
            ArrayComms.updateAllyKingLocations(data);
            data.updateFromSenses(); // Comms arrays may be off, if we can see a unit, update its position
        }
    };

    public static LazyLoaded<NearbyEnemyInfo> nearbyEnemies = new FlagBasedLazyLoaded<NearbyEnemyInfo>(
            new NearbyEnemyInfo()) {
        protected void reloadImpl() throws GameActionException {
            Team myTeam = Globals.RC.getTeam();
            data.clear(Globals.RC.getDirection());
            RobotInfo[] nearbyRobots = nearbyRobotInfos.get();
            for (int i = nearbyRobots.length; --i >= 0;) {
                RobotInfo robot = nearbyRobots[i];
                if (robot.getType().isBabyRatType() && !robot.getTeam().equals(myTeam)) {
                    data.add(robot.getLocation());
                    SqueakComms.squeakEnemy(robot.getLocation());
                }
            }
        }
    };

    public static LazyLoaded<NearbyEnemyInfo> nearbyAllies = new FlagBasedLazyLoaded<NearbyEnemyInfo>(
            new NearbyEnemyInfo()) {
        protected void reloadImpl() throws GameActionException {
            Team myTeam = Globals.RC.getTeam();
            data.clear(Globals.RC.getDirection());
            RobotInfo[] nearbyRobots = nearbyRobotInfos.get();
            for (int i = nearbyRobots.length; --i >= 0;) {
                RobotInfo robot = nearbyRobots[i];
                if (robot.getType().isBabyRatType() && robot.getTeam().equals(myTeam)) {
                    data.add(robot.getLocation());
                }
            }
        }
    };

    public static IntSet runsBeforeUs = new IntSet();

    public static void init(RobotController rc) throws GameActionException {
        RC = rc;
        MapData.init();
        dirt.set(new MapData());
        walls.set(new MapData());
        explored.set(new MapData());
        // Walls and explored get special handling, the grids might not perfectly align
        // on the edge of the map, so we create an artifical wall there
        int xOverhang;
        if ((xOverhang = Globals.RC.getMapWidth() % 8) != 0) {
            long[] wallData = walls.getNoReload().data;
            long[] exploreData = explored.getNoReload().data;
            long mask = 0x0101010101010101L << xOverhang;
            for (int i = MapData.NUM_CHUNKS + MapData.WIDTH_CHUNKS - 1; (i -= MapData.WIDTH_CHUNKS) >= 0;) {
                wallData[i] |= mask;
                exploreData[i] |= mask;
            }
        }
        int yOverhang;
        if ((yOverhang = Globals.RC.getMapHeight() % 8) != 0) {
            long[] wallData = walls.getNoReload().data;
            long[] exploreData = explored.getNoReload().data;
            long mask = 0xFFL << (yOverhang * 8);
            for (int i = MapData.NUM_CHUNKS - MapData.WIDTH_CHUNKS; i < MapData.NUM_CHUNKS; i++) {
                wallData[i] |= mask;
                exploreData[i] |= mask;
            }
        }

        BUG_NAV = new BugNav();

        MAP_CENTER = new MapLocation(Globals.RC.getMapWidth() / 2, Globals.RC.getMapHeight() / 2);

        SymmetryManager.setBase(RC.getLocation());

        switch (RC.getType()) {
            case RAT_KING:
                ratKingInit();
                break;
            case BABY_RAT:
                babyRatInit();
                break;
            default:
                throw new RuntimeException("We are somehow a cat");
        }
    }

    public static void ratKingInit() throws GameActionException {
        ArrayComms.registerKing();
    }

    public static void babyRatInit() {

    }

}
